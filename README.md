# Scrollbane

**Defeat the scroll.** — An offline-first, gamified app & website blocker for Android built with **Kotlin 2.x**, **Jetpack Compose**, **Clean Architecture**, and **Supabase**.

> **🚧 Work in progress — not yet released.** No release builds, version tags, or Play Store binaries are published yet.

[![Android CI](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/ci.yml/badge.svg)](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/ci.yml)
[![CodeQL](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/codeql.yml/badge.svg)](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/codeql.yml)
[![Security Scan](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/security.yml/badge.svg)](https://github.com/Amal-kphilip/Scrollbane/actions/workflows/security.yml)
[![License: Apache-2.0](https://img.shields.io/badge/License-Apache--2.0-blue.svg)](LICENSE)
![Kotlin](https://img.shields.io/badge/Kotlin-2.1.20-7F52FF.svg)
![minSdk](https://img.shields.io/badge/minSdk-26-3DDC84.svg)

---

## Screenshots

| Home & Flip Clock | Block Screen (Beast Mode) | Scheduled Sessions | Leaderboard | Screen Time |
| :---: | :---: | :---: | :---: | :---: |
| <img src="docs/images/home.png" width="180" alt="Home screen" /> | <img src="docs/images/block_screen.png" width="180" alt="Block screen" /> | <img src="docs/images/schedules.png" width="180" alt="Schedules screen" /> | <img src="docs/images/leaderboard.png" width="180" alt="Leaderboard screen" /> | <img src="docs/images/screentime.png" width="180" alt="Screen Time screen" /> |

---

## Key Features

| Feature | Status | Notes |
| :--- | :---: | :--- |
| **Dual-path App Blocking Engine** | ✅ Done | Event-driven `AccessibilityService` + `UsageStatsManager` 10s-overlap fallback (`BlockerMonitorService`) |
| **Beast Mode (Strict) + Emergency Unlock** | ✅ Done | Blocks Settings/PackageInstaller tampering; 60s typed-phrase emergency unlock forfeits XP |
| **App Intentions** | ✅ Done | Per-app daily open caps, interstitial prompt, per-open timer, midnight reset |
| **Overnight & Weekday Schedules** | ✅ Done | `AlarmManager` exact alarms (`USE_EXACT_ALARM`/`SCHEDULE_EXACT_ALARM`) + `WorkManager` fallback |
| **Gamification & Weekly Cohorts** | ✅ Done | Server-authoritative XP, streaks, 5 league tiers, weekly Monday 00:00 UTC rollover |
| **Screen Time Analytics** | ✅ Done | Computed locally from `UsageEvents` (last 7 days + per-app breakdown) |
| **Website / URL-Bar Blocking** | 🛠 In Progress | Browser URL-bar node IDs wired in `WebsiteBlocker`; expanding domain rule UI |
| **CI Macrobenchmark & Generated Profile** | 📋 Planned | `:baselineprofile` & `:benchmark` modules in place; CI `workflow_dispatch` runner ready |

---

## Engineering Highlights

- **Resilient Blocking Engine (`:blocker:engine`):** Uses `ScrollbaneAccessibilityService` (`TYPE_WINDOW_STATE_CHANGED`) for zero-polling detection, falling back to `BlockerMonitorService` (`foregroundServiceType="specialUse"`) with a 10-second `UsageEvents` overlap lookback window, `ACTION_SCREEN_OFF` idle throttling, a 30-minute OS UsageStats stall detector, and a `FullScreenIntent` notification fallback if background `startActivity()` is blocked.
- **Clock-Tamper-Resistant Timing:** Active session countdowns use monotonic `SystemClock.elapsedRealtime()`, checkpointing `accumulatedMs` to Room every 60 seconds and on `ACTION_SCREEN_OFF` with automatic rehydration on `BOOT_COMPLETED`.
- **Server-Authoritative Gamification:** Clients never write XP or streak columns. Completed sessions queue in a local Room outbox and sync via `WorkManager` to the `submit-session` Supabase Edge Function, which validates timestamps, daily caps, overlaps, Play Integrity tokens, and UUID idempotency keys before writing `xp_ledger`.
- **Measured Quality & Binary Hygiene:** **84.04%** Kover line coverage on `:core:domain`, **88.26%** on `:blocker:engine`, **1.82 MB** R8-shrunk release APK, plus `ktlint`, `Detekt`, Android Lint SARIF, `CodeQL`, `Gitleaks`, and `pgTAP` RLS verification in CI.

---

## Architecture

### System Context

```mermaid
flowchart LR
    User(["Android User"])
    App["Scrollbane Android App<br/>(Compose + Room + Blocker Engine)"]
    OS["Android OS Services<br/>(AccessibilityService, UsageStatsManager,<br/>AlarmManager, WorkManager)"]
    PlayIntegrity["Google Play Integrity API"]
    SupaAuth["Supabase Auth<br/>(Google / Email OTP)"]
    SupaEdge["Supabase Edge Functions<br/>(submit-session, weekly-league-rollover, delete-account)"]
    SupaDB[("Supabase Postgres + RLS<br/>(profiles, xp_ledger, cohorts)")]

    User -->|Focus sessions, schedules, intentions| App
    App <-->|Foreground detection, exact alarms, FGS| OS
    App -->|Attestation token| PlayIntegrity
    App <-->|JWT session| SupaAuth
    App -->|Outbox sync with idempotency key| SupaEdge
    SupaEdge -->|Verify token| PlayIntegrity
    SupaEdge -->|Service-role write XP & cohorts| SupaDB
    App -->|Read-only RLS / RPC leaderboard| SupaDB
```

### Module Dependency Graph

```mermaid
flowchart TD
    app[":app"]
    baselineprofile[":baselineprofile"]
    benchmark[":benchmark"]
    blocker_engine[":blocker:engine"]
    core_data[":core:data"]
    core_database[":core:database"]
    core_designsystem[":core:designsystem"]
    core_domain[":core:domain"]
    feature_home[":feature:home"]
    feature_leaderboard[":feature:leaderboard"]
    feature_onboarding[":feature:onboarding"]
    feature_schedules[":feature:schedules"]
    feature_screentime[":feature:screentime"]

    app --> baselineprofile
    app --> blocker_engine
    app --> core_data
    app --> core_database
    app --> core_designsystem
    app --> core_domain
    app --> feature_home
    app --> feature_leaderboard
    app --> feature_onboarding
    app --> feature_schedules
    app --> feature_screentime
    blocker_engine --> core_designsystem
    blocker_engine --> core_domain
    core_data --> core_database
    core_data --> core_domain
    core_database --> core_domain
    feature_home --> blocker_engine
    feature_home --> core_designsystem
    feature_home --> core_domain
    feature_leaderboard --> core_designsystem
    feature_leaderboard --> core_domain
    feature_onboarding --> core_designsystem
    feature_onboarding --> core_domain
    feature_schedules --> blocker_engine
    feature_schedules --> core_designsystem
    feature_schedules --> core_domain
    feature_screentime --> core_designsystem
    feature_screentime --> core_domain
```

See [docs/architecture.md](docs/architecture.md) for all 8 architecture diagrams (Clean Architecture layers, Blocking Engine sequence, Session state machine, Offline-first sync, Security boundaries, and Room/Postgres ER schema).

---

## Tech Stack

| Layer | Technology |
| :--- | :--- |
| **Language & UI** | Kotlin `2.1.20`, Jetpack Compose, Material 3, Navigation Compose (type-safe routes) |
| **Architecture & DI** | Multi-module Clean Architecture + MVVM/UDF, Hilt (`hilt-android`, `hilt-work`) |
| **Local Storage** | Room (`2.7.1`), DataStore Preferences, Keystore-backed `EncryptedSharedPreferences` |
| **Background & Engine** | `AccessibilityService`, `UsageStatsManager`, `AlarmManager`, `WorkManager`, `specialUse` FGS |
| **Backend** | Supabase (Postgres 15 + Row Level Security + Deno TypeScript Edge Functions) |
| **Quality & Perf** | Kover (`0.9.1`), JUnit 5, MockK, Turbine, ktlint, Detekt, JankStats, LeakCanary, Macrobenchmark, R8 |

---

## Project Structure

```text
Scrollbane/
├── app/                     # Single-activity shell, root navigation, R8 rules, debug diagnostics
├── blocker/engine/          # AccessibilityService, BlockerMonitorService, BlockActivity, Alarms
├── core/
│   ├── designsystem/        # Custom tokens, FlipClock, WeekArcCarousel, PrimaryButton3D, Catalog
│   ├── domain/              # Pure Kotlin models, ScheduleCalculator, repository interfaces
│   ├── database/            # Room entities, DAOs, migrations
│   └── data/                # Repository impls, DataStore, Keystore tokens, WorkManager sync
├── feature/
│   ├── home/                # Home dashboard, FlipClock, Block Mode/Duration/Intention sheets
│   ├── schedules/           # Scheduled sessions editor & preset ideas
│   ├── leaderboard/         # Weekly cohort leagues & rank list
│   ├── screentime/          # UsageEvents ring & per-app breakdown
│   └── onboarding/          # Value tour, prominent disclosures, permissions checklist, auth
├── baselineprofile/         # Baseline Profile generator module
├── benchmark/               # Macrobenchmark startup & frame-timing tests
├── supabase/                # SQL migrations, pgTAP RLS tests, Deno Edge Functions
└── docs/                    # Architecture, ADRs (0001–0009), Security, Testing, Performance, OEM
```

---

## Getting Started

### Prerequisites
- **JDK 21**
- **Android Studio** with Android SDK 36 (`compileSdk = 36`, `targetSdk = 35`, `minSdk = 26`)
- Optional for backend tests: **Supabase CLI** & **Deno v2.x**

### Setup & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/Amal-kphilip/Scrollbane.git
   cd Scrollbane
   ```
2. Local offline builds work out of the box using `secrets.defaults.properties`. To test Supabase sync, copy `.env.example` to `.env` or add `SUPABASE_URL` / `SUPABASE_PUBLISHABLE_KEY` to `local.properties` (gitignored).
3. Run static analysis, unit tests, and Kover verification:
   ```bash
   ./gradlew ktlintCheck detekt :core:domain:koverVerify :blocker:engine:koverVerifyDebug verifyModuleGraph
   ```
4. Assemble & install the debug app:
   ```bash
   ./gradlew :app:installDebug
   ```
5. Run local Supabase & Deno tests:
   ```bash
   deno test supabase/functions
   supabase start && supabase test db
   ```

---

## Documentation

- [Architecture Overview (8 Mermaid Diagrams)](docs/architecture.md)
- [Architecture Decision Records (ADR-0001 – ADR-0009)](docs/adr/README.md)
- [Security & STRIDE Threat Model](docs/security.md)
- [Testing Strategy & Coverage](docs/testing.md)
- [Performance & Optimization](docs/performance.md)
- [OEM Background Compatibility](docs/oem-compatibility.md)
- [Contributing](CONTRIBUTING.md) · [Security Policy](SECURITY.md) · [Changelog](CHANGELOG.md)

---

## License

Licensed under the [Apache License 2.0](LICENSE).

**Author:** Amal K Philip ([@Amal-kphilip](https://github.com/Amal-kphilip))
