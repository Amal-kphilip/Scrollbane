package com.amalkphilip.scrollbane.core.domain.model

enum class SessionStatus {
    ACTIVE,
    COMPLETED,
    CANCELLED,
    EMERGENCY_UNLOCKED,
}

data class ActiveSession(
    val id: String,
    val startedAtWallMs: Long,
    val startedAtElapsedMs: Long,
    val accumulatedMs: Long,
    val plannedMs: Long,
    val mode: BlockMode,
    val strict: Boolean,
    val blockedPackages: Set<String>,
    val status: SessionStatus,
    val scheduleId: String? = null,
    val idempotencyKey: String,
) {
    fun elapsedTotalMs(nowElapsedMs: Long): Long {
        val currentRunMs = (nowElapsedMs - startedAtElapsedMs).coerceAtLeast(0L)
        return accumulatedMs + currentRunMs
    }

    fun remainingMs(nowElapsedMs: Long): Long = (plannedMs - elapsedTotalMs(nowElapsedMs)).coerceAtLeast(0L)
}
