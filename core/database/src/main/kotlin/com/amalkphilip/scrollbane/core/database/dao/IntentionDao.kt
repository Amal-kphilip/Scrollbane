package com.amalkphilip.scrollbane.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.amalkphilip.scrollbane.core.database.entity.DailyStatsEntity
import com.amalkphilip.scrollbane.core.database.entity.IntentionEntity
import com.amalkphilip.scrollbane.core.database.entity.IntentionUsageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface IntentionDao {
    @Query("SELECT * FROM intentions ORDER BY appLabel ASC")
    fun observeAllIntentions(): Flow<List<IntentionEntity>>

    @Query("SELECT * FROM intention_usage WHERE date = :date")
    fun observeUsageForDate(date: String): Flow<List<IntentionUsageEntity>>

    @Query("SELECT * FROM intentions WHERE packageName = :packageName LIMIT 1")
    suspend fun getIntention(packageName: String): IntentionEntity?

    @Query("SELECT * FROM intention_usage WHERE packageName = :packageName AND date = :date LIMIT 1")
    suspend fun getUsage(
        packageName: String,
        date: String,
    ): IntentionUsageEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIntention(entity: IntentionEntity)

    @Query("DELETE FROM intentions WHERE packageName = :packageName")
    suspend fun deleteIntention(packageName: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUsage(entity: IntentionUsageEntity)
}

@Dao
interface StatsDao {
    @Query("SELECT * FROM daily_stats ORDER BY date DESC LIMIT 14")
    fun observeRecentStats(): Flow<List<DailyStatsEntity>>

    @Query("SELECT MAX(blockedMs) FROM daily_stats")
    fun observeBestDayMs(): Flow<Long?>

    @Query("SELECT COUNT(*) FROM daily_stats WHERE goalMet = 1")
    fun observeGoalMetCount(): Flow<Int>
}
