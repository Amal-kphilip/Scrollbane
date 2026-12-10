package com.amalkphilip.scrollbane.core.data.repository

import com.amalkphilip.scrollbane.core.database.dao.StatsDao
import com.amalkphilip.scrollbane.core.domain.model.DailyStat
import com.amalkphilip.scrollbane.core.domain.model.HomeStatsSummary
import com.amalkphilip.scrollbane.core.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomStatsRepository
    @Inject
    constructor(
        private val statsDao: StatsDao,
    ) : StatsRepository {
        override fun observeHomeStats(todayKey: String): Flow<HomeStatsSummary> =
            combine(
                statsDao.observeRecentStats(),
                statsDao.observeBestDayMs(),
            ) { recentEntities, bestDay ->
                val recent = recentEntities.map { DailyStat(it.date, it.blockedMs, it.goalMet) }
                val todayBlocked = recent.firstOrNull { it.date == todayKey }?.blockedMs ?: 0L
                val streak = calculateStreak(recent, todayKey)
                val xpEstimate = recent.sumOf { (it.blockedMs / 3600_000L).toInt() * 10 }
                HomeStatsSummary(
                    streakDays = streak,
                    totalXp = xpEstimate,
                    todayBlockedMs = todayBlocked,
                    bestDayMs = bestDay ?: todayBlocked,
                    recentDays = recent,
                )
            }

        private fun calculateStreak(
            stats: List<DailyStat>,
            todayKey: String,
        ): Int {
            val map = stats.associateBy { it.date }
            var cursor = runCatching { LocalDate.parse(todayKey) }.getOrDefault(LocalDate.now())
            var streak = 0
            if (map[cursor.toString()]?.goalMet == true) {
                streak += 1
            }
            cursor = cursor.minusDays(1)
            while (map[cursor.toString()]?.goalMet == true) {
                streak += 1
                cursor = cursor.minusDays(1)
            }
            return streak
        }
    }
