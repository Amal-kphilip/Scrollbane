package com.amalkphilip.scrollbane.core.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.UserPreferences
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.userPrefsDataStore: DataStore<Preferences> by preferencesDataStore(name = "scrollbane_prefs")

@Singleton
class DataStoreUserPreferencesRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : UserPreferencesRepository {
        private object Keys {
            val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
            val BLOCK_MODE = stringPreferencesKey("block_mode")
            val BLOCKED_PACKAGES = stringSetPreferencesKey("blocked_packages")
            val ALLOWED_PACKAGES = stringSetPreferencesKey("allowed_packages")
            val DEFAULT_DURATION_MINUTES = intPreferencesKey("default_duration_minutes")
            val BEAST_MODE_ENABLED = booleanPreferencesKey("beast_mode_enabled")
            val DAILY_GOAL_MINUTES = intPreferencesKey("daily_goal_minutes")
        }

        override val preferences: Flow<UserPreferences> =
            context.userPrefsDataStore.data.map { prefs ->
                val modeName = prefs[Keys.BLOCK_MODE] ?: BlockMode.SPECIFIC_APPS.name
                val mode = runCatching { BlockMode.valueOf(modeName) }.getOrDefault(BlockMode.SPECIFIC_APPS)
                UserPreferences(
                    onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                    blockMode = mode,
                    blockedPackages = prefs[Keys.BLOCKED_PACKAGES] ?: emptySet(),
                    allowedPackages = prefs[Keys.ALLOWED_PACKAGES] ?: emptySet(),
                    defaultDurationMinutes = prefs[Keys.DEFAULT_DURATION_MINUTES] ?: 60,
                    beastModeEnabled = prefs[Keys.BEAST_MODE_ENABLED] ?: false,
                    dailyGoalMinutes = prefs[Keys.DAILY_GOAL_MINUTES] ?: 120,
                )
            }

        override suspend fun setOnboardingCompleted(completed: Boolean) {
            context.userPrefsDataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
        }

        override suspend fun setBlockMode(mode: BlockMode) {
            context.userPrefsDataStore.edit { it[Keys.BLOCK_MODE] = mode.name }
        }

        override suspend fun setBlockedPackages(packages: Set<String>) {
            context.userPrefsDataStore.edit { it[Keys.BLOCKED_PACKAGES] = packages }
        }

        override suspend fun setAllowedPackages(packages: Set<String>) {
            context.userPrefsDataStore.edit { it[Keys.ALLOWED_PACKAGES] = packages }
        }

        override suspend fun setDefaultDurationMinutes(minutes: Int) {
            context.userPrefsDataStore.edit { it[Keys.DEFAULT_DURATION_MINUTES] = minutes.coerceIn(15, 720) }
        }

        override suspend fun setBeastModeEnabled(enabled: Boolean) {
            context.userPrefsDataStore.edit { it[Keys.BEAST_MODE_ENABLED] = enabled }
        }
    }
