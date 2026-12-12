package com.amalkphilip.scrollbane.core.domain.model

enum class BlockMode {
    ALL_APPS,
    SPECIFIC_APPS,
}

data class InstalledApp(
    val packageName: String,
    val label: String,
    val isSystemApp: Boolean,
)

data class UserPreferences(
    val onboardingCompleted: Boolean = false,
    val blockMode: BlockMode = BlockMode.SPECIFIC_APPS,
    val blockedPackages: Set<String> = emptySet(),
    val allowedPackages: Set<String> = emptySet(),
    val defaultDurationMinutes: Int = 60,
    val beastModeEnabled: Boolean = false,
    val dailyGoalMinutes: Int = 120,
)
