package com.amalkphilip.scrollbane.core.database.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "schedules")
data class ScheduleEntity(
    @PrimaryKey val id: String,
    val name: String,
    val emoji: String,
    val startMin: Int,
    val endMin: Int,
    val daysMask: Int,
    val strict: Boolean,
    val enabled: Boolean,
    val pausedUntilDate: String?,
    val xpReward: Int,
)

@Entity(
    tableName = "schedule_apps",
    primaryKeys = ["scheduleId", "packageName"],
    foreignKeys = [
        ForeignKey(
            entity = ScheduleEntity::class,
            parentColumns = ["id"],
            childColumns = ["scheduleId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("scheduleId")],
)
data class ScheduleAppEntity(
    val scheduleId: String,
    val packageName: String,
)
