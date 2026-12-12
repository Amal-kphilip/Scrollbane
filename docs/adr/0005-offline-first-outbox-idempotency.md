# ADR-0005: Offline-First Outbox Pattern with Idempotency Keys

- **Status:** Accepted
- **Date:** 2026-12-11

## Context
Focus sessions must start, enforce blocks, and finish reliably in airplanes, subways, or offline environments without losing earned XP when connectivity returns.

## Decision
Persist completed/cancelled sessions locally in Room (`synced = false`) with a client-generated UUID `idempotencyKey`. Enqueue a `WorkManager` sync job (`NetworkType.CONNECTED`, exponential backoff) that POSTs to `submit-session`. The Edge Function deduplicates on `xp_ledger(source_id)` and returns authoritative XP/streak totals.

## Alternatives Considered
- **Online-only session completion:** Fails when offline and blocks users from ending/completing sessions.
- **Naive retry without idempotency key:** Risks double-granting XP on network timeouts.

## Consequences
- 100% offline functionality; server remains the single source of truth for XP/streaks.
