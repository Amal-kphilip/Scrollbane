package com.amalkphilip.scrollbane.core.data.repository

import android.content.Context
import android.os.SystemClock
import com.amalkphilip.scrollbane.core.data.sync.SyncOutboxWorker
import com.amalkphilip.scrollbane.core.database.dao.OutboxDao
import com.amalkphilip.scrollbane.core.database.dao.SessionDao
import com.amalkphilip.scrollbane.core.database.entity.DailyStatsEntity
import com.amalkphilip.scrollbane.core.database.entity.OutboxEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionEntity
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant
import java.time.LocalDate
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomActiveSessionRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val sessionDao: SessionDao,
        private val outboxDao: OutboxDao,
    ) : ActiveSessionRepository {
        @OptIn(ExperimentalCoroutinesApi::class)
        override val activeSession: Flow<ActiveSession?> =
            sessionDao.observeActiveSession().flatMapLatest { entity ->
                if (entity == null) {
                    flowOf(null)
                } else {
                    sessionDao.observeSessionApps(entity.id).map { apps ->
                        entity.toDomain(apps.toSet())
                    }
                }
            }

        override suspend fun getActiveSessionSnapshot(): ActiveSession? {
            val entity = sessionDao.getActiveSession() ?: return null
            val apps = sessionDao.getSessionApps(entity.id).toSet()
            return entity.toDomain(apps)
        }

        override suspend fun startSession(
            plannedMs: Long,
            mode: BlockMode,
            strict: Boolean,
            blockedPackages: Set<String>,
            scheduleId: String?,
        ): ActiveSession {
            val id = UUID.randomUUID().toString()
            val idempotencyKey = UUID.randomUUID().toString()
            val wallNow = System.currentTimeMillis()
            val elapsedNow = SystemClock.elapsedRealtime()
            val entity =
                SessionEntity(
                    id = id,
                    startedAtWallMs = wallNow,
                    startedAtElapsedMs = elapsedNow,
                    accumulatedMs = 0L,
                    plannedMs = plannedMs,
                    endedAtWallMs = null,
                    mode = mode.name,
                    strict = strict,
                    status = SessionStatus.ACTIVE.name,
                    scheduleId = scheduleId,
                    idempotencyKey = idempotencyKey,
                    emergencyUnlockReason = null,
                    synced = false,
                )
            sessionDao.insertSessionWithApps(entity, blockedPackages)
            return entity.toDomain(blockedPackages)
        }

        override suspend fun checkpointAccumulated(
            sessionId: String,
            nowElapsedMs: Long,
        ) {
            val current = sessionDao.getActiveSession() ?: return
            if (current.id != sessionId) return
            val delta = (nowElapsedMs - current.startedAtElapsedMs).coerceAtLeast(0L)
            val newAccumulated = current.accumulatedMs + delta
            sessionDao.updateCheckpoint(
                sessionId = sessionId,
                accumulatedMs = newAccumulated,
                newStartedAtElapsedMs = nowElapsedMs,
            )
        }

        override suspend fun rehydrateAfterBoot(newStartedAtElapsedMs: Long) {
            val current = sessionDao.getActiveSession() ?: return
            sessionDao.updateCheckpoint(
                sessionId = current.id,
                accumulatedMs = current.accumulatedMs,
                newStartedAtElapsedMs = newStartedAtElapsedMs,
            )
        }

        override suspend fun finishSession(
            sessionId: String,
            status: SessionStatus,
            endedAtWallMs: Long,
            nowElapsedMs: Long,
            emergencyUnlockReason: String?,
        ) {
            val current = sessionDao.getActiveSession()
            val totalAccumulated =
                if (current != null && current.id == sessionId) {
                    val delta = (nowElapsedMs - current.startedAtElapsedMs).coerceAtLeast(0L)
                    (current.accumulatedMs + delta).coerceAtMost(current.plannedMs)
                } else {
                    0L
                }
            sessionDao.finishSession(
                sessionId = sessionId,
                status = status.name,
                endedAtWallMs = endedAtWallMs,
                accumulatedMs = totalAccumulated,
                reason = emergencyUnlockReason,
            )
            if (totalAccumulated > 0L) {
                val today = LocalDate.now().toString()
                val prev = sessionDao.getDailyStats(today)
                val newBlocked = (prev?.blockedMs ?: 0L) + totalAccumulated
                sessionDao.upsertDailyStats(
                    DailyStatsEntity(
                        date = today,
                        blockedMs = newBlocked,
                        goalMet = newBlocked >= 2 * 3600_000L,
                    ),
                )
            }
            if (current != null && current.id == sessionId) {
                val payload =
                    buildJsonObject {
                        put("idempotency_key", current.idempotencyKey)
                        put("started_at", Instant.ofEpochMilli(current.startedAtWallMs).toString())
                        put("ended_at", Instant.ofEpochMilli(endedAtWallMs).toString())
                        put("elapsed_ms", totalAccumulated)
                        put("planned_ms", current.plannedMs)
                        put("mode", current.mode)
                        put("strict", current.strict)
                        put("status", status.name)
                        current.scheduleId?.let { put("schedule_id", it) }
                        emergencyUnlockReason?.let { put("emergency_unlock_reason", it) }
                    }
                outboxDao.enqueue(
                    OutboxEntity(
                        id = UUID.randomUUID().toString(),
                        eventType = "SESSION_EVENT",
                        payloadJson = payload.toString(),
                        idempotencyKey = current.idempotencyKey,
                        attempts = 0,
                        nextRetryAtMs = 0L,
                        createdAtMs = endedAtWallMs,
                    ),
                )
                SyncOutboxWorker.enqueue(context)
            }
        }

        override suspend fun getTodayBlockedMs(dateKey: String): Long =
            sessionDao
                .getDailyStats(dateKey)
                ?.blockedMs ?: 0L

        private fun SessionEntity.toDomain(apps: Set<String>): ActiveSession =
            ActiveSession(
                id = id,
                startedAtWallMs = startedAtWallMs,
                startedAtElapsedMs = startedAtElapsedMs,
                accumulatedMs = accumulatedMs,
                plannedMs = plannedMs,
                mode = runCatching { BlockMode.valueOf(mode) }.getOrDefault(BlockMode.SPECIFIC_APPS),
                strict = strict,
                blockedPackages = apps,
                status =
                    runCatching {
                        SessionStatus.valueOf(status)
                    }.getOrDefault(SessionStatus.ACTIVE),
                scheduleId = scheduleId,
                idempotencyKey = idempotencyKey,
            )
    }
