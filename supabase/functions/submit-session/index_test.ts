import { assertEquals, assertFalse, assertStringIncludes } from "@std/assert";
import type { createClient } from "@supabase/supabase-js";
import { handleSubmitSession, validateSubmitSessionPayload } from "./handler.ts";

const NOW_MS = Date.parse("2026-12-14T12:00:00Z");

function validBody(overrides: Record<string, unknown> = {}): Record<string, unknown> {
  return {
    idempotency_key: "key-1",
    started_at: "2026-12-14T10:00:00Z",
    ended_at: "2026-12-14T11:00:00Z",
    elapsed_ms: 3600_000,
    planned_ms: 3600_000,
    mode: "SPECIFIC_APPS",
    strict: false,
    status: "COMPLETED",
    ...overrides,
  };
}

Deno.test("validateSubmitSessionPayload accepts valid offline sync retry up to 30 days old", () => {
  const res = validateSubmitSessionPayload(
    validBody({
      started_at: "2026-11-20T10:00:00Z",
      ended_at: "2026-11-20T11:00:00Z",
    }),
    NOW_MS,
  );
  assertEquals(res.ok, true);
});

Deno.test("validateSubmitSessionPayload rejects wrong types, future end, stale start, and negative elapsed_ms", () => {
  assertEquals(validateSubmitSessionPayload("not-an-object", NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ strict: "true" }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ elapsed_ms: -1 }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ elapsed_ms: Number.NaN }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ planned_ms: 0 }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ mode: "UNKNOWN" }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ ended_at: "2026-12-14T12:10:00Z" }), NOW_MS).ok, false);
  assertEquals(validateSubmitSessionPayload(validBody({ started_at: "2026-10-01T10:00:00Z", ended_at: "2026-10-01T11:00:00Z" }), NOW_MS).ok, false);
});

Deno.test("submit-session returns 409 on overlap, 200 on deduplicated retry, and hides DB error details", async () => {
  const logs: string[] = [];
  const dbSecretErr = "pq: unique constraint violation on internal_detail_881";
  let mode: "overlap" | "deduplicated" | "db_err" = "overlap";

  const mockUserClient = {
    auth: {
      getUser: () => Promise.resolve({ data: { user: { id: "user-123" } }, error: null }),
    },
  };
  const mockAdminClient = {
    rpc: () => {
      if (mode === "db_err") {
        return Promise.resolve({ data: null, error: { message: dbSecretErr } });
      }
      return Promise.resolve({ data: { status: mode, awarded_xp: 0 }, error: null });
    },
  };

  let callIdx = 0;
  const createClientFn = (() => {
    callIdx++;
    return callIdx % 2 === 1 ? mockUserClient : mockAdminClient;
  }) as unknown as typeof createClient;

  const makeReq = () =>
    new Request("https://example.supabase.co/functions/v1/submit-session", {
      method: "POST",
      headers: { Authorization: "Bearer user-jwt", "Content-Type": "application/json" },
      body: JSON.stringify(validBody()),
    });

  const overlapRes = await handleSubmitSession(makeReq(), {
    getEnv: (k) => `stub-${k}`,
    createClientFn,
    nowMsFn: () => NOW_MS,
    logError: (m) => logs.push(m),
  });
  assertEquals(overlapRes.status, 409);

  mode = "deduplicated";
  const dedupRes = await handleSubmitSession(makeReq(), {
    getEnv: (k) => `stub-${k}`,
    createClientFn,
    nowMsFn: () => NOW_MS,
    logError: (m) => logs.push(m),
  });
  assertEquals(dedupRes.status, 200);
  const dedupJson = await dedupRes.json();
  assertEquals(dedupJson.deduplicated, true);

  mode = "db_err";
  const errRes = await handleSubmitSession(makeReq(), {
    getEnv: (k) => `stub-${k}`,
    createClientFn,
    nowMsFn: () => NOW_MS,
    logError: (m) => logs.push(m),
  });
  const errText = await errRes.text();
  assertEquals(errRes.status, 500);
  assertEquals(errText, JSON.stringify({ error: "Internal server error" }));
  assertFalse(errText.includes("internal_detail_881"));
  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "internal_detail_881");
});
