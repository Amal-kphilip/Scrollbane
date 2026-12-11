package com.amalkphilip.scrollbane.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.amalkphilip.scrollbane.core.database.entity.OutboxEntity

@Dao
interface OutboxDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun enqueue(entity: OutboxEntity)

    @Query("SELECT * FROM outbox_events WHERE nextRetryAtMs <= :nowMs ORDER BY createdAtMs ASC LIMIT 20")
    suspend fun getReadyEvents(nowMs: Long): List<OutboxEntity>

    @Query("DELETE FROM outbox_events WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE outbox_events SET attempts = :attempts, nextRetryAtMs = :nextRetryAtMs WHERE id = :id")
    suspend fun markRetry(
        id: String,
        attempts: Int,
        nextRetryAtMs: Long,
    )
}
