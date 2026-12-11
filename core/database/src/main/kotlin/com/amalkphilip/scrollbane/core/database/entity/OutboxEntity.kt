package com.amalkphilip.scrollbane.core.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "outbox_events")
data class OutboxEntity(
    @PrimaryKey val id: String,
    val eventType: String,
    val payloadJson: String,
    val idempotencyKey: String,
    val attempts: Int,
    val nextRetryAtMs: Long,
    val createdAtMs: Long,
)
