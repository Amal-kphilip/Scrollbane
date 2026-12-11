package com.amalkphilip.scrollbane.core.domain.schedule

import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ScheduleCalculatorTest {
    private val zone = ZoneId.of("America/New_York")

    private fun nightMode() =
        BlockSchedule(
            id = "night",
            name = "Night Mode",
            emoji = "🌙",
            startMin = 22 * 60,
            endMin = 5 * 60,
            daysMask = ScheduleCalculator.EVERY_DAY_MASK,
            strict = true,
            enabled = true,
            xpReward = 100,
            blockedPackages = setOf("com.instagram.android"),
        )

    @Test
    fun `overnight schedule is active before midnight and after midnight`() {
        val s = nightMode()
        val at2300 = ZonedDateTime.of(2026, 12, 10, 23, 0, 0, 0, zone)
        val at0330 = ZonedDateTime.of(2026, 12, 11, 3, 30, 0, 0, zone)
        val at0600 = ZonedDateTime.of(2026, 12, 11, 6, 0, 0, 0, zone)

        assertTrue(ScheduleCalculator.isScheduleActiveAt(s, at2300))
        assertTrue(ScheduleCalculator.isScheduleActiveAt(s, at0330))
        assertFalse(ScheduleCalculator.isScheduleActiveAt(s, at0600))
        assertEquals(420, s.durationMinutes)
    }

    @Test
    fun `overlapping schedules merge blocked packages`() {
        val s1 = nightMode().copy(startMin = 9 * 60, endMin = 12 * 60, blockedPackages = setOf("a.app"))
        val s2 = nightMode().copy(id = "s2", startMin = 10 * 60, endMin = 14 * 60, blockedPackages = setOf("b.app"))
        val at1100 = ZonedDateTime.of(2026, 12, 10, 11, 0, 0, 0, zone)

        val merged = ScheduleCalculator.mergeActiveBlockedPackages(listOf(s1, s2), at1100, emptySet())
        assertEquals(setOf("a.app", "b.app"), merged)
    }

    @Test
    fun `paused schedule is inactive on paused date`() {
        val at2300 = ZonedDateTime.of(2026, 12, 10, 23, 0, 0, 0, zone)
        val s = nightMode().copy(pausedUntilDate = "2026-12-10")
        assertFalse(ScheduleCalculator.isScheduleActiveAt(s, at2300))
    }
}
