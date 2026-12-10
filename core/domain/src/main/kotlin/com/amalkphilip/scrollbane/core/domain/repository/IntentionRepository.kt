package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.model.HomeStatsSummary
import kotlinx.coroutines.flow.Flow

interface IntentionRepository {
    fun observeIntentionsForDate(dateKey: String): Flow<List<AppIntention>>

    suspend fun getIntentionForApp(
        packageName: String,
        dateKey: String,
    ): AppIntention?

    suspend fun upsertIntention(
        packageName: String,
        appLabel: String,
        maxOpens: Int,
        minutesPerOpen: Int,
    )

    suspend fun deleteIntention(packageName: String)

    suspend fun recordOpen(
        packageName: String,
        dateKey: String,
    )
}

interface StatsRepository {
    fun observeHomeStats(todayKey: String): Flow<HomeStatsSummary>
}
