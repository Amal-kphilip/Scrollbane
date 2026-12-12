# Scrollbane Architecture

Scrollbane is an offline-first, gamified app and website blocker for Android built with **Kotlin 2.x**, **Jetpack Compose**, **Clean Architecture**, **Hilt**, **Room**, and **Supabase**.

---

## 1. System Context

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

Scrollbane runs all blocking, scheduling, and screen-time tracking **locally on-device** with zero network dependency. Supabase handles authentication, server-authoritative XP validation, and weekly cohort leaderboards.

---

## 2. Module Dependency Graph

Generated deterministically from Gradle via `./gradlew generateModuleGraph` (see [module-graph.mmd](module-graph.mmd) and verified in CI by `verifyModuleGraph`):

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

Feature modules depend only on `:core:domain`, `:core:designsystem`, and (where session control is needed) `:blocker:engine`. Pure Kotlin `:core:domain` has zero Android framework dependencies.

---

## 3. Clean Architecture Layers

```mermaid
flowchart TB
    subgraph UI["Presentation Layer (:feature:*, :core:designsystem)"]
        Screen["Compose Screens<br/>(Stateless UDF)"]
        VM["ViewModels<br/>(StateFlow&lt;UiState&gt;)"]
        Screen <--> VM
    end

    subgraph Domain["Domain Layer (:core:domain)"]
        Models["Immutable Models &<br/>ScheduleCalculator"]
        RepoIf["Repository Interfaces"]
    end

    subgraph Data["Data & Engine (:core:data, :core:database, :blocker:engine)"]
        RepoImpl["Repository Implementations"]
        RoomDB[("Room Database")]
        Prefs["Proto/Preferences DataStore &<br/>EncryptedSharedPreferences"]
        Engine["Blocker Engine<br/>(AccessibilityService + FGS)"]
    end

    VM --> Models
    VM --> RepoIf
    RepoImpl -.->|implements| RepoIf
    RepoImpl --> RoomDB
    RepoImpl --> Prefs
    Engine --> RepoIf
```

Unidirectional Data Flow (UDF) keeps UI state immutable inside `StateFlow`, while `:core:domain` defines pure-Kotlin contracts implemented by `:core:data` and consumed by `:blocker:engine`.

---

## 4. Blocking Engine Sequence

```mermaid
sequenceDiagram
    participant User
    participant OS as Android OS
    participant A11y as ScrollbaneAccessibilityService
    participant FGS as BlockerMonitorService
    participant Policy as BlockPolicyEvaluator
    participant Launcher as BlockerLauncher
    participant BlockUI as BlockActivity

    User->>OS: Opens target app (e.g. Instagram)
    alt AccessibilityService Enabled (Primary)
        OS->>A11y: TYPE_WINDOW_STATE_CHANGED (pkg)
        A11y->>Policy: shouldBlockPackage(pkg, session, essentials)
        Policy-->>A11y: true (or Beast Mode tamper target)
        A11y->>Launcher: launchBlockScreen(pkg, beastMode)
    else AccessibilityService Off (Fallback)
        FGS->>OS: queryEvents(lastPolled - 10s, now)
        OS-->>FGS: ACTIVITY_RESUMED (pkg)
        FGS->>Policy: shouldBlockPackage(pkg, session, essentials)
        Policy-->>FGS: true
        FGS->>Launcher: launchBlockScreen(pkg, beastMode)
    end
    Launcher->>BlockUI: startActivity(NEW_TASK | CLEAR_TOP | SINGLE_TOP)
    Launcher-->>OS: On SecurityException -> High-priority FullScreenIntent Notification
    BlockUI-->>User: "You're focusing" + remaining timer + Go Home
```

When `AccessibilityService` is active, detection is event-driven with zero polling. When disabled, `BlockerMonitorService` polls `UsageStatsManager.queryEvents` with a 10-second overlap lookback window while the screen is interactive, and pauses polling on `ACTION_SCREEN_OFF`.

