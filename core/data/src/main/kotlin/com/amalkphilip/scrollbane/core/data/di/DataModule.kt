package com.amalkphilip.scrollbane.core.data.di

import com.amalkphilip.scrollbane.core.data.auth.SupabaseAuthRepository
import com.amalkphilip.scrollbane.core.data.permissions.AndroidPermissionRepository
import com.amalkphilip.scrollbane.core.data.repository.AndroidInstalledAppRepository
import com.amalkphilip.scrollbane.core.data.repository.AndroidScreenTimeRepository
import com.amalkphilip.scrollbane.core.data.repository.DataStoreUserPreferencesRepository
import com.amalkphilip.scrollbane.core.data.repository.RoomActiveSessionRepository
import com.amalkphilip.scrollbane.core.data.repository.RoomIntentionRepository
import com.amalkphilip.scrollbane.core.data.repository.RoomScheduleRepository
import com.amalkphilip.scrollbane.core.data.repository.RoomStatsRepository
import com.amalkphilip.scrollbane.core.data.repository.SupabaseLeaderboardRepository
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.AuthRepository
import com.amalkphilip.scrollbane.core.domain.repository.InstalledAppRepository
import com.amalkphilip.scrollbane.core.domain.repository.IntentionRepository
import com.amalkphilip.scrollbane.core.domain.repository.LeaderboardRepository
import com.amalkphilip.scrollbane.core.domain.repository.PermissionRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScreenTimeRepository
import com.amalkphilip.scrollbane.core.domain.repository.StatsRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    @Singleton
    abstract fun bindInstalledAppRepository(impl: AndroidInstalledAppRepository): InstalledAppRepository

    @Binds
    @Singleton
    abstract fun bindUserPreferencesRepository(impl: DataStoreUserPreferencesRepository): UserPreferencesRepository

    @Binds
    @Singleton
    abstract fun bindPermissionRepository(impl: AndroidPermissionRepository): PermissionRepository

    @Binds
    @Singleton
    abstract fun bindActiveSessionRepository(impl: RoomActiveSessionRepository): ActiveSessionRepository

    @Binds
    @Singleton
    abstract fun bindIntentionRepository(impl: RoomIntentionRepository): IntentionRepository

    @Binds
    @Singleton
    abstract fun bindStatsRepository(impl: RoomStatsRepository): StatsRepository

    @Binds
    @Singleton
    abstract fun bindScheduleRepository(impl: RoomScheduleRepository): ScheduleRepository

    @Binds
    @Singleton
    abstract fun bindScreenTimeRepository(impl: AndroidScreenTimeRepository): ScreenTimeRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(impl: SupabaseAuthRepository): AuthRepository

    @Binds
    @Singleton
    abstract fun bindLeaderboardRepository(impl: SupabaseLeaderboardRepository): LeaderboardRepository
}
