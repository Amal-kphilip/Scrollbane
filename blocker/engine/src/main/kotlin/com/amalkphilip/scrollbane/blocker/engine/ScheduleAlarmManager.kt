package com.amalkphilip.scrollbane.blocker.engine

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.amalkphilip.scrollbane.core.domain.model.BlockMode
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import com.amalkphilip.scrollbane.core.domain.schedule.ScheduleCalculator
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScheduleAlarmManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
        private val scheduleRepository: ScheduleRepository,
        private val activeSessionRepository: ActiveSessionRepository,
        private val userPreferencesRepository: UserPreferencesRepository,
        private val sessionController: SessionController,
    ) {
        suspend fun evaluateAndReschedule() {
            val schedules = scheduleRepository.getAllSnapshot()
            val now = ZonedDateTime.now()
            val prefs = userPreferencesRepository.preferences.first()
            val activeSchedules = schedules.filter { ScheduleCalculator.isScheduleActiveAt(it, now) }

            val currentSession = activeSessionRepository.getActiveSessionSnapshot()
            if (activeSchedules.isNotEmpty() && currentSession == null) {
                val mergedApps =
                    ScheduleCalculator.mergeActiveBlockedPackages(
                        schedules = schedules,
                        now = now,
                        defaultBlockedPackages = prefs.blockedPackages,
                    )
                val maxRemainingMinutes = activeSchedules.maxOf { remainingMinutesFor(it, now) }
                val strict = activeSchedules.any { it.strict }
                sessionController.startSession(
                    durationMinutes = maxRemainingMinutes.coerceAtLeast(1),
                    mode = BlockMode.SPECIFIC_APPS,
                    blockedPackages = mergedApps,
                    strict = strict,
                    scheduleId = activeSchedules.first().id,
                )
            } else if (activeSchedules.isEmpty() && currentSession?.scheduleId != null) {
                sessionController.completeSession(currentSession.id)
            }

            scheduleNextBoundary(schedules, now)
        }

        private fun remainingMinutesFor(
            schedule: com.amalkphilip.scrollbane.core.domain.model.BlockSchedule,
            now: ZonedDateTime,
        ): Int {
            val nowMin = now.hour * 60 + now.minute
            return if (!schedule.isOvernight) {
                (schedule.endMin - nowMin).coerceAtLeast(1)
            } else if (nowMin >= schedule.startMin) {
                (1440 - nowMin + schedule.endMin).coerceAtLeast(1)
            } else {
                (schedule.endMin - nowMin).coerceAtLeast(1)
            }
        }

        private fun scheduleNextBoundary(
            schedules: List<com.amalkphilip.scrollbane.core.domain.model.BlockSchedule>,
            now: ZonedDateTime,
        ) {
            val enabled = schedules.filter { it.enabled }
            val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
            val pendingIntent = buildPendingIntent()
            if (enabled.isEmpty()) {
                pendingIntent?.let { alarmManager.cancel(it) }
                runCatching { WorkManager.getInstance(context) }.getOrNull()?.cancelUniqueWork(WORK_NAME)
                return
            }

            // Check again at next minute boundary or nearest start/end within 24h
            val nextTrigger = findNextTriggerEpochMs(enabled, now) ?: return
            val delayMs = (nextTrigger - System.currentTimeMillis()).coerceAtLeast(1_000L)

            val canExact =
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    alarmManager.canScheduleExactAlarms()
                } else {
                    true
                }

            if (canExact && pendingIntent != null) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    nextTrigger,
                    pendingIntent,
                )
            } else {
                val req =
                    OneTimeWorkRequestBuilder<ScheduleTriggerWorker>()
                        .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                        .build()
                runCatching { WorkManager.getInstance(context) }.getOrNull()?.enqueueUniqueWork(
                    WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    req,
                )
            }
        }

        private fun findNextTriggerEpochMs(
            schedules: List<com.amalkphilip.scrollbane.core.domain.model.BlockSchedule>,
            now: ZonedDateTime,
        ): Long? {
            val candidates = mutableListOf<ZonedDateTime>()
            for (dayOffset in 0L..2L) {
                val day = now.toLocalDate().plusDays(dayOffset)
                for (s in schedules) {
                    val startTime = day.atTime(s.startMin / 60, s.startMin % 60).atZone(now.zone)
                    val endTime = day.atTime(s.endMin / 60, s.endMin % 60).atZone(now.zone)
                    if (startTime.isAfter(now)) candidates.add(startTime)
                    if (endTime.isAfter(now)) candidates.add(endTime)
                }
            }
            return candidates.minOrNull()?.toInstant()?.toEpochMilli()
        }

        private fun buildPendingIntent(): PendingIntent? {
            val intent = Intent(context, ScheduleTriggerReceiver::class.java)
            return PendingIntent.getBroadcast(
                context,
                REQUEST_CODE,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        }

        companion object {
            private const val REQUEST_CODE = 5050
            private const val WORK_NAME = "scrollbane_schedule_trigger"
        }
    }

@AndroidEntryPoint
class ScheduleTriggerReceiver : BroadcastReceiver() {
    @Inject
    lateinit var scheduleAlarmManager: ScheduleAlarmManager

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val pending = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                scheduleAlarmManager.evaluateAndReschedule()
            } finally {
                pending.finish()
            }
        }
    }
}

@HiltWorker
class ScheduleTriggerWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        private val scheduleAlarmManager: ScheduleAlarmManager,
    ) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result {
            scheduleAlarmManager.evaluateAndReschedule()
            return Result.success()
        }
    }
