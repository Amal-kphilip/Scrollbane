import { assertEquals, assertFalse, assertStringIncludes } from "@std/assert";
import { handleDeleteAccount } from "./delete-account/handler.ts";
import { handleSubmitSession } from "./submit-session/handler.ts";
import { handleWeeklyRollover } from "./weekly-league-rollover/handler.ts";

const fakeEnv = (key: string): string | undefined => {
  if (key === "CRON_SECRET") return "test-cron-secret";
  return `stub-${key.toLowerCase()}`;
};

Deno.test("delete-account returns generic 500 and never leaks exception or token/PII text", async () => {
  const logs: string[] = [];
  const sentinel = "INTERNAL_DB_FAILURE_DETAIL_991";
  const req = new Request("https://example.supabase.co/functions/v1/delete-account", {
    method: "POST",
    headers: { Authorization: "Bearer test-header" },
  });

  const res = await handleDeleteAccount(req, {
    getEnv: fakeEnv,
    logError: (m) => logs.push(m),
    createClientFn: () => {
      throw new Error(`${sentinel} for user@example.com with Bearer secret_abc123`);
    },
  });

  const bodyText = await res.text();
  assertEquals(res.status, 500);
  assertEquals(bodyText, JSON.stringify({ error: "Internal server error" }));
  assertFalse(bodyText.includes(sentinel));
  assertFalse(bodyText.includes("user@example.com"));
  assertFalse(bodyText.includes("secret_abc123"));

  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "[delete-account] Error:");
  assertFalse(logs[0].includes("user@example.com"));
  assertFalse(logs[0].includes("secret_abc123"));
});

Deno.test("weekly-league-rollover returns generic 500 and never leaks exception text", async () => {
  const logs: string[] = [];
  const sentinel = "ROLLOVER_STACK_TRACE_DETAIL_442";
  const req = new Request("https://example.supabase.co/functions/v1/weekly-league-rollover", {
    method: "POST",
    headers: { "x-cron-secret": "test-cron-secret" },
  });

  const res = await handleWeeklyRollover(req, {
    getEnv: fakeEnv,
    logError: (m) => logs.push(m),
    createClientFn: () => {
      throw new Error(`${sentinel} postgres://admin:pass@db.internal:5432/postgres`);
    },
  });

  const bodyText = await res.text();
  assertEquals(res.status, 500);
  assertEquals(bodyText, JSON.stringify({ error: "Internal server error" }));
  assertFalse(bodyText.includes(sentinel));
  assertFalse(bodyText.includes("db.internal"));

  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "[weekly-league-rollover] Error:");
  assertFalse(logs[0].includes("admin:pass"));
});

Deno.test("submit-session returns generic 500 and never leaks exception or JWT text", async () => {
  const logs: string[] = [];
  const sentinel = "SUBMIT_SESSION_STACK_DETAIL_778";
  const fakeJwt = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxMjMifQ.sig_part_xyz";
  const req = new Request("https://example.supabase.co/functions/v1/submit-session", {
    method: "POST",
    headers: { Authorization: "Bearer test-header" },
  });

  const res = await handleSubmitSession(req, {
    getEnv: fakeEnv,
    logError: (m) => logs.push(m),
    createClientFn: () => {
      throw new Error(`${sentinel} token=${fakeJwt}`);
    },
  });

  const bodyText = await res.text();
  assertEquals(res.status, 500);
  assertEquals(bodyText, JSON.stringify({ error: "Internal server error" }));
  assertFalse(bodyText.includes(sentinel));
  assertFalse(bodyText.includes("sig_part_xyz"));

  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "[submit-session] Error:");
  assertFalse(logs[0].includes("sig_part_xyz"));
});
