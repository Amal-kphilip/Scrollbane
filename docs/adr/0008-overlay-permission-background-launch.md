# ADR-0008: Overlay Permission & Notification Fallback for Background Launch

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Android 10+ restricts starting Activities from background services unless an `AccessibilityService` is active or `SYSTEM_ALERT_WINDOW` ("Display over other apps") is granted.

## Decision
Include `SYSTEM_ALERT_WINDOW` in the onboarding permissions checklist so `BlockerMonitorService` can launch `BlockActivity` reliably when Accessibility is off, and wrap `startActivity()` in `BlockerLauncher` with a high-priority `FullScreenIntent` notification fallback if the OS still denies the launch.

## Alternatives Considered
- **AccessibilityService only:** Leaves users unprotected if Accessibility is toggled off.
- **Toast/Notification only:** Easily ignored by users mid-scroll.

## Consequences
- Reliable block screen delivery across stock Android and strict OEM ROMs.
