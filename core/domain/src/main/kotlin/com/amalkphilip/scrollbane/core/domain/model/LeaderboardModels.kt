package com.amalkphilip.scrollbane.core.domain.model

enum class LeagueTier(
    val tier: Int,
    val displayName: String,
) {
    BRONZE(1, "Bronze League"),
    SILVER(2, "Silver League"),
    GOLD(3, "Gold League"),
    SAPPHIRE(4, "Sapphire League"),
    DIAMOND(5, "Diamond League"),
    ;

    companion object {
        fun fromTier(tier: Int): LeagueTier = entries.firstOrNull { it.tier == tier } ?: BRONZE
    }
}

data class LeaderboardEntry(
    val userId: String,
    val username: String,
    val avatarColorHex: String,
    val weeklyXp: Int,
    val rank: Int,
    val isCurrentUser: Boolean,
)

data class LeaderboardSnapshot(
    val league: LeagueTier = LeagueTier.BRONZE,
    val daysLeft: Int = 4,
    val entries: List<LeaderboardEntry> = emptyList(),
    val requiresSignIn: Boolean = false,
)
