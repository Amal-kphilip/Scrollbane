import { createClient } from "@supabase/supabase-js";
import { internalErrorResponse } from "../_shared/errors.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type, x-cron-secret",
};

export interface RolloverDeps {
  getEnv?: (key: string) => string | undefined;
  createClientFn?: typeof createClient;
  logError?: (msg: string) => void;
  nowFn?: () => Date;
}

function constantTimeEqual(a: string, b: string): boolean {
  const enc = new TextEncoder();
  const bytesA = enc.encode(a);
  const bytesB = enc.encode(b);
  const maxLen = Math.max(bytesA.length, bytesB.length);
  let diff = bytesA.length ^ bytesB.length;
  for (let i = 0; i < maxLen; i++) {
    diff |= (bytesA[i] ?? 0) ^ (bytesB[i] ?? 0);
  }
  return diff === 0;
}

export async function handleWeeklyRollover(req: Request, deps: RolloverDeps = {}): Promise<Response> {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  const getEnv = deps.getEnv ?? ((k: string) => Deno.env.get(k));
  const makeClient = deps.createClientFn ?? createClient;
  const logError = deps.logError ?? console.error;
  const nowFn = deps.nowFn ?? (() => new Date());

  try {
    const cronSecret = getEnv("CRON_SECRET")?.trim();
    if (!cronSecret) {
      logError("[weekly-league-rollover] CRON_SECRET is missing or empty");
      return new Response(JSON.stringify({ error: "Service unavailable" }), {
        status: 500,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const providedSecret = req.headers.get("x-cron-secret") ?? "";
    if (!constantTimeEqual(providedSecret, cronSecret)) {
      return new Response(JSON.stringify({ error: "Forbidden" }), {
        status: 403,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabaseUrl = getEnv("SUPABASE_URL")!;
    const serviceKey = getEnv("SUPABASE_SERVICE_ROLE_KEY")!;
    const admin = makeClient(supabaseUrl, serviceKey);

    const now = nowFn();
    const dayOfWeek = now.getUTCDay() === 0 ? 7 : now.getUTCDay();
    const currentWeekStart = new Date(Date.UTC(now.getUTCFullYear(), now.getUTCMonth(), now.getUTCDate() - (dayOfWeek - 1)));
    const prevWeekStart = new Date(currentWeekStart.getTime() - 7 * 86_400_000);
    const prevWeekIso = prevWeekStart.toISOString().slice(0, 10);
    const currWeekIso = currentWeekStart.toISOString().slice(0, 10);

    const { data, error } = await admin.rpc("run_weekly_league_rollover", {
      p_prev_week: prevWeekIso,
      p_curr_week: currWeekIso,
    });

    if (error) {
      throw new Error(error.message ?? "Rollover RPC failed");
    }

    return new Response(JSON.stringify(data), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return internalErrorResponse("weekly-league-rollover", err, corsHeaders, logError);
  }
}
