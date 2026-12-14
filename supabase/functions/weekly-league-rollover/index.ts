import { handleWeeklyRollover } from "./handler.ts";

Deno.serve((req) => handleWeeklyRollover(req));
