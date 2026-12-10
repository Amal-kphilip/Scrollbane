package com.amalkphilip.scrollbane.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.amalkphilip.scrollbane.core.database.ScrollbaneDatabase
import com.amalkphilip.scrollbane.core.database.dao.IntentionDao
import com.amalkphilip.scrollbane.core.database.dao.SessionDao
import com.amalkphilip.scrollbane.core.database.dao.StatsDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    private val MIGRATION_1_2 =
        object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `intentions` (" +
                        "`packageName` TEXT NOT NULL, " +
                        "`appLabel` TEXT NOT NULL, " +
                        "`maxOpens` INTEGER NOT NULL, " +
                        "`minutesPerOpen` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`packageName`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `intention_usage` (" +
                        "`packageName` TEXT NOT NULL, " +
                        "`date` TEXT NOT NULL, " +
                        "`opens` INTEGER NOT NULL, " +
                        "`usedMs` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`packageName`, `date`))",
                )
            }
        }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ScrollbaneDatabase =
        Room.databaseBuilder(
            context,
            ScrollbaneDatabase::class.java,
            "scrollbane.db",
        ).addMigrations(MIGRATION_1_2).build()

    @Provides
    fun provideSessionDao(db: ScrollbaneDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideIntentionDao(db: ScrollbaneDatabase): IntentionDao = db.intentionDao()

    @Provides
    fun provideStatsDao(db: ScrollbaneDatabase): StatsDao = db.statsDao()
}
