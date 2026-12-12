# ADR-0009: Hilt for DI, Room + DataStore for Persistence

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Scrollbane injects repositories into Activities, ViewModels, `Service`, `AccessibilityService`, `BroadcastReceiver`, and `CoroutineWorker` classes, and needs both relational queries (sessions, schedules, intentions) and lightweight typed preferences.

## Decision
Use **Hilt** (`hilt-android` + `hilt-work`) for compile-time DI, **Room** (`:core:database`) for relational/transactional session, schedule, and intention data, **DataStore** for reactive user preferences, and **EncryptedSharedPreferences** (Keystore) for auth tokens.

## Alternatives Considered
- **Koin:** Runtime graph resolution lacks compile-time verification across `Service`/`Worker` entrypoints.
- **SQLDelight:** Great alternative, but Room integrates directly with KSP, Hilt, and AndroidX Paging/Coroutines.

## Consequences
- Compile-time DI safety across all Android background entrypoints and clean repository testability via MockK.
