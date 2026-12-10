package com.amalkphilip.scrollbane.core.domain.gamification

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class XpCalculatorTest {
    @Test
    fun `incomplete session awards zero xp`() {
        assertEquals(0, XpCalculator.calculateSessionXp(durationMinutes = 60, completed = false, beastMode = false))
    }

    @Test
    fun `one hour normal session awards 10 xp`() {
        assertEquals(10, XpCalculator.calculateSessionXp(durationMinutes = 60, completed = true, beastMode = false))
    }

    @Test
    fun `one hour beast mode awards 15 xp`() {
        assertEquals(15, XpCalculator.calculateSessionXp(durationMinutes = 60, completed = true, beastMode = true))
    }

    @Test
    fun `schedule xp scales with duration`() {
        assertEquals(6, XpCalculator.calculateScheduleXp(20))
        assertEquals(98, XpCalculator.calculateScheduleXp(420))
    }
}
