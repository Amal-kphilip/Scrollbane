package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot

interface LeaderboardRepository {
    suspend fun fetchLeaderboard(): LeaderboardSnapshot
}
