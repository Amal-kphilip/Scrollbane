package com.amalkphilip.scrollbane.core.data.repository

import com.amalkphilip.scrollbane.core.data.auth.TokenStorage
import com.amalkphilip.scrollbane.core.data.remote.SupabaseApiClient
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardEntry
import com.amalkphilip.scrollbane.core.domain.model.LeaderboardSnapshot
import com.amalkphilip.scrollbane.core.domain.model.LeagueTier
import com.amalkphilip.scrollbane.core.domain.repository.LeaderboardRepository
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.temporal.ChronoUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SupabaseLeaderboardRepository
    @Inject
    constructor(
        private val apiClient: SupabaseApiClient,
        private val tokenStorage: TokenStorage,
    ) : LeaderboardRepository {
        override suspend fun fetchLeaderboard(): LeaderboardSnapshot {
            val todayUtc = LocalDate.now(ZoneOffset.UTC)
            val nextMonday =
                todayUtc.with(DayOfWeek.MONDAY).let {
                    if (!it.isAfter(todayUtc)) it.plusWeeks(1) else it
                }
            val daysLeft =
                ChronoUnit.DAYS
                    .between(todayUtc, nextMonday)
                    .toInt()
                    .coerceAtLeast(1)

            val token = tokenStorage.accessToken
            if (!apiClient.isConfigured || token.isNullOrBlank()) {
                return LeaderboardSnapshot(
                    league = LeagueTier.BRONZE,
                    daysLeft = daysLeft,
                    entries = emptyList(),
                    requiresSignIn = true,
                )
            }

            val res =
                runCatching {
                    apiClient.postJson("/rest/v1/rpc/get_leaderboard", buildJsonObject {}, bearerToken = token)
                }.getOrNull()

            if (res == null || !res.isSuccessful) {
                return LeaderboardSnapshot(
                    league = LeagueTier.BRONZE,
                    daysLeft = daysLeft,
                    entries = emptyList(),
                    requiresSignIn = res?.code == 401,
                )
            }

            val arr = apiClient.json.parseToJsonElement(res.body).jsonArray
            var tier = 1
            var serverDaysLeft = daysLeft
            val entries =
                arr.map { elem ->
                    val obj = elem.jsonObject
                    tier = obj["tier"]?.jsonPrimitive?.intOrNull ?: tier
                    serverDaysLeft = obj["days_left"]?.jsonPrimitive?.intOrNull ?: serverDaysLeft
                    LeaderboardEntry(
                        userId = obj["user_id"]?.jsonPrimitive?.content.orEmpty(),
                        username = obj["username"]?.jsonPrimitive?.content ?: "user",
                        avatarColorHex = obj["avatar_color"]?.jsonPrimitive?.content ?: "#B2EBF2",
                        weeklyXp = obj["weekly_xp"]?.jsonPrimitive?.intOrNull ?: 0,
                        rank = obj["rank"]?.jsonPrimitive?.intOrNull ?: 1,
                        isCurrentUser = obj["is_current_user"]?.jsonPrimitive?.content == "true",
                    )
                }

            return LeaderboardSnapshot(
                league = LeagueTier.fromTier(tier),
                daysLeft = serverDaysLeft,
                entries = entries,
                requiresSignIn = false,
            )
        }
    }
