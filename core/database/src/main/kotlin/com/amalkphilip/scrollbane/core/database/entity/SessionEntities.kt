package com.amalkphilip.scrollbane.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val startedAtWallMs: Long,
    val startedAtElapsedMs: Long,
    val accumulatedMs: Long,
    val plannedMs: Long,
    val endedAtWallMs: Long?,
    val mode: String,
    val strict: Boolean,
    val status: String,
    val scheduleId: String?,
    val idempotencyKey: String,
    val emergencyUnlockReason: String?,
    val synced: Boolean,
)

@Entity(
    tableName = "session_apps",
    primaryKeys = ["sessionId", "packageName"],
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId")],
)
data class SessionAppEntity(
    val sessionId: String,
    val packageName: String,
)

@Entity(tableName = "daily_stats")
data class DailyStatsEntity(
    @PrimaryKey val date: String,
    val blockedMs: Long,
    val goalMet: Boolean,
)
