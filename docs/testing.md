# Testing Strategy

Scrollbane follows a multi-layered testing pyramid combining fast JVM unit tests, Kover coverage gates, on-device instrumentation/Compose UI tests, Macrobenchmarks, and Supabase backend tests.

## Test Pyramid

| Layer | Scope | Tooling | Command |
| :--- | :--- | :--- | :--- |
| **Domain & Engine Unit Tests** | Pure Kotlin scheduling, XP rules, `BlockPolicyEvaluator`, `WebsiteBlocker`, `SessionController`, `ScheduleAlarmManager`, `IntentionGatekeeper`, `EssentialPackagesResolver`, `BlockerLauncher` | JUnit 5, Turbine, MockK, Coroutines Test | `./gradlew :core:domain:test :blocker:engine:testDebugUnitTest` |
| **Coverage Verification** | Enforces >= 70% line coverage on `:core:domain` and `:blocker:engine` | Kotlinx Kover (`0.9.1`) | `./gradlew :core:domain:koverLog :blocker:engine:koverLogDebug` |
| **Static Analysis** | Formatting, complexity/smells, Android Lint | ktlint, Detekt, Android Lint | `./gradlew ktlintCheck detekt lintDebug` |
| **Engine Instrumentation** | Real `Context` / `PackageManager` resolution & policy checks on Android | AndroidX Test JUnit4 | `./gradlew :blocker:engine:connectedDebugAndroidTest` |
| **Compose UI & Semantics** | Design system interactions, 48dp touch targets, TalkBack `contentDescription` semantics | Compose UI Test (`createComposeRule`) | `./gradlew :app:connectedDebugAndroidTest` |
| **Macrobenchmark & Profiles** | Cold/warm startup (`StartupTimingMetric`) & scroll frame timing (`FrameTimingMetric`) | AndroidX Macrobenchmark + Baseline Profiles | `./gradlew :benchmark:connectedBenchmarkAndroidTest` |
| **Backend (Supabase)** | Edge Functions lint/format/tests + Postgres RLS isolation (`pgTAP`) | Deno CLI + Supabase CLI | `deno test` / `supabase test db` |

## Current Measured Coverage (2026-12-11)

- **`:core:domain`** (`:core:domain:koverLog`): **84.0426%** line coverage
- **`:blocker:engine`** (`:blocker:engine:koverLogDebug`): **88.2576%** line coverage (excluding Hilt generated code, Compose UI activities, and Android framework lifecycle entrypoints)
