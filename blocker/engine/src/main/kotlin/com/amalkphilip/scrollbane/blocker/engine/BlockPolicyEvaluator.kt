package com.amalkphilip.scrollbane.blocker.engine

import com.amalkphilip.scrollbane.core.domain.model.ActiveSession
import com.amalkphilip.scrollbane.core.domain.model.BlockMode

object BlockPolicyEvaluator {
    private val alwaysAllowedPackages =
        setOf(
            "com.android.systemui",
            "com.android.phone",
            "com.android.server.telecom",
            "com.android.emergency",
            "com.google.android.permissioncontroller",
            "com.android.permissioncontroller",
        )

    private val settingsPackages =
        setOf(
            "com.android.settings",
        )

    private val installerPackages =
        setOf(
            "com.google.android.packageinstaller",
            "com.android.packageinstaller",
            "com.samsung.android.packageinstaller",
        )

    fun shouldBlockPackage(
        packageName: String,
        session: ActiveSession,
        selfPackage: String,
        essentialPackages: Set<String>,
        userAllowlist: Set<String> = emptySet(),
    ): Boolean {
        if (packageName.isBlank()) return false
        if (packageName == selfPackage || packageName.startsWith("$selfPackage.")) return false
        if (packageName in alwaysAllowedPackages) return false

        return when (session.mode) {
            BlockMode.SPECIFIC_APPS -> packageName in session.blockedPackages
            BlockMode.ALL_APPS -> {
                if (packageName in essentialPackages || packageName in userAllowlist) return false
                if (!session.strict && packageName in settingsPackages) return false
                true
            }
        }
    }

    fun isBeastModeTamperTarget(
        packageName: String,
        visibleTextLower: String,
        strict: Boolean,
    ): Boolean {
        if (!strict) return false
        if (packageName in settingsPackages) {
            return visibleTextLower.contains("scrollbane") ||
                visibleTextLower.contains("accessibility")
        }
        if (packageName in installerPackages) {
            return visibleTextLower.contains("scrollbane")
        }
        return false
    }
}
