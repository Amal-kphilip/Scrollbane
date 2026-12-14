import { handleSubmitSession } from "./handler.ts";

Deno.serve((req) => handleSubmitSession(req));
