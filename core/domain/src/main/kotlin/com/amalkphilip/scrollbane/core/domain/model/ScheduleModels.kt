package com.amalkphilip.scrollbane.core.domain.model

data class BlockSchedule(
    val id: String,
    val name: String,
    val emoji: String,
    val startMin: Int,
    val endMin: Int,
    val daysMask: Int,
    val strict: Boolean,
    val enabled: Boolean,
    val pausedUntilDate: String? = null,
    val xpReward: Int,
    val blockedPackages: Set<String> = emptySet(),
) {
    val durationMinutes: Int
        get() =
            if (endMin > startMin) {
                endMin - startMin
            } else {
                (1440 - startMin) + endMin
            }

    val isOvernight: Boolean
        get() = endMin <= startMin
}

data class ScheduleTemplate(
    val name: String,
    val emoji: String,
    val startMin: Int,
    val endMin: Int,
    val daysMask: Int,
    val xpReward: Int,
)
