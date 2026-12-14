import { handleDeleteAccount } from "./handler.ts";

Deno.serve((req) => handleDeleteAccount(req));
