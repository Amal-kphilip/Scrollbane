package com.amalkphilip.scrollbane.core.domain

import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.model.AuthState
import com.amalkphilip.scrollbane.core.domain.model.AuthUser
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.model.DailyStat
import com.amalkphilip.scrollbane.core.domain.model.HomeStatsSummary
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardEntry
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot
import com.amalkphilip.scrollbane.core.domain.model.LeagueTier
import com.amalkphilip.scrollbane.core.domain.model.PermissionsState
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.DayOfWeek
import java.time.ZoneId
import java.time.ZonedDateTime

class DomainModelsTest {
    @Test
    fun `permissions state computes coreBlockingReady and allGranted`() {
        val none = PermissionsState()
        assertFalse(none.coreBlockingReady)
        assertFalse(none.allGranted)

        val a11yOnly = PermissionsState(accessibility = true)
        assertTrue(a11yOnly.coreBlockingReady)

        val fallback = PermissionsState(usageAccess = true, overlay = true)
        assertTrue(fallback.coreBlockingReady)

        val all = PermissionsState(true, true, true, true, true, true)
        assertTrue(all.allGranted)
    }

    @Test
    fun `app intention remainingOpens and exhausted flags`() {
        val active = AppIntention("com.ig", "Instagram", maxOpensPerDay = 6, minutesPerOpen = 5, opensToday = 4)
        assertFalse(active.isExhausted)
        assertEquals(2, active.remainingOpens)

        val exhausted = active.copy(opensToday = 6)
        assertTrue(exhausted.isExhausted)
        assertEquals(0, exhausted.remainingOpens)
    }

    @Test
    fun `schedule formatting and day toggle work cleanly`() {
        assertEquals("12:00 AM", ScheduleCalculator.formatMinute(0))
        assertEquals("12:30 PM", ScheduleCalculator.formatMinute(12 * 60 + 30))
        assertEquals("10:00 PM - 5:00 AM", ScheduleCalculator.formatTimeRange(22 * 60, 5 * 60))

        val mask = ScheduleCalculator.toggleDay(0, DayOfWeek.MONDAY)
        assertTrue(ScheduleCalculator.isDayIncluded(mask, DayOfWeek.MONDAY))
        assertFalse(ScheduleCalculator.isDayIncluded(mask, DayOfWeek.TUESDAY))

        val daySchedule =
            BlockSchedule(
                id = "d",
                name = "Day",
                emoji = "☀️",
                startMin = 9 * 60,
                endMin = 11 * 60,
                daysMask = ScheduleCalculator.EVERY_DAY_MASK,
                strict = false,
                enabled = true,
                xpReward = 20,
            )
        assertFalse(daySchedule.isOvernight)
        assertEquals(120, daySchedule.durationMinutes)
        val at10 = ZonedDateTime.of(2026, 12, 10, 10, 0, 0, 0, ZoneId.of("UTC"))
        assertTrue(ScheduleCalculator.isScheduleActiveAt(daySchedule, at10))
        assertFalse(ScheduleCalculator.isScheduleActiveAt(daySchedule.copy(enabled = false), at10))
    }

    @Test
    fun `league tier, session, and auth models expose expected defaults`() {
        assertEquals(LeagueTier.GOLD, LeagueTier.fromTier(3))
        assertEquals(LeagueTier.BRONZE, LeagueTier.fromTier(99))

        val session =
            ActiveSession(
                id = "id",
                startedAtWallMs = 1L,
                startedAtElapsedMs = 100L,
                accumulatedMs = 200L,
                plannedMs = 1000L,
                mode = BlockMode.ALL_APPS,
                strict = true,
                blockedPackages = emptySet(),
                status = SessionStatus.ACTIVE,
                idempotencyKey = "k",
            )
        assertEquals(400L, session.elapsedTotalMs(300L))
        assertEquals(600L, session.remainingMs(300L))

        val snap =
            LeaderboardSnapshot(
                entries = listOf(LeaderboardEntry("u1", "amal", "#000", 10, 1, true)),
            )
        assertEquals(1, snap.entries.size)
        assertTrue(AuthState.SignedIn(AuthUser("u1", "a@b.c", "amal")).user.username == "amal")
        assertEquals(60, UserPreferences().defaultDurationMinutes)
        assertEquals(0, HomeStatsSummary(recentDays = listOf(DailyStat("2026-12-10", 0L, false))).streakDays)
        assertEquals("Ig", InstalledApp("com.ig", "Ig", false).label)
    }
}
