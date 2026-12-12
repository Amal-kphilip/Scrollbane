# ADR-0004: Supabase + RLS with Server-Authoritative XP

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
Scrollbane features weekly league cohorts and XP leaderboards. Allowing the mobile client to write `total_xp` or `weekly_xp` directly would make leaderboard manipulation trivial.

## Decision
Use **Supabase** (Postgres + Auth + Row Level Security + TypeScript Edge Functions). Clients can read only their own rows via RLS and read cohort standings via a `SECURITY DEFINER` RPC (`get_leaderboard`). All XP grants, streak updates, and league rollovers run exclusively inside `submit-session` and `weekly-league-rollover` Edge Functions using the service-role key and Play Integrity verification.

## Alternatives Considered
- **Client-side Firestore writes with Security Rules:** Harder to express complex anti-cheat overlap/cap validation and cohort assignment atomically.
- **Custom Node/Go backend:** Higher operational overhead than Supabase Postgres + Edge Functions.

## Consequences
- Clients never possess the service-role key or write XP directly.
- RLS policies can be deterministically verified in CI with `pgTAP`.
