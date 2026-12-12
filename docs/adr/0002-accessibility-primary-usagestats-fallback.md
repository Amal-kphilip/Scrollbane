# ADR-0002: AccessibilityService Primary Detector with UsageStats Fallback

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Blocking distracting apps immediately on launch requires knowing which package just entered the foreground. Android offers two mechanisms: `AccessibilityService` (`TYPE_WINDOW_STATE_CHANGED`) and `UsageStatsManager.queryEvents()`.

## Decision
Use `ScrollbaneAccessibilityService` as the **primary** zero-polling detector (plus Beast Mode tamper detection on Settings/PackageInstaller), and fall back to `BlockerMonitorService` polling `UsageStatsManager.queryEvents` with a 10-second overlap lookback window (paused when screen is off) whenever Accessibility is disabled or revoked.

## Alternatives Considered
- **`UsageStatsManager` only:** Works without Accessibility, but requires continuous polling while the screen is interactive and cannot inspect window content/title for Beast Mode uninstall protection or URL-bar website blocking.
- **`AccessibilityService` only:** Instant and zero-polling, but if the user or OEM disables Accessibility mid-session, blocking would silently stop.

## Consequences
- Zero-polling battery efficiency when Accessibility is enabled, with seamless resilience if revoked.
- Requires Google Play's prominent disclosure screen before redirecting users to Accessibility settings.
