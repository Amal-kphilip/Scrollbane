package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.InstalledApp
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface InstalledAppRepository {
    suspend fun getLaunchableApps(includeSystemApps: Boolean = false): List<InstalledApp>
}

interface UserPreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setOnboardingCompleted(completed: Boolean)

    suspend fun setBlockMode(mode: BlockMode)

    suspend fun setBlockedPackages(packages: Set<String>)

    suspend fun setAllowedPackages(packages: Set<String>) {}

    suspend fun setDefaultDurationMinutes(minutes: Int)

    suspend fun setBeastModeEnabled(enabled: Boolean)
}
