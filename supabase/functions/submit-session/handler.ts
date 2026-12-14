import { createClient } from "@supabase/supabase-js";
import { internalErrorResponse } from "../_shared/errors.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type, x-play-integrity",
};

export interface ValidatedSessionBody {
  idempotency_key: string;
  started_at: string;
  ended_at: string;
  elapsed_ms: number;
  planned_ms: number;
  mode: "ALL_APPS" | "SPECIFIC_APPS";
  strict: boolean;
  status: "COMPLETED" | "CANCELLED" | "EMERGENCY_UNLOCKED";
  source_type: string;
  schedule_id: string | null;
  emergency_unlock_reason: string | null;
}

export interface SubmitSessionDeps {
  getEnv?: (key: string) => string | undefined;
  createClientFn?: typeof createClient;
  logError?: (msg: string) => void;
  nowMsFn?: () => number;
}

const MAX_FUTURE_SKEW_MS = 5 * 60_000;
const MAX_OFFLINE_AGE_MS = 30 * 86_400_000;
const MAX_PLANNED_MS = 24 * 3600_000;
const MAX_SESSION_MS = 12 * 3600_000;
const VALID_MODES = new Set(["ALL_APPS", "SPECIFIC_APPS"]);
const VALID_STATUSES = new Set(["COMPLETED", "CANCELLED", "EMERGENCY_UNLOCKED"]);

export function validateSubmitSessionPayload(
  raw: unknown,
  nowMs: number,
): { ok: true; value: ValidatedSessionBody } | { ok: false; error: string } {
  if (typeof raw !== "object" || raw === null || Array.isArray(raw)) {
    return { ok: false, error: "Invalid payload" };
  }

  const obj = raw as Record<string, unknown>;
  if (typeof obj.idempotency_key !== "string") {
    return { ok: false, error: "Invalid idempotency_key" };
  }
  const idempotencyKey = obj.idempotency_key.trim();
  if (idempotencyKey.length === 0 || idempotencyKey.length > 128) {
    return { ok: false, error: "Invalid idempotency_key" };
  }

  if (typeof obj.started_at !== "string" || typeof obj.ended_at !== "string") {
    return { ok: false, error: "Invalid timestamps" };
  }
  const startMs = Date.parse(obj.started_at);
  const endMs = Date.parse(obj.ended_at);
  if (!Number.isFinite(startMs) || !Number.isFinite(endMs) || endMs < startMs) {
    return { ok: false, error: "Invalid timestamps" };
  }
  if (endMs > nowMs + MAX_FUTURE_SKEW_MS) {
    return { ok: false, error: "Session end timestamp cannot be in the future" };
  }
  if (startMs < nowMs - MAX_OFFLINE_AGE_MS) {
    return { ok: false, error: "Session start timestamp exceeds offline sync window" };
  }

  if (typeof obj.elapsed_ms !== "number" || !Number.isFinite(obj.elapsed_ms) || obj.elapsed_ms < 0) {
    return { ok: false, error: "Invalid elapsed_ms" };
  }
  if (typeof obj.planned_ms !== "number" || !Number.isFinite(obj.planned_ms) || obj.planned_ms <= 0 || obj.planned_ms > MAX_PLANNED_MS) {
    return { ok: false, error: "Invalid planned_ms" };
  }

  if (typeof obj.mode !== "string" || !VALID_MODES.has(obj.mode)) {
    return { ok: false, error: "Invalid mode" };
  }
  if (typeof obj.strict !== "boolean") {
    return { ok: false, error: "Invalid strict flag" };
  }
  if (typeof obj.status !== "string" || !VALID_STATUSES.has(obj.status)) {
    return { ok: false, error: "Invalid status" };
  }

  let sourceType = "MANUAL";
  if (obj.source_type !== undefined) {
    if (typeof obj.source_type !== "string" || obj.source_type.trim().length === 0 || obj.source_type.length > 32) {
      return { ok: false, error: "Invalid source_type" };
    }
    sourceType = obj.source_type.trim();
  }

  let scheduleId: string | null = null;
  if (obj.schedule_id !== undefined && obj.schedule_id !== null) {
    if (typeof obj.schedule_id !== "string" || obj.schedule_id.length > 128) {
      return { ok: false, error: "Invalid schedule_id" };
    }
    scheduleId = obj.schedule_id;
  }

  let emergencyUnlockReason: string | null = null;
  if (obj.emergency_unlock_reason !== undefined && obj.emergency_unlock_reason !== null) {
    if (typeof obj.emergency_unlock_reason !== "string" || obj.emergency_unlock_reason.length > 256) {
      return { ok: false, error: "Invalid emergency_unlock_reason" };
    }
    emergencyUnlockReason = obj.emergency_unlock_reason;
  }

  const wallSpanMs = endMs - startMs;
  const validatedElapsedMs = Math.floor(Math.min(obj.elapsed_ms, wallSpanMs + 60_000, MAX_SESSION_MS));

  return {
    ok: true,
    value: {
      idempotency_key: idempotencyKey,
      started_at: new Date(startMs).toISOString(),
      ended_at: new Date(endMs).toISOString(),
      elapsed_ms: validatedElapsedMs,
      planned_ms: Math.floor(obj.planned_ms),
      mode: obj.mode as ValidatedSessionBody["mode"],
      strict: obj.strict,
      status: obj.status as ValidatedSessionBody["status"],
      source_type: sourceType,
      schedule_id: scheduleId,
      emergency_unlock_reason: emergencyUnlockReason,
    },
  };
}

