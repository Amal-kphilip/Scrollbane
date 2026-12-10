package com.amalkphilip.scrollbane.core.database.di

import android.content.Context
import androidx.room.Room
import com.amalkphilip.scrollbane.core.database.ScrollbaneDatabase
import com.amalkphilip.scrollbane.core.database.dao.SessionDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ScrollbaneDatabase =
        Room.databaseBuilder(
            context,
            ScrollbaneDatabase::class.java,
            "scrollbane.db",
        ).build()

    @Provides
    fun provideSessionDao(db: ScrollbaneDatabase): SessionDao = db.sessionDao()
}
