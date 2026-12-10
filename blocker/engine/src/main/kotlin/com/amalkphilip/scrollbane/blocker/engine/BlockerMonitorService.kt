package com.amalkphilip.scrollbane.blocker.engine

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.IBinder
import android.os.SystemClock
import android.provider.Settings
import androidx.core.app.NotificationCompat
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class BlockerMonitorService : Service() {
    @Inject
    lateinit var activeSessionRepository: ActiveSessionRepository

    @Inject
    lateinit var sessionController: SessionController

    @Inject
    lateinit var essentialPackagesResolver: EssentialPackagesResolver

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null
    private var lastCheckpointElapsedMs: Long = 0L
    private var lastForegroundPackage: String? = null
    private var accessibilityWarned = false

    private val screenOffReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?,
            ) {
                if (intent?.action == Intent.ACTION_SCREEN_OFF) {
                    scope.launch {
                        val session = activeSessionRepository.getActiveSessionSnapshot() ?: return@launch
                        activeSessionRepository.checkpointAccumulated(session.id, SystemClock.elapsedRealtime())
                    }
                }
            }
        }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        registerReceiver(screenOffReceiver, IntentFilter(Intent.ACTION_SCREEN_OFF))
    }

    override fun onStartCommand(
        intent: Intent?,
        flags: Int,
        startId: Int,
    ): Int {
        startForeground(NOTIFICATION_ID, buildOngoingNotification("Focus session active"))
        lastCheckpointElapsedMs = SystemClock.elapsedRealtime()
        startMonitoringLoop()
        return START_STICKY
    }

    private fun startMonitoringLoop() {
        if (monitorJob?.isActive == true) return
        val essentials = essentialPackagesResolver.resolveEssentials()

        monitorJob =
            scope.launch {
                while (isActive) {
                    val session = activeSessionRepository.getActiveSessionSnapshot()
                    if (session == null) {
                        stopSelf()
                        return@launch
                    }

                    val nowElapsed = SystemClock.elapsedRealtime()
                    val remaining = session.remainingMs(nowElapsed)
                    if (remaining <= 0L) {
                        sessionController.completeSession(session.id)
                        stopSelf()
                        return@launch
                    }

                    // Persist accumulatedMs every 60 seconds
                    if (nowElapsed - lastCheckpointElapsedMs >= CHECKPOINT_INTERVAL_MS) {
                        activeSessionRepository.checkpointAccumulated(session.id, nowElapsed)
                        lastCheckpointElapsedMs = nowElapsed
                    }

                    updateNotification(formatRemaining(remaining))

                    // Fallback UsageStatsManager polling when Accessibility is off
                    if (!isAccessibilityEnabled()) {
                        if (!accessibilityWarned) {
                            accessibilityWarned = true
                            postAccessibilityFallbackAlert()
                        }
                        pollUsageStatsFallback(session, essentials)
                    } else {
                        accessibilityWarned = false
                    }

                    delay(POLL_INTERVAL_MS)
                }
            }
    }

    private fun pollUsageStatsFallback(
        session: ActiveSession,
        essentials: Set<String>,
    ) {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - 2500L, now)
        val event = UsageEvents.Event()
        var latestPkg = lastForegroundPackage

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                latestPkg = event.packageName
            }
        }
        lastForegroundPackage = latestPkg

        val pkg = latestPkg ?: return
        if (BlockPolicyEvaluator.shouldBlockPackage(pkg, session, packageName, essentials)) {
            BlockerLauncher.launchBlockScreen(
                context = applicationContext,
                blockedPackage = pkg,
                beastMode = session.strict,
            )
        }
    }

    private fun isAccessibilityEnabled(): Boolean {
        val enabled =
            Settings.Secure.getString(
                contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
            ) ?: return false
        return enabled.split(':').any { it.startsWith("$packageName/") }
    }

    private fun createNotificationChannels() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ONGOING, "Focus Session", NotificationManager.IMPORTANCE_LOW),
        )
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_ALERTS, "Blocker Alerts", NotificationManager.IMPORTANCE_HIGH),
        )
    }

    private fun buildOngoingNotification(text: String): Notification =
        NotificationCompat.Builder(this, CHANNEL_ONGOING)
            .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
            .setContentTitle("Scrollbane Focus Active")
            .setContentText(text)
            .setOngoing(true)
            .setOnlyAlertOnce(true)
            .build()

    private fun updateNotification(remainingText: String) {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildOngoingNotification("$remainingText remaining"))
    }

    private fun postAccessibilityFallbackAlert() {
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val alert =
            NotificationCompat.Builder(this, CHANNEL_ALERTS)
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Accessibility Service Off")
                .setContentText("Using fallback protection. Re-enable Accessibility for instant blocking.")
                .setAutoCancel(true)
                .build()
        nm.notify(ALERT_NOTIFICATION_ID, alert)
    }

    private fun formatRemaining(ms: Long): String {
        val totalSec = (ms / 1000L).coerceAtLeast(0L)
        val h = totalSec / 3600
        val m = (totalSec % 3600) / 60
        val s = totalSec % 60
        return String.format(java.util.Locale.US, "%02d:%02d:%02d", h, m, s)
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        unregisterReceiver(screenOffReceiver)
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val CHANNEL_ONGOING = "scrollbane_focus"
        private const val CHANNEL_ALERTS = "scrollbane_alerts"
        private const val NOTIFICATION_ID = 1001
        private const val ALERT_NOTIFICATION_ID = 1002
        private const val POLL_INTERVAL_MS = 1_000L
        private const val CHECKPOINT_INTERVAL_MS = 60_000L
    }
}