---

## 5. Session Lifecycle State Machine

```mermaid
stateDiagram-v2
    [*] --> Idle
    Idle --> Active: startSession(plannedMs, mode, strict)
    Active --> Active: checkpointAccumulated() every 60s & SCREEN_OFF
    Active --> Active: BootReceiver.rehydrateAfterBoot()
    Active --> Completed: remainingMs <= 0 (Alarm / Service)
    Active --> Cancelled: endSessionEarly() [Normal mode, 10s friction]
    Active --> EmergencyUnlocked: emergencyUnlock(phrase) [Beast Mode, 60s wait]
    Completed --> Idle: Outbox queued (+XP)
    Cancelled --> Idle: Outbox queued (0 XP)
    EmergencyUnlocked --> Idle: Outbox queued (0 XP, logged)
```

Active sessions measure duration via `SystemClock.elapsedRealtime()` so wall-clock or timezone changes cannot shorten or bypass a running timer.

---

## 6. Offline-First Sync & Gamification Pipeline

```mermaid
sequenceDiagram
    participant Engine as SessionController
    participant Room as Room (session_events / outbox)
    participant WM as SessionSyncWorker (WorkManager)
    participant Edge as submit-session Edge Function
    participant DB as Postgres (xp_ledger / user_stats)

    Engine->>Room: Persist finished session + idempotencyKey
    Engine->>WM: Enqueue OneTimeWork (CONNECTED)
    WM->>Edge: POST session_event + Play Integrity token
    Edge->>Edge: Validate timestamps, daily cap, overlaps, idempotencyKey
    Edge->>DB: Insert xp_ledger + update user_stats & cohort_members
    Edge-->>WM: 200 OK (authoritative XP & streak)
    WM->>Room: Mark session synced = true
```

Clients never write XP or streak columns directly; every reward is computed and persisted server-side using idempotency keys to guarantee at-most-once XP grants across retries.

---

## 7. Security & Trust Boundaries

```mermaid
flowchart LR
    subgraph Untrusted["Client Device (Untrusted for XP)"]
        Client["Scrollbane App"]
        LocalStore["Keystore-backed EncryptedSharedPreferences"]
    end

    subgraph Trusted["Supabase Backend (Trusted)"]
        RLS["Postgres RLS Policies<br/>(auth.uid() = user_id)"]
        Edge["Edge Functions<br/>(Service Role Key)"]
        RPC["Security-Definer RPC<br/>(get_leaderboard)"]
    end

    Client -->|JWT Bearer| RLS
    Client -->|JWT + Integrity Token| Edge
    Client -->|Read cohort rank| RPC
    Edge -->|Validated writes| RLS
```

---

## 8. Database Schema (Local Room & Supabase Postgres)

```mermaid
erDiagram
    LOCAL_SESSIONS {
        string id PK
        long startedAtWallMs
        long startedAtElapsedMs
        long accumulatedMs
        long plannedMs
        string mode
        boolean strict
        string status
        boolean synced
        string idempotencyKey
    }
    LOCAL_SCHEDULES {
        string id PK
        string name
        string emoji
        int startMin
        int endMin
        int daysMask
        boolean strict
        boolean enabled
    }
    LOCAL_INTENTIONS {
        string packageName PK
        int maxOpensPerDay
        int minutesPerOpen
    }
    LOCAL_INTENTION_USAGE {
        string packageName PK
        string date PK
        int opensUsed
        long usedMs
    }
    PROFILES {
        uuid id PK
        string username UK
        string avatar_color
    }
    XP_LEDGER {
        uuid id PK
        uuid user_id FK
        int amount
        string reason
        string source_id UK
    }
    COHORT_MEMBERS {
        uuid cohort_id FK
        uuid user_id FK
        int weekly_xp
    }

    PROFILES ||--o{ XP_LEDGER : "earns"
    PROFILES ||--o{ COHORT_MEMBERS : "competes_in"
```
