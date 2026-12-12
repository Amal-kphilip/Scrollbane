# ADR-0007: Exact Alarms with WorkManager Fallback for Schedules

- **Status:** Accepted
- **Date:** 2026-12-10

## Context
Scheduled focus sessions (including overnight windows like 22:00–05:00) must activate and deactivate on time even under Android Doze mode.

## Decision
Use `AlarmManager.setExactAndAllowWhileIdle()` via `ScheduleAlarmManager` (`USE_EXACT_ALARM` on API 33+, `SCHEDULE_EXACT_ALARM` on <= API 32), re-evaluate on `ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED`, and fall back to `WorkManager` `OneTimeWorkRequest` if exact alarm scheduling is denied.

## Alternatives Considered
- **WorkManager only:** Periodic/delayed work can be deferred by 15+ minutes in Doze.

## Consequences
- Sub-second schedule boundary accuracy when exact alarms are permitted, with graceful degradation otherwise.
