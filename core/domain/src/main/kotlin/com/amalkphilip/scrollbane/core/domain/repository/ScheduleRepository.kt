package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import kotlinx.coroutines.flow.Flow

interface ScheduleRepository {
    val schedules: Flow<List<BlockSchedule>>

    suspend fun getAllSnapshot(): List<BlockSchedule>

    suspend fun upsertSchedule(schedule: BlockSchedule)

    suspend fun setEnabled(
        id: String,
        enabled: Boolean,
    )

    suspend fun pauseForDate(
        id: String,
        dateKey: String?,
    )

    suspend fun deleteSchedule(id: String)
}
