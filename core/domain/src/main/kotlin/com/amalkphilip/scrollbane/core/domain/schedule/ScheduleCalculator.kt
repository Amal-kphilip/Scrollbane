package com.amalkphilip.scrollbane.core.domain.schedule

import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import java.time.DayOfWeek
import java.time.ZonedDateTime

object ScheduleCalculator {
    const val EVERY_DAY_MASK = 0b1111111
    const val WEEKDAYS_MASK = 0b0011111
    const val WEEKENDS_MASK = 0b1100000

    fun isDayIncluded(
        daysMask: Int,
        dayOfWeek: DayOfWeek,
    ): Boolean {
        val bit = 1 shl (dayOfWeek.value - 1)
        return (daysMask and bit) != 0
    }

    fun toggleDay(
        daysMask: Int,
        dayOfWeek: DayOfWeek,
    ): Int {
        val bit = 1 shl (dayOfWeek.value - 1)
        return daysMask xor bit
    }

    fun isScheduleActiveAt(
        schedule: BlockSchedule,
        now: ZonedDateTime,
    ): Boolean {
        if (!schedule.enabled) return false
        val todayKey = now.toLocalDate().toString()
        if (schedule.pausedUntilDate == todayKey) return false

        val nowMin = now.hour * 60 + now.minute
        return if (!schedule.isOvernight) {
            isDayIncluded(schedule.daysMask, now.dayOfWeek) &&
                nowMin >= schedule.startMin &&
                nowMin < schedule.endMin
        } else {
            val todayPart = isDayIncluded(schedule.daysMask, now.dayOfWeek) && nowMin >= schedule.startMin
            val yesterday = now.minusDays(1).dayOfWeek
            val yesterdayPart = isDayIncluded(schedule.daysMask, yesterday) && nowMin < schedule.endMin
            todayPart || yesterdayPart
        }
    }

    fun mergeActiveBlockedPackages(
        schedules: List<BlockSchedule>,
        now: ZonedDateTime,
        defaultBlockedPackages: Set<String>,
    ): Set<String> {
        val active = schedules.filter { isScheduleActiveAt(it, now) }
        if (active.isEmpty()) return emptySet()
        return active.flatMapTo(mutableSetOf()) { schedule ->
            schedule.blockedPackages.ifEmpty { defaultBlockedPackages }
        }
    }

    fun formatTimeRange(
        startMin: Int,
        endMin: Int,
    ): String = "${formatMinute(startMin)} - ${formatMinute(endMin)}"

    fun formatMinute(minuteOfDay: Int): String {
        val clamped = ((minuteOfDay % 1440) + 1440) % 1440
        val h24 = clamped / 60
        val m = clamped % 60
        val amPm = if (h24 < 12) "AM" else "PM"
        val h12 =
            when {
                h24 == 0 -> 12
                h24 > 12 -> h24 - 12
                else -> h24
            }
        return "$h12:${m.toString().padStart(2, '0')} $amPm"
    }
}
