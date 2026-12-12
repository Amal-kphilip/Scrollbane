import { assertEquals } from "jsr:@std/assert@1";

function calculateSessionXp(elapsedMs: number, strict: boolean, status: string): number {
  if (status !== "COMPLETED") return 0;
  const quarterHours = Math.floor(elapsedMs / (15 * 60_000));
  const baseXp = Math.max(0, Math.round(quarterHours * 2.5));
  return strict ? Math.round(baseXp * 1.5) : baseXp;
}

Deno.test("completed 60m normal session awards 10 XP", () => {
  assertEquals(calculateSessionXp(60 * 60_000, false, "COMPLETED"), 10);
});

Deno.test("completed 60m Beast Mode session awards 15 XP", () => {
  assertEquals(calculateSessionXp(60 * 60_000, true, "COMPLETED"), 15);
});

Deno.test("cancelled or emergency-unlocked session awards 0 XP", () => {
  assertEquals(calculateSessionXp(60 * 60_000, true, "CANCELLED"), 0);
  assertEquals(calculateSessionXp(60 * 60_000, true, "EMERGENCY_UNLOCKED"), 0);
});
