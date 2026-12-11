package com.amalkphilip.scrollbane.core.domain.screentime

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class UsageEventAggregatorTest {
    @Test
    fun `computes accurate foreground durations across app switches and screen off`() {
        val events =
            listOf(
                RawUsageEvent("com.instagram", RawUsageEventType.FOREGROUND, 1_000L),
                RawUsageEvent("com.instagram", RawUsageEventType.BACKGROUND, 61_000L),
                RawUsageEvent("com.youtube", RawUsageEventType.FOREGROUND, 65_000L),
                RawUsageEvent("android", RawUsageEventType.SCREEN_OFF, 125_000L),
            )
        val result = UsageEventAggregator.aggregateDurations(events, 0L, 200_000L)
        assertEquals(60_000L, result["com.instagram"])
        assertEquals(60_000L, result["com.youtube"])
    }

    @Test
    fun `closes active app session at windowEndMs`() {
        val events =
            listOf(
                RawUsageEvent("com.brave", RawUsageEventType.FOREGROUND, 50_000L),
            )
        val result = UsageEventAggregator.aggregateDurations(events, 0L, 110_000L)
        assertEquals(60_000L, result["com.brave"])
    }
}
