# Performance & Optimization

## Methodology

Scrollbane tracks startup latency, frame stability, Compose compiler stability, R8 binary size, and battery impact using reproducible tooling rather than estimates.

---

## 1. R8 Full Mode & Binary Size

- **Measurement date:** 2026-12-11
- **Build variant:** `:app:assembleRelease` (`isMinifyEnabled = true`, `isShrinkResources = true`, R8 full mode)
- **Measured APK size (`app-release-unsigned.apk`):** **1.82 MB** (`1,911,779` bytes)

---

## 2. Compose Compiler Stability

- **Measurement date:** 2026-12-11
- **Command:** `./gradlew :app:assembleRelease -PcomposeCompilerReports=true`
- **Kotlin / Compose Compiler:** Kotlin `2.1.20` with Strong Skipping Mode enabled.
- **`:app` metrics (`app_release-module.json`):**
  - `restartableComposables`: **17**
  - `skippableComposables`: **9** (top-level navigation routes `ScrollbaneRootNav` and `AppPickerEditRoute` are `restartable skippable`; remaining 8 are inline `NavHost` destination lambdas).
  - Repository parameters passed to root composables are flagged as unstable by type, and safely skipped by Strong Skipping Mode via instance equality.

---

## 3. Baseline Profiles & Macrobenchmarks

- **Modules:** `:baselineprofile` (`BaselineProfileGenerator`) and `:benchmark` (`ScrollbaneBenchmarks`)
- **Metrics configured:**
  - `StartupTimingMetric` (Cold `CompilationMode.None()` vs `CompilationMode.Partial()`, Warm `CompilationMode.Partial()`)
  - `FrameTimingMetric` (Tab switching and scrolling across `Home`, `Schedules`, and `Leaderboard`)
- **Note:** Run `./gradlew :benchmark:connectedBenchmarkAndroidTest` on a physical device or API 34+ emulator, or trigger the `benchmark.yml` GitHub Actions workflow (`workflow_dispatch`). Local `Pixel_7_Pro` AVD runs hit host disk-space limits during snapshot/data allocation; measured CI/device numbers will be appended here once collected on a clean runner.

---

## 4. Runtime Diagnostics (Debug Builds)

- **JankStats (`androidx.metrics:metrics-performance`):** Attached in `MainActivity` via `DebugJankTracker` (debug-only source set; zero-cost no-op in `release` and `benchmark` builds). Logs any frame exceeding the refresh deadline with active UI states.
- **StrictMode:** Enabled in `ScrollbaneApp.onCreate()` for `BuildConfig.DEBUG` to detect accidental main-thread network calls, slow calls, leaked SQLite objects, closables, and activity leaks.
- **LeakCanary:** Included via `debugImplementation` for automatic heap-leak detection during debug sessions.

---

## 5. Battery & Background Efficiency

- **Zero-polling primary path:** When `ScrollbaneAccessibilityService` is enabled, foreground detection is purely event-driven via `TYPE_WINDOW_STATE_CHANGED` — no timer loop runs for app detection.
- **Screen-off idle throttling:** When using the `UsageStatsManager` fallback, `BlockerMonitorService` listens to `ACTION_SCREEN_OFF` / `ACTION_SCREEN_ON` / `ACTION_USER_PRESENT` via `PowerManager.isInteractive()` and suspends `queryEvents` polling while the screen is off.
- **10-second overlap lookback:** Queries `(lastPolledWallMs - 10_000L)` instead of wide multi-minute scans on every tick, keeping IPC overhead minimal while preventing missed boundary transitions.
- **Exact alarms:** Uses `USE_EXACT_ALARM` (API 33+) / `SCHEDULE_EXACT_ALARM` (<= API 32) with `WorkManager` fallback only when exact-alarm permission is unavailable.
