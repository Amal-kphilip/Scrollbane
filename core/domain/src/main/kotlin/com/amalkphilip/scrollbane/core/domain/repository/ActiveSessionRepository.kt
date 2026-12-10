package com.amalkphilip.scrollbane.core.domain.repository

import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import kotlinx.coroutines.flow.Flow

interface ActiveSessionRepository {
    val activeSession: Flow<ActiveSession?>

    suspend fun getActiveSessionSnapshot(): ActiveSession?

    suspend fun startSession(
        plannedMs: Long,
        mode: BlockMode,
        strict: Boolean,
        blockedPackages: Set<String>,
        scheduleId: String? = null,
    ): ActiveSession

    suspend fun checkpointAccumulated(
        sessionId: String,
        nowElapsedMs: Long,
    )

    suspend fun rehydrateAfterBoot(newStartedAtElapsedMs: Long)

    suspend fun finishSession(
        sessionId: String,
        status: SessionStatus,
        endedAtWallMs: Long,
        nowElapsedMs: Long,
        emergencyUnlockReason: String? = null,
    )

    suspend fun getTodayBlockedMs(dateKey: String): Long
}
