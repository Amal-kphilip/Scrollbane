# Security & Threat Model

Scrollbane enforces device-level focus policies locally while treating the client as **untrusted** for gamification rewards and leaderboard state.

## STRIDE Threat Model

| Category | Threat | Mitigation | Residual Risk |
| :--- | :--- | :--- | :--- |
| **Tampering** | User changes system wall-clock or timezone to expire a focus session early. | Active countdowns use monotonic `SystemClock.elapsedRealtime()`, immune to wall-clock/timezone edits. `TIME_SET` / `TIMEZONE_CHANGED` broadcast receivers re-evaluate schedules. | Device reboot resets `elapsedRealtime`; mitigated by persisting `accumulatedMs` every 60s and on `ACTION_SCREEN_OFF`, then rehydrating on `BOOT_COMPLETED`. |
| **Tampering** | User force-stops app or revokes AccessibilityService during a session. | `BlockerMonitorService` runs as `START_STICKY` `specialUse` foreground service and automatically falls back to `UsageStatsManager.queryEvents` polling with a 10s lookback window. | On aggressive OEMs, user-initiated Force Stop halts all services until next launch/alarm. Mitigated by OEM Background Settings guide. |
| **Tampering** | User opens App Info / Settings / Package Installer to uninstall Scrollbane during Beast Mode. | `BlockPolicyEvaluator.isBeastModeTamperTarget()` detects Settings/PackageInstaller windows referencing Scrollbane while `strict == true` and immediately covers them with `BlockActivity`. | Requires AccessibilityService active; if disabled beforehand, Settings cannot be intercepted. |
| **Elevation / Spoofing** | Modified client submits forged XP or inflated session durations to Supabase. | Clients cannot write `xp_ledger`, `user_stats`, or `cohort_members` (blocked by RLS). `submit-session` Edge Function validates Play Integrity token, server timestamps, daily caps, and overlaps. | Rooted devices could spoof Play Integrity basic verdict; enforced `STRONG`/`DEVICE` integrity checks can be tightened in Edge Function config. |
| **Repudiation / Replay** | Duplicate `submit-session` requests replay XP grants on flaky networks. | Every session carries a UUID `idempotencyKey`; `xp_ledger(source_id)` enforces uniqueness and deduplicates retries. | None for duplicate submissions. |
| **Information Disclosure** | Leakage of per-app screen-time or usage history to backend/other users. | App usage stats and package lists stay **strictly on-device** in Room. Only aggregate session durations and XP events sync to Supabase. Leaderboard RPC projects only `username`, `avatar_color`, and `weekly_xp`. | Local device backup disabled (`android:allowBackup="false"`). |
| **Token Theft** | Extraction of auth refresh tokens from app storage. | Auth tokens are stored in Android Keystore-backed `EncryptedSharedPreferences`. No service-role keys exist in client binaries or Git history. | Rooted device memory inspection remains out of scope for standard mobile threat models. |
