package com.amalkphilip.scrollbane.core.domain.gamification

object XpCalculator {
    const val BASE_XP_PER_HOUR = 10
    const val XP_PER_15_MIN = 2.5
    const val BEAST_MODE_MULTIPLIER = 1.5
    const val INTENTION_RESPECTED_XP_PER_APP = 5

    fun calculateSessionXp(
        durationMinutes: Int,
        completed: Boolean,
        beastMode: Boolean,
    ): Int {
        if (!completed || durationMinutes < 15) return 0
        val quarters = durationMinutes / 15
        val baseXp = quarters * XP_PER_15_MIN
        val multiplied = if (beastMode) baseXp * BEAST_MODE_MULTIPLIER else baseXp
        return multiplied.toInt()
    }

    fun calculateScheduleXp(durationMinutes: Int): Int {
        if (durationMinutes <= 0) return 0
        val hours = durationMinutes / 60.0
        return (hours * BASE_XP_PER_HOUR * 1.4).toInt().coerceAtLeast(6)
    }
}
