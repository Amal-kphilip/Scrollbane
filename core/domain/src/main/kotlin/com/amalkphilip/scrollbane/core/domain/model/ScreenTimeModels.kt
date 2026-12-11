package com.amalkphilip.scrollbane.core.domain.model

import java.time.LocalDate

data class AppUsageEntry(
    val packageName: String,
    val appLabel: String,
    val durationMs: Long,
)

data class DailyScreenTimeSummary(
    val date: LocalDate,
    val totalMs: Long,
)

data class DailyScreenTime(
    val date: LocalDate,
    val totalMs: Long,
    val apps: List<AppUsageEntry>,
)
