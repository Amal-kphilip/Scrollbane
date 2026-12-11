package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTime
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTimeSummary
import java.time.LocalDate

interface ScreenTimeRepository {
    suspend fun getDailyScreenTime(date: LocalDate): DailyScreenTime

    suspend fun getWeeklySummaries(endDate: LocalDate): List<DailyScreenTimeSummary>
}
