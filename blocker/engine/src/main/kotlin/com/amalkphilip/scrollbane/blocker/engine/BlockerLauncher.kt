package com.amalkphilip.scrollbane.blocker.engine

import android.content.Context
import android.content.Intent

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
        context.startActivity(intent)
    }

    fun goHome(context: Context) {
        val homeIntent =
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        context.startActivity(homeIntent)
    }
}
