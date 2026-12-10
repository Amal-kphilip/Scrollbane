package com.amalkphilip.scrollbane.blocker.engine

import android.content.Context
import android.content.Intent
import android.os.SystemClock
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class IntentionGatekeeper
    @Inject
    constructor() {
        private val activePasses = ConcurrentHashMap<String, Long>()
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        fun hasActivePass(
            packageName: String,
            nowElapsedMs: Long = SystemClock.elapsedRealtime(),
        ): Boolean {
            val expiry = activePasses[packageName] ?: return false
            if (nowElapsedMs < expiry) return true
            activePasses.remove(packageName)
            return false
        }

        fun grantPassAndScheduleExpiry(
            context: Context,
            packageName: String,
            appLabel: String,
            minutes: Int,
        ) {
            val durationMs = minutes.coerceAtLeast(1) * 60_000L
            val expiresAt = SystemClock.elapsedRealtime() + durationMs
            activePasses[packageName] = expiresAt
            scope.launch {
                delay(durationMs)
                val current = activePasses[packageName]
                if (current != null && SystemClock.elapsedRealtime() >= current) {
                    activePasses.remove(packageName)
                    BlockerLauncher.launchBlockScreen(
                        context = context.applicationContext,
                        blockedPackage = packageName,
                        blockedLabel = appLabel,
                        beastMode = false,
                    )
                }
            }
        }

        fun launchInterstitial(
            context: Context,
            packageName: String,
        ) {
            val intent =
                Intent(context, IntentionInterstitialActivity::class.java).apply {
                    addFlags(
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP,
                    )
                    putExtra(BlockerLauncher.EXTRA_BLOCKED_PACKAGE, packageName)
                }
            context.startActivity(intent)
        }
    }
