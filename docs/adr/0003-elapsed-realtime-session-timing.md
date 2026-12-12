# ADR-0003: Monotonic `elapsedRealtime` Session Timing

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Users attempting to bypass an active focus session or Beast Mode lock could change the device's system clock forward or switch timezones.

## Decision
Track active session countdowns and `IntentionGatekeeper` pass expirations using `SystemClock.elapsedRealtime()` (monotonic uptime including deep sleep), while using wall-clock (`ZonedDateTime`) only for recurring daily schedules. Persist `accumulatedMs` to Room every 60 seconds and on `ACTION_SCREEN_OFF`, and rehydrate on `BOOT_COMPLETED`.

## Alternatives Considered
- **Wall-clock `System.currentTimeMillis()`:** Trivial to bypass via Settings -> Date & Time.
- **Server-only countdowns:** Breaks offline-first operation.

## Consequences
- Clock and timezone changes cannot shorten an active session.
- Requires reboot rehydration (`BootReceiver`) because `elapsedRealtime()` resets to 0 on reboot.