export async function handleSubmitSession(req: Request, deps: SubmitSessionDeps = {}): Promise<Response> {
  if (req.method === "OPTIONS") {
    return new Response("ok", { headers: corsHeaders });
  }

  const getEnv = deps.getEnv ?? ((k: string) => Deno.env.get(k));
  const makeClient = deps.createClientFn ?? createClient;
  const logError = deps.logError ?? console.error;
  const nowMsFn = deps.nowMsFn ?? (() => Date.now());

  try {
    const authHeader = req.headers.get("Authorization");
    if (!authHeader) {
      return new Response(JSON.stringify({ error: "Missing Authorization" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const supabaseUrl = getEnv("SUPABASE_URL")!;
    const anonKey = getEnv("SUPABASE_ANON_KEY")!;
    const serviceKey = getEnv("SUPABASE_SERVICE_ROLE_KEY")!;

    const userClient = makeClient(supabaseUrl, anonKey, {
      global: { headers: { Authorization: authHeader } },
    });
    const { data: { user }, error: authErr } = await userClient.auth.getUser();
    if (authErr || !user) {
      return new Response(JSON.stringify({ error: "Unauthorized" }), {
        status: 401,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    let rawBody: unknown;
    try {
      rawBody = await req.json();
    } catch {
      return new Response(JSON.stringify({ error: "Invalid JSON payload" }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const validated = validateSubmitSessionPayload(rawBody, nowMsFn());
    if (!validated.ok) {
      return new Response(JSON.stringify({ error: validated.error }), {
        status: 400,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    const body = validated.value;
    const admin = makeClient(supabaseUrl, serviceKey);
    const { data, error: rpcErr } = await admin.rpc("record_session_and_xp", {
      p_user_id: user.id,
      p_idempotency_key: body.idempotency_key,
      p_started_at: body.started_at,
      p_ended_at: body.ended_at,
      p_elapsed_ms: body.elapsed_ms,
      p_planned_ms: body.planned_ms,
      p_mode: body.mode,
      p_strict: body.strict,
      p_status: body.status,
      p_source_type: body.source_type,
      p_schedule_id: body.schedule_id,
      p_emergency_unlock_reason: body.emergency_unlock_reason,
    });

    if (rpcErr || !data) {
      throw new Error(rpcErr?.message ?? "record_session_and_xp returned empty");
    }

    if (data.status === "deduplicated") {
      return new Response(JSON.stringify({ ok: true, deduplicated: true, awarded_xp: 0 }), {
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    if (data.status === "overlap") {
      return new Response(JSON.stringify({ error: "Overlapping session" }), {
        status: 409,
        headers: { ...corsHeaders, "Content-Type": "application/json" },
      });
    }

    return new Response(JSON.stringify({ ok: true, awarded_xp: data.awarded_xp ?? 0 }), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return internalErrorResponse("submit-session", err, corsHeaders, logError);
  }
}
