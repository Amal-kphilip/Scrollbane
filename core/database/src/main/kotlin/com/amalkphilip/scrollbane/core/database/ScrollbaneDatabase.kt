package com.amalkphilip.scrollbane.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.amalkphilip.scrollbane.core.database.dao.IntentionDao
import com.amalkphilip.scrollbane.core.database.dao.OutboxDao
import com.amalkphilip.scrollbane.core.database.dao.ScheduleDao
import com.amalkphilip.scrollbane.core.database.dao.SessionDao
import com.amalkphilip.scrollbane.core.database.dao.StatsDao
import com.amalkphilip.scrollbane.core.database.entity.DailyStatsEntity
import com.amalkphilip.scrollbane.core.database.entity.IntentionEntity
import com.amalkphilip.scrollbane.core.database.entity.IntentionUsageEntity
import com.amalkphilip.scrollbane.core.database.entity.OutboxEntity
import com.amalkphilip.scrollbane.core.database.entity.ScheduleAppEntity
import com.amalkphilip.scrollbane.core.database.entity.ScheduleEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionAppEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionEntity

@Database(
    entities = [
        SessionEntity::class,
        SessionAppEntity::class,
        DailyStatsEntity::class,
        IntentionEntity::class,
        IntentionUsageEntity::class,
        ScheduleEntity::class,
        ScheduleAppEntity::class,
        OutboxEntity::class,
    ],
    version = 4,
    exportSchema = true,
)
abstract class ScrollbaneDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao

    abstract fun intentionDao(): IntentionDao

    abstract fun statsDao(): StatsDao

    abstract fun scheduleDao(): ScheduleDao

    abstract fun outboxDao(): OutboxDao
}
