package com.amalkphilip.scrollbane.blocker.engine

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BootReceiver : BroadcastReceiver() {
    @Inject
    lateinit var activeSessionRepository: ActiveSessionRepository

    @Inject
    lateinit var sessionController: SessionController

    @Inject
    lateinit var scheduleAlarmManager: ScheduleAlarmManager

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val action = intent.action ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                if (action == Intent.ACTION_BOOT_COMPLETED) {
                    activeSessionRepository.rehydrateAfterBoot(SystemClock.elapsedRealtime())
                }
                val active = activeSessionRepository.getActiveSessionSnapshot()
                if (active != null) {
                    val remaining = active.remainingMs(SystemClock.elapsedRealtime())
                    if (remaining > 0L) {
                        sessionController.startMonitorAndAlarm(active)
                    } else {
                        sessionController.completeSession(active.id)
                    }
                }
                scheduleAlarmManager.evaluateAndReschedule()
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@AndroidEntryPoint
class SessionEndReceiver : BroadcastReceiver() {
    @Inject
    lateinit var sessionController: SessionController

    @Inject
    lateinit var scheduleAlarmManager: ScheduleAlarmManager

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        val sessionId = intent.getStringExtra(SessionController.KEY_SESSION_ID) ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                sessionController.completeSession(sessionId)
            } finally {
                pendingResult.finish()
            }
        }
    }
}

@HiltWorker
class SessionEndWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        private val sessionController: SessionController,
    ) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result {
            val sessionId = inputData.getString(SessionController.KEY_SESSION_ID) ?: return Result.failure()
            sessionController.completeSession(sessionId)
            return Result.success()
        }
    }

@AndroidEntryPoint
class ExactAlarmPermissionReceiver : BroadcastReceiver() {
    @Inject
    lateinit var scheduleAlarmManager: ScheduleAlarmManager

    override fun onReceive(
        context: Context,
        intent: Intent,
    ) {
        if (intent.action != android.app.AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                scheduleAlarmManager.evaluateAndReschedule()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
