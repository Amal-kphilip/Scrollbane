package com.amalkphilip.scrollbane.core.domain.screentime

enum class RawUsageEventType {
    FOREGROUND,
    BACKGROUND,
    SCREEN_OFF,
}

data class RawUsageEvent(
    val packageName: String,
    val type: RawUsageEventType,
    val timestampMs: Long,
)

object UsageEventAggregator {
    fun aggregateDurations(
        events: List<RawUsageEvent>,
        windowStartMs: Long,
        windowEndMs: Long,
    ): Map<String, Long> {
        if (windowEndMs <= windowStartMs || events.isEmpty()) return emptyMap()

        val totals = mutableMapOf<String, Long>()
        var activePkg: String? = null
        var activeStartMs = 0L

        for (event in events.sortedBy { it.timestampMs }) {
            val ts = event.timestampMs.coerceIn(windowStartMs, windowEndMs)
            when (event.type) {
                RawUsageEventType.FOREGROUND -> {
                    closeActive(totals, activePkg, activeStartMs, ts)
                    activePkg = event.packageName
                    activeStartMs = ts
                }
                RawUsageEventType.BACKGROUND -> {
                    if (activePkg == event.packageName) {
                        closeActive(totals, activePkg, activeStartMs, ts)
                        activePkg = null
                    }
                }
                RawUsageEventType.SCREEN_OFF -> {
                    closeActive(totals, activePkg, activeStartMs, ts)
                    activePkg = null
                }
            }
        }

        closeActive(totals, activePkg, activeStartMs, windowEndMs)
        return totals.filterValues { it >= 1_000L }
    }

    private fun closeActive(
        totals: MutableMap<String, Long>,
        pkg: String?,
        startMs: Long,
        endMs: Long,
    ) {
        if (pkg != null && endMs > startMs) {
            totals[pkg] = (totals[pkg] ?: 0L) + (endMs - startMs)
        }
    }
}
