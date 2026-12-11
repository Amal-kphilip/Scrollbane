package com.amalkphilip.scrollbane.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.amalkphilip.scrollbane.core.database.entity.ScheduleAppEntity
import com.amalkphilip.scrollbane.core.database.entity.ScheduleEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ScheduleDao {
    @Query("SELECT * FROM schedules ORDER BY startMin ASC")
    fun observeSchedules(): Flow<List<ScheduleEntity>>

    @Query("SELECT * FROM schedule_apps")
    fun observeAllScheduleApps(): Flow<List<ScheduleAppEntity>>

    @Query("SELECT * FROM schedules ORDER BY startMin ASC")
    suspend fun getAllSchedules(): List<ScheduleEntity>

    @Query("SELECT * FROM schedule_apps WHERE scheduleId = :scheduleId")
    suspend fun getAppsForSchedule(scheduleId: String): List<ScheduleAppEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSchedule(entity: ScheduleEntity)

    @Query("DELETE FROM schedule_apps WHERE scheduleId = :scheduleId")
    suspend fun deleteAppsForSchedule(scheduleId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertScheduleApps(apps: List<ScheduleAppEntity>)

    @Transaction
    suspend fun upsertScheduleWithApps(
        entity: ScheduleEntity,
        packages: Set<String>,
    ) {
        upsertSchedule(entity)
        deleteAppsForSchedule(entity.id)
        if (packages.isNotEmpty()) {
            insertScheduleApps(packages.map { ScheduleAppEntity(entity.id, it) })
        }
    }

    @Query("UPDATE schedules SET enabled = :enabled WHERE id = :id")
    suspend fun setEnabled(
        id: String,
        enabled: Boolean,
    )

    @Query("UPDATE schedules SET pausedUntilDate = :dateKey WHERE id = :id")
    suspend fun setPausedDate(
        id: String,
        dateKey: String?,
    )

    @Query("DELETE FROM schedules WHERE id = :id")
    suspend fun deleteSchedule(id: String)
}
