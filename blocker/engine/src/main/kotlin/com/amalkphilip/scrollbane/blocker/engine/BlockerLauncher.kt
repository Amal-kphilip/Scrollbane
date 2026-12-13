package com.amalkphilip.scrollbane.blocker.engine

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat

object BlockerLauncher {
    const val EXTRA_BLOCKED_PACKAGE = "extra_blocked_package"
    const val EXTRA_BLOCKED_LABEL = "extra_blocked_label"
    const val EXTRA_BEAST_MODE = "extra_beast_mode"

    fun launchBlockScreen(
        context: Context,
        blockedPackage: String,
        blockedLabel: String? = null,
        beastMode: Boolean = false,
    ) {
        val label =
            blockedLabel ?: runCatching {
                val pm = context.packageManager
                val info = pm.getApplicationInfo(blockedPackage, 0)
                pm.getApplicationLabel(info).toString()
            }.getOrDefault(blockedPackage)

        val intent =
            Intent(context, BlockActivity::class.java).apply {
                addFlags(
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                        Intent.FLAG_ACTIVITY_SINGLE_TOP,
                )
                putExtra(EXTRA_BLOCKED_PACKAGE, blockedPackage)
                putExtra(EXTRA_BLOCKED_LABEL, label)
                putExtra(EXTRA_BEAST_MODE, beastMode)
            }
        runCatching {
            context.startActivity(intent)
        }.onFailure {
            postBlockNotificationFallback(context, intent, label)
        }
    }

    private fun postBlockNotificationFallback(
        context: Context,
        intent: Intent,
        appLabel: String,
    ) {
        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        nm.createNotificationChannel(
            NotificationChannel(CHANNEL_BLOCK_FALLBACK, "Blocked App Alert", NotificationManager.IMPORTANCE_HIGH),
        )
        val pending =
            PendingIntent.getActivity(
                context,
                appLabel.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
        val notification =
            NotificationCompat
                .Builder(context, CHANNEL_BLOCK_FALLBACK)
                .setSmallIcon(android.R.drawable.ic_lock_idle_lock)
                .setContentTitle("$appLabel is blocked")
                .setContentText("You're focusing. Tap to return to Scrollbane.")
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(pending, true)
                .setAutoCancel(true)
                .build()
        nm.notify(NOTIFICATION_FALLBACK_ID, notification)
    }

    private const val CHANNEL_BLOCK_FALLBACK = "scrollbane_block_fallback"
    private const val NOTIFICATION_FALLBACK_ID = 1003

    fun goHome(context: Context) {
        val homeIntent =
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        context.startActivity(homeIntent)
    }
}
