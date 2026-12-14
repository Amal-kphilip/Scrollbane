import { assertEquals, assertFalse, assertStringIncludes } from "@std/assert";
import type { createClient } from "@supabase/supabase-js";
import { handleDeleteAccount } from "./handler.ts";

Deno.test("delete-account hides auth admin error details while logging redacted summary", async () => {
  const logs: string[] = [];
  const rawAdminErr = "postgres://admin:pw@internal:5432 failed for user@example.com";

  const mockUserClient = {
    auth: {
      getUser: () => Promise.resolve({ data: { user: { id: "user-abc" } }, error: null }),
    },
  };
  const mockAdminClient = {
    auth: {
      admin: {
        deleteUser: () => Promise.resolve({ error: { message: rawAdminErr } }),
      },
    },
  };

  let callIdx = 0;
  const createClientFn = (() => {
    callIdx++;
    return callIdx % 2 === 1 ? mockUserClient : mockAdminClient;
  }) as unknown as typeof createClient;

  const req = new Request("https://example.supabase.co/functions/v1/delete-account", {
    method: "POST",
    headers: { Authorization: "Bearer user-jwt" },
  });

  const res = await handleDeleteAccount(req, {
    getEnv: (k) => `stub-${k}`,
    createClientFn,
    logError: (m) => logs.push(m),
  });

  const body = await res.text();
  assertEquals(res.status, 500);
  assertEquals(body, JSON.stringify({ error: "Failed to delete account" }));
  assertFalse(body.includes("internal:5432"));
  assertFalse(body.includes("user@example.com"));

  assertEquals(logs.length, 1);
  assertStringIncludes(logs[0], "[delete-account] AuthAdminError:");
  assertFalse(logs[0].includes("admin:pw"));
  assertFalse(logs[0].includes("user@example.com"));
});
