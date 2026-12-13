package com.amalkphilip.scrollbane

import android.app.Activity
import android.util.Log
import androidx.metrics.performance.JankStats

object DebugJankTracker {
    fun attach(activity: Activity): JankStats? =
        runCatching {
            // Force DecorView installation if not yet attached so window.peekDecorView() is non-null.
            activity.window.decorView
            JankStats.createAndTrack(activity.window) { frameData ->
                if (frameData.isJank) {
                    Log.w(
                        "ScrollbaneJank",
                        "Janky frame (${frameData.frameDurationUiNanos / 1_000_000}ms): ${frameData.states}",
                    )
                }
            }
        }.onFailure { error ->
            Log.w("ScrollbaneJank", "Skipped JankStats attach: ${error.message}")
        }.getOrNull()
}
