# ADR-0001: Multi-module Clean Architecture

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Scrollbane combines a latency-sensitive Android blocking engine, five Compose UI feature flows, local Room persistence, Supabase sync, and Baseline Profile / Macrobenchmark targets. Keeping everything in `:app` would couple UI code to Android system services and slow down incremental builds and unit testing.

## Decision
Partition the codebase into `:app`, `:core:domain` (pure Kotlin), `:core:designsystem`, `:core:database`, `:core:data`, `:blocker:engine`, five `:feature:*` modules (`home`, `schedules`, `leaderboard`, `screentime`, `onboarding`), `:baselineprofile`, and `:benchmark`. Feature modules depend only on `:core:domain`, `:core:designsystem`, and `:blocker:engine` (where needed).

## Alternatives Considered
- **Single-module package-by-feature:** Simpler initially, but allows accidental imports between features and mixes Android framework dependencies into domain logic.
- **Dynamic feature modules:** Unnecessary Play Core complexity for a ~1.8 MB R8-shrunk app.

## Consequences
- `:core:domain` runs pure JVM JUnit 5 tests in milliseconds (**84.04%** Kover coverage).
- Module boundaries are enforced at compile time and verified in CI via `verifyModuleGraph`.
- Slight boilerplate from Gradle module configuration, managed cleanly via `libs.versions.toml`.
