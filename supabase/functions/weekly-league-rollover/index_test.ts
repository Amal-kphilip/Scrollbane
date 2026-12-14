import { assertEquals, assertFalse, assertStringIncludes } from "@std/assert";
import type { createClient } from "@supabase/supabase-js";
import { handleWeeklyRollover } from "./handler.ts";

Deno.test("weekly-league-rollover fails closed when CRON_SECRET is missing", async () => {
  const logs: string[] = [];
  let clientCreated = false;
  const req = new Request("https://example.supabase.co/functions/v1/weekly-league-rollover", {
    method: "POST",
  });

  const res = await handleWeeklyRollover(req, {
    getEnv: (k) => (k === "CRON_SECRET" ? undefined : `stub-${k}`),
    logError: (m) => logs.push(m),
    createClientFn: (() => {
      clientCreated = true;
      return {} as ReturnType<typeof createClient>;
    }) as typeof createClient,
  });

  assertEquals(res.status, 500);
  assertEquals(await res.text(), JSON.stringify({ error: "Service unavailable" }));
  assertFalse(clientCreated);
  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "CRON_SECRET is missing");
});

Deno.test("weekly-league-rollover rejects missing or wrong x-cron-secret with 403", async () => {
  let clientCreated = false;
  const req = new Request("https://example.supabase.co/functions/v1/weekly-league-rollover", {
    method: "POST",
    headers: { "x-cron-secret": "wrong-secret" },
  });

  const res = await handleWeeklyRollover(req, {
    getEnv: (k) => (k === "CRON_SECRET" ? "expected-secret" : `stub-${k}`),
    createClientFn: (() => {
      clientCreated = true;
      return {} as ReturnType<typeof createClient>;
    }) as typeof createClient,
  });

  assertEquals(res.status, 403);
  assertEquals(await res.text(), JSON.stringify({ error: "Forbidden" }));
  assertFalse(clientCreated);
});

Deno.test("weekly-league-rollover invokes atomic RPC with UTC Monday bounds and surfaces idempotent replay", async () => {
  const rpcCalls: Array<{ fn: string; params: Record<string, unknown> }> = [];
  let callCount = 0;

  const mockClient = {
    rpc: (fn: string, params: Record<string, unknown>) => {
      callCount++;
      rpcCalls.push({ fn, params });
      return Promise.resolve({
        data: {
          ok: true,
          week: params.p_curr_week,
          already_rolled_over: callCount > 1,
          cohorts_created: callCount === 1 ? 2 : 0,
          members_placed: callCount === 1 ? 5 : 0,
        },
        error: null,
      });
    },
  };

  const makeReq = () =>
    new Request("https://example.supabase.co/functions/v1/weekly-league-rollover", {
      method: "POST",
      headers: { "x-cron-secret": "expected-secret" },
    });

  const deps = {
    getEnv: (k: string) => (k === "CRON_SECRET" ? "expected-secret" : `stub-${k}`),
    nowFn: () => new Date("2026-12-14T00:05:00Z"),
    createClientFn: (() => mockClient) as unknown as typeof createClient,
  };

  const first = await handleWeeklyRollover(makeReq(), deps);
  assertEquals(first.status, 200);
  const firstJson = await first.json();
  assertEquals(firstJson.already_rolled_over, false);
  assertEquals(firstJson.week, "2026-12-14");
  assertEquals(rpcCalls[0].params, { p_prev_week: "2026-12-07", p_curr_week: "2026-12-14" });

  const second = await handleWeeklyRollover(makeReq(), deps);
  assertEquals(second.status, 200);
  const secondJson = await second.json();
  assertEquals(secondJson.already_rolled_over, true);
  assertEquals(secondJson.cohorts_created, 0);
});
