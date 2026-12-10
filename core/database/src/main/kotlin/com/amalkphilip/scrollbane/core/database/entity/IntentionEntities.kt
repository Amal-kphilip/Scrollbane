package com.amalkphilip.scrollbane.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "intentions")
data class IntentionEntity(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val maxOpens: Int,
    val minutesPerOpen: Int,
)

@Entity(
    tableName = "intention_usage",
    primaryKeys = ["packageName", "date"],
)
data class IntentionUsageEntity(
    val packageName: String,
    val date: String,
    val opens: Int,
    val usedMs: Long,
)
