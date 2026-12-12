package com.amalkphilip.scrollbane

import android.app.Activity
import android.util.Log
import androidx.metrics.performance.JankStats

object DebugJankTracker {
    fun attach(activity: Activity): JankStats =
        JankStats.createAndTrack(activity.window) { frameData ->
            if (frameData.isJank) {
                Log.w(
                    "ScrollbaneJank",
                    "Janky frame (${frameData.frameDurationUiNanos / 1_000_000}ms): ${frameData.states}",
                )
            }
        }
}
