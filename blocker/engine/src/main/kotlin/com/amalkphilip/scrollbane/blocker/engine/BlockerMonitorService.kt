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
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import androidx.core.app.NotificationCompat
import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.repository.ActiveSessionRepository
import com.amalkphilip.scrollbane.core.domain.repository.UserPreferencesRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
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

    @Inject
    lateinit var userPreferencesRepository: UserPreferencesRepository

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var monitorJob: Job? = null
    private var lastCheckpointElapsedMs: Long = 0L
    private var lastPolledWallMs: Long = 0L
    private var lastForegroundPackage: String? = null
    private var consecutiveEmptyPolls: Int = 0
    private var lastStallCheckWallMs: Long = 0L
    private var isScreenInteractive: Boolean = true
    private var accessibilityWarned = false

    private val screenStateReceiver =
        object : BroadcastReceiver() {
            override fun onReceive(
                context: Context?,
                intent: Intent?,
            ) {
                when (intent?.action) {
                    Intent.ACTION_SCREEN_OFF -> {
                        isScreenInteractive = false
                        scope.launch {
                            val session = activeSessionRepository.getActiveSessionSnapshot() ?: return@launch
                            activeSessionRepository.checkpointAccumulated(session.id, SystemClock.elapsedRealtime())
                        }
                    }
                    Intent.ACTION_SCREEN_ON, Intent.ACTION_USER_PRESENT -> {
                        isScreenInteractive = true
                    }
                }
            }
        }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        isScreenInteractive = pm.isInteractive
        val filter =
            IntentFilter().apply {
                addAction(Intent.ACTION_SCREEN_OFF)
                addAction(Intent.ACTION_SCREEN_ON)
                addAction(Intent.ACTION_USER_PRESENT)
            }
        registerReceiver(screenStateReceiver, filter)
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

                    // Fallback UsageStatsManager polling when Accessibility is off & screen is interactive
                    if (!isAccessibilityEnabled()) {
                        if (!accessibilityWarned) {
                            accessibilityWarned = true
                            postAccessibilityFallbackAlert()
                        }
                        if (isScreenInteractive) {
                            pollUsageStatsFallback(session, essentials)
                        }
                    } else {
                        accessibilityWarned = false
                    }

                    delay(if (isScreenInteractive) POLL_INTERVAL_MS else SCREEN_OFF_IDLE_INTERVAL_MS)
                }
            }
    }

    private suspend fun pollUsageStatsFallback(
        session: ActiveSession,
        essentials: Set<String>,
    ) {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val now = System.currentTimeMillis()
        // 10s overlap lookback window prevents missing boundary ACTIVITY_RESUMED events
        val beginMs =
            if (lastPolledWallMs == 0L) {
                (now - INITIAL_LOOKBACK_MS).coerceAtLeast(0L)
            } else {
                (lastPolledWallMs - OVERLAP_LOOKBACK_MS).coerceAtLeast(0L)
            }
        val events = usm.queryEvents(beginMs, now)
        lastPolledWallMs = now

        val event = UsageEvents.Event()
        var eventCount = 0
        var latestPkg = lastForegroundPackage

        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            eventCount++
            if (event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                latestPkg = event.packageName
            }
        }
        lastForegroundPackage = latestPkg

        if (eventCount == 0) {
            consecutiveEmptyPolls++
            checkUsageStatsStall(usm, now)
        } else {
            consecutiveEmptyPolls = 0
        }

        val pkg = latestPkg ?: return
        val allowlist =
            runCatching {
                userPreferencesRepository.preferences.first().allowedPackages
            }.getOrDefault(emptySet())
        if (BlockPolicyEvaluator.shouldBlockPackage(pkg, session, packageName, essentials, allowlist)) {
            BlockerLauncher.launchBlockScreen(
                context = applicationContext,
                blockedPackage = pkg,
                beastMode = session.strict,
            )
        }
    }

    private fun checkUsageStatsStall(
        usm: UsageStatsManager,
        nowWallMs: Long,
    ) {
        if (consecutiveEmptyPolls < STALL_EMPTY_POLL_THRESHOLD) return
        if (nowWallMs - lastStallCheckWallMs < STALL_CHECK_COOLDOWN_MS) return
        lastStallCheckWallMs = nowWallMs

        val wideEvents = usm.queryEvents((nowWallMs - STALL_WIDE_WINDOW_MS).coerceAtLeast(0L), nowWallMs)
        if (wideEvents.hasNextEvent()) return

        val aggregate =
            usm.queryUsageStats(
                UsageStatsManager.INTERVAL_DAILY,
                (nowWallMs - STALL_AGGREGATE_WINDOW_MS).coerceAtLeast(0L),
                nowWallMs,
            )
        val latestAggregateUsed = aggregate?.maxOfOrNull { it.lastTimeUsed } ?: 0L
        if (latestAggregateUsed > 0L && nowWallMs - latestAggregateUsed <= STALL_AGGREGATE_WINDOW_MS) {
            Log.w(TAG, "UsageStats events stalled for 30m while aggregate stats remained fresh")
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
        NotificationCompat
            .Builder(this, CHANNEL_ONGOING)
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
            NotificationCompat
                .Builder(this, CHANNEL_ALERTS)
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
        unregisterReceiver(screenStateReceiver)
        scope.cancel()
        super.onDestroy()
    }

    companion object {
        private const val TAG = "BlockerMonitorService"
        private const val CHANNEL_ONGOING = "scrollbane_focus"
        private const val CHANNEL_ALERTS = "scrollbane_alerts"
        private const val NOTIFICATION_ID = 1001
        private const val ALERT_NOTIFICATION_ID = 1002
        private const val POLL_INTERVAL_MS = 1_000L
        private const val SCREEN_OFF_IDLE_INTERVAL_MS = 5_000L
        private const val INITIAL_LOOKBACK_MS = 10_000L
        private const val OVERLAP_LOOKBACK_MS = 10_000L
        private const val CHECKPOINT_INTERVAL_MS = 60_000L
        private const val STALL_EMPTY_POLL_THRESHOLD = 60
        private const val STALL_CHECK_COOLDOWN_MS = 300_000L
        private const val STALL_WIDE_WINDOW_MS = 1_800_000L
        private const val STALL_AGGREGATE_WINDOW_MS = 900_000L
    }
}
