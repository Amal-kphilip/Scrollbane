package com.amalkphilip.scrollbane.core.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.amalkphilip.scrollbane.core.database.dao.SessionDao
import com.amalkphilip.scrollbane.core.database.entity.DailyStatsEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionAppEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionEntity

@Database(
    entities = [
        SessionEntity::class,
        SessionAppEntity::class,
        DailyStatsEntity::class,
    ],
    version = 1,
    exportSchema = true,
)
abstract class ScrollbaneDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
}
