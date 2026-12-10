package com.amalkphilip.scrollbane.core.domain.model

data class AppIntention(
    val packageName: String,
    val appLabel: String,
    val maxOpensPerDay: Int,
    val minutesPerOpen: Int,
    val opensToday: Int = 0,
    val usedMsToday: Long = 0L,
) {
    val isExhausted: Boolean get() = opensToday >= maxOpensPerDay
    val remainingOpens: Int get() = (maxOpensPerDay - opensToday).coerceAtLeast(0)
}

data class DailyStat(
    val date: String,
    val blockedMs: Long,
    val goalMet: Boolean,
)

data class HomeStatsSummary(
    val streakDays: Int = 0,
    val totalXp: Int = 0,
    val todayBlockedMs: Long = 0L,
    val bestDayMs: Long = 0L,
    val recentDays: List<DailyStat> = emptyList(),
)
