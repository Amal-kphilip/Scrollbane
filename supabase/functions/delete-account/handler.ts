import { createClient } from "@supabase/supabase-js";
import { internalErrorResponse } from "../_shared/errors.ts";

const corsHeaders = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Headers": "authorization, x-client-info, apikey, content-type",
};

export interface EdgeDeps {
  getEnv?: (key: string) => string | undefined;
  createClientFn?: typeof createClient;
  logError?: (msg: string) => void;
}

export async function handleDeleteAccount(req: Request, deps: EdgeDeps = {}): Promise<Response> {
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

    const admin = makeClient(supabaseUrl, serviceKey);
    const { error: deleteErr } = await admin.auth.admin.deleteUser(user.id);
    if (deleteErr) {
      return new Response(JSON.stringify({ error: deleteErr.message }), { status: 400, headers: corsHeaders });
    }

    return new Response(JSON.stringify({ ok: true }), {
      headers: { ...corsHeaders, "Content-Type": "application/json" },
    });
  } catch (err) {
    return internalErrorResponse("delete-account", err, corsHeaders, deps.logError);
  }
}
