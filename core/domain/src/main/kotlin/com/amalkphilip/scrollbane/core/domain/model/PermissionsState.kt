package com.amalkphilip.scrollbane.core.domain.model

enum class AppPermission {
    USAGE_ACCESS,
    ACCESSIBILITY,
    OVERLAY,
    NOTIFICATIONS,
    EXACT_ALARMS,
    BATTERY_OPTIMIZATION,
}

data class PermissionsState(
    val usageAccess: Boolean = false,
    val accessibility: Boolean = false,
    val overlay: Boolean = false,
    val notifications: Boolean = false,
    val exactAlarms: Boolean = false,
    val batteryOptimization: Boolean = false,
) {
    val allGranted: Boolean
        get() = usageAccess && accessibility && overlay && notifications && exactAlarms && batteryOptimization

    val coreBlockingReady: Boolean
        get() = accessibility || (usageAccess && overlay)
}
