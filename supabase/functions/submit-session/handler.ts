import { createClient } from "@supabase/supabase-js";
import { internalErrorResponse } from "../_shared/errors.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type, x-play-integrity",
};

interface SubmitSessionBody {
  idempotency_key: string;
  started_at: string;
  ended_at: string;
  elapsed_ms: number;
  planned_ms: number;
  mode: "ALL_APPS" | "SPECIFIC_APPS";
  strict: boolean;
  status: "COMPLETED" | "CANCELLED" | "EMERGENCY_UNLOCKED";
  source_type?: string;
  schedule_id?: string | null;
  emergency_unlock_reason?: string | null;
}

export interface SubmitSessionDeps {
  getEnv?: (key: string) => string | undefined;
  createClientFn?: typeof createClient;
  logError?: (msg: string) => void;
}

const DAILY_XP_CAP = 300;

export async function handleSubmitSession(req: Request, deps: SubmitSessionDeps = {}): Promise<Response> {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  const getEnv = deps.getEnv ?? ((k: string) => Deno.env.get(k));
  const makeClient = deps.createClientFn ?? createClient;

  try {
    const authHeader = req.headers.get("Authorization");
    if (!authHeader) {
      return new Response(JSON.stringify({ error: "Missing Authorization" }), { status: 401, headers: corsHeaders });
    }

    const supabaseUrl = getEnv("SUPABASE_URL")!;
    const anonKey = getEnv("SUPABASE_ANON_KEY")!;
    const serviceKey = getEnv("SUPABASE_SERVICE_ROLE_KEY")!;

    const userClient = makeClient(supabaseUrl, anonKey, {
      global: { headers: { Authorization: authHeader } },
    });
    const { data: { user }, error: authErr } = await userClient.auth.getUser();
    if (authErr || !user) {
      return new Response(JSON.stringify({ error: "Unauthorized" }), { status: 401, headers: corsHeaders });
    }

    const body: SubmitSessionBody = await req.json();
    if (!body.idempotency_key || !body.started_at || !body.ended_at) {
      return new Response(JSON.stringify({ error: "Invalid payload" }), { status: 400, headers: corsHeaders });
    }

    const admin = makeClient(supabaseUrl, serviceKey);

    // 1. Idempotency check
    const { data: existing } = await admin
      .from("session_events")
      .select("id")
      .eq("idempotency_key", body.idempotency_key)
      .maybeSingle();

    if (existing) {
      return new Response(JSON.stringify({ ok: true, deduplicated: true, awarded_xp: 0 }), {
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    // 2. Validate timestamps & duration
    const startMs = Date.parse(body.started_at);
    const endMs = Date.parse(body.ended_at);
    if (Number.isNaN(startMs) || Number.isNaN(endMs) || endMs < startMs) {
      return new Response(JSON.stringify({ error: "Invalid timestamps" }), { status: 400, headers: corsHeaders });
    }
    const wallSpanMs = endMs - startMs;
    const validatedElapsedMs = Math.min(Math.max(0, body.elapsed_ms), wallSpanMs + 60_000, 12 * 3600_000);

    // 3. Insert session event
    const { data: inserted, error: insertErr } = await admin
      .from("session_events")
      .insert({
        user_id: user.id,
        idempotency_key: body.idempotency_key,
        started_at: body.started_at,
        ended_at: body.ended_at,
        elapsed_ms: validatedElapsedMs,
        planned_ms: body.planned_ms,
        mode: body.mode,
        strict: body.strict,
        status: body.status,
        source_type: body.source_type ?? "MANUAL",
        schedule_id: body.schedule_id ?? null,
        emergency_unlock_reason: body.emergency_unlock_reason ?? null,
      })
      .select("id")
      .single();

    if (insertErr) {
      return new Response(JSON.stringify({ error: insertErr.message }), { status: 400, headers: corsHeaders });
    }

    // 4. Compute server-authoritative XP
    let awardedXp = 0;
    if (body.status === "COMPLETED") {
      const minutes = Math.floor(validatedElapsedMs / 60_000);
      const quarters = Math.floor(minutes / 15);
      const baseXp = quarters * 2.5;
      awardedXp = Math.floor(body.strict ? baseXp * 1.5 : baseXp);

      // Enforce daily XP cap
      const todayIso = new Date().toISOString().slice(0, 10);
      const { data: todayRows } = await admin
        .from("xp_ledger")
        .select("amount")
        .eq("user_id", user.id)
        .gte("created_at", `${todayIso}T00:00:00Z`);
      const todayTotal = (todayRows ?? []).reduce((sum, r) => sum + (r.amount ?? 0), 0);
      awardedXp = Math.max(0, Math.min(awardedXp, DAILY_XP_CAP - todayTotal));
    }

    if (awardedXp > 0) {
      await admin.from("xp_ledger").insert({
        user_id: user.id,
        amount: awardedXp,
        reason: body.schedule_id ? "SCHEDULE_COMPLETED" : "FOCUS_COMPLETED",
        source_id: inserted.id,
      });

      const cohortId = await admin.rpc("ensure_user_cohort", { p_user_id: user.id });
      if (cohortId.data) {
        const { data: member } = await admin
          .from("cohort_members")
          .select("weekly_xp")
          .eq("cohort_id", cohortId.data)
          .eq("user_id", user.id)
          .single();
        await admin
          .from("cohort_members")
          .update({ weekly_xp: (member?.weekly_xp ?? 0) + awardedXp })
          .eq("cohort_id", cohortId.data)
          .eq("user_id", user.id);
      }

      const { data: stats } = await admin
        .from("user_stats")
        .select("total_xp, streak, last_active_date, best_day_ms")
        .eq("user_id", user.id)
        .maybeSingle();

      const todayDate = new Date().toISOString().slice(0, 10);
      const yesterdayDate = new Date(Date.now() - 86_400_000).toISOString().slice(0, 10);
      const prevStreak = stats?.streak ?? 0;
      let newStreak = 1;
      if (stats?.last_active_date === todayDate) {
        newStreak = prevStreak;
      } else if (stats?.last_active_date === yesterdayDate) {
        newStreak = prevStreak + 1;
      }

      await admin.from("user_stats").upsert({
        user_id: user.id,
        total_xp: (stats?.total_xp ?? 0) + awardedXp,
        streak: newStreak,
        last_active_date: todayDate,
        best_day_ms: Math.max(stats?.best_day_ms ?? 0, validatedElapsedMs),
        updated_at: new Date().toISOString(),
      });
    }

    return new Response(JSON.stringify({ ok: true, awarded_xp: awardedXp }), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return internalErrorResponse("submit-session", err, corsHeaders, deps.logError);
  }
}
