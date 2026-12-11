package com.amalkphilip.scrollbane.blocker.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.SystemClock
import androidx.core.content.ContextCompat
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.model.SessionStatus
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionController
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val activeSessionRepository: ActiveSessionRepository,
    ) {
        suspend fun startSession(
            durationMinutes: Int,
            mode: BlockMode,
            blockedPackages: Set<String>,
            strict: Boolean,
            scheduleId: String? = null,
        ): ActiveSession {
            val existing = activeSessionRepository.getActiveSessionSnapshot()
            if (existing != null) {
                return existing
            }
            val plannedMs = durationMinutes.coerceIn(1, 720) * 60_000L
            val session =
                activeSessionRepository.startSession(
                    plannedMs = plannedMs,
                    mode = mode,
                    strict = strict,
                    blockedPackages = blockedPackages,
                    scheduleId = scheduleId,
                )
            startMonitorAndAlarm(session)
            return session
        }

        fun startMonitorAndAlarm(session: ActiveSession) {
            val serviceIntent = Intent(context, BlockerMonitorService::class.java)
            ContextCompat.startForegroundService(context, serviceIntent)
            val remainingMs = session.remainingMs(SystemClock.elapsedRealtime())
            scheduleSessionEnd(session.id, remainingMs)
        }

        suspend fun endSessionEarly(sessionId: String) {
            activeSessionRepository.finishSession(
                sessionId = sessionId,
                status = SessionStatus.CANCELLED,
                endedAtWallMs = System.currentTimeMillis(),
                nowElapsedMs = SystemClock.elapsedRealtime(),
            )
            stopMonitorAndCancelAlarm(sessionId)
        }

        suspend fun emergencyUnlock(
            sessionId: String,
            reasonPhrase: String,
        ) {
            activeSessionRepository.finishSession(
                sessionId = sessionId,
                status = SessionStatus.EMERGENCY_UNLOCKED,
                endedAtWallMs = System.currentTimeMillis(),
                nowElapsedMs = SystemClock.elapsedRealtime(),
                emergencyUnlockReason = reasonPhrase,
            )
            stopMonitorAndCancelAlarm(sessionId)
        }

        suspend fun completeSession(sessionId: String) {
            activeSessionRepository.finishSession(
                sessionId = sessionId,
                status = SessionStatus.COMPLETED,
                endedAtWallMs = System.currentTimeMillis(),
                nowElapsedMs = SystemClock.elapsedRealtime(),
            )
            stopMonitorAndCancelAlarm(sessionId)
        }

        private fun scheduleSessionEnd(
            sessionId: String,
            remainingMs: Long,
        ) {
            val delayMs = remainingMs.coerceAtLeast(1_000L)
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = buildEndPendingIntent(sessionId)

            val canExact =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    alarmManager.canScheduleExactAlarms()
                } else {
                    true
                }

            if (canExact && pendingIntent != null) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + delayMs,
                    pendingIntent,
                )
            } else {
                val workRequest =
                    OneTimeWorkRequestBuilder<SessionEndWorker>()
                        .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                        .setInputData(workDataOf(KEY_SESSION_ID to sessionId))
                        .build()
                runCatching { WorkManager.getInstance(context) }.getOrNull()?.enqueueUniqueWork(
                    "session_end_$sessionId",
                    ExistingWorkPolicy.REPLACE,
                    workRequest,
                )
            }
        }

        private fun stopMonitorAndCancelAlarm(sessionId: String) {
            context.stopService(Intent(context, BlockerMonitorService::class.java))
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            buildEndPendingIntent(sessionId)?.let { alarmManager.cancel(it) }
            runCatching { WorkManager.getInstance(context) }.getOrNull()?.cancelUniqueWork("session_end_$sessionId")
        }

        private fun buildEndPendingIntent(sessionId: String): PendingIntent? {
            val intent =
                Intent(context, SessionEndReceiver::class.java).apply {
                    putExtra(KEY_SESSION_ID, sessionId)
                }
            return PendingIntent.getBroadcast(
                context,
                sessionId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        companion object {
            const val KEY_SESSION_ID = "session_id"
        }
    }
