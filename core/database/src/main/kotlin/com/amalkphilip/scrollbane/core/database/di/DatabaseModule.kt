package com.amalkphilip.scrollbane.core.database.di

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.amalkphilip.scrollbane.core.database.ScrollbaneDatabase
import com.amalkphilip.scrollbane.core.database.dao.IntentionDao
import com.amalkphilip.scrollbane.core.database.dao.OutboxDao
import com.amalkphilip.scrollbane.core.database.dao.ScheduleDao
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

    private val MIGRATION_2_3 =
        object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `schedules` (" +
                        "`id` TEXT NOT NULL, " +
                        "`name` TEXT NOT NULL, " +
                        "`emoji` TEXT NOT NULL, " +
                        "`startMin` INTEGER NOT NULL, " +
                        "`endMin` INTEGER NOT NULL, " +
                        "`daysMask` INTEGER NOT NULL, " +
                        "`strict` INTEGER NOT NULL, " +
                        "`enabled` INTEGER NOT NULL, " +
                        "`pausedUntilDate` TEXT, " +
                        "`xpReward` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `schedule_apps` (" +
                        "`scheduleId` TEXT NOT NULL, " +
                        "`packageName` TEXT NOT NULL, " +
                        "PRIMARY KEY(`scheduleId`, `packageName`), " +
                        "FOREIGN KEY(`scheduleId`) REFERENCES `schedules`(`id`) ON DELETE CASCADE)",
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_schedule_apps_scheduleId` ON `schedule_apps` (`scheduleId`)",
                )
            }
        }

    private val MIGRATION_3_4 =
        object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `outbox_events` (" +
                        "`id` TEXT NOT NULL, " +
                        "`eventType` TEXT NOT NULL, " +
                        "`payloadJson` TEXT NOT NULL, " +
                        "`idempotencyKey` TEXT NOT NULL, " +
                        "`attempts` INTEGER NOT NULL, " +
                        "`nextRetryAtMs` INTEGER NOT NULL, " +
                        "`createdAtMs` INTEGER NOT NULL, " +
                        "PRIMARY KEY(`id`))",
                )
            }
        }

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): ScrollbaneDatabase =
        Room
            .databaseBuilder(
                context,
                ScrollbaneDatabase::class.java,
                "scrollbane.db",
            ).addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
            .build()

    @Provides
    fun provideSessionDao(db: ScrollbaneDatabase): SessionDao = db.sessionDao()

    @Provides
    fun provideIntentionDao(db: ScrollbaneDatabase): IntentionDao = db.intentionDao()

    @Provides
    fun provideStatsDao(db: ScrollbaneDatabase): StatsDao = db.statsDao()

    @Provides
    fun provideScheduleDao(db: ScrollbaneDatabase): ScheduleDao = db.scheduleDao()

    @Provides
    fun provideOutboxDao(db: ScrollbaneDatabase): OutboxDao = db.outboxDao()
}
