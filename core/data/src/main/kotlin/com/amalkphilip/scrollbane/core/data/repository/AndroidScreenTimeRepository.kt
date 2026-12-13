package com.amalkphilip.scrollbane.core.data.repository

import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import com.amalkphilip.scrollbane.core.domain.model.AppUsageEntry
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTime
import com.amalkphilip.scrollbane.core.domain.model.DailyScreenTimeSummary
import com.amalkphilip.scrollbane.core.domain.repository.ScreenTimeRepository
import com.amalkphilip.scrollbane.core.domain.screentime.RawUsageEvent
import com.amalkphilip.scrollbane.core.domain.screentime.RawUsageEventType
import com.amalkphilip.scrollbane.core.domain.screentime.UsageEventAggregator
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.ZoneId
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidScreenTimeRepository
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) : ScreenTimeRepository {
        override suspend fun getDailyScreenTime(date: LocalDate): DailyScreenTime =
            withContext(Dispatchers.IO) {
                val zone = ZoneId.systemDefault()
                val startMs = date.atStartOfDay(zone).toInstant().toEpochMilli()
                val endOfDayMs =
                    date
                        .plusDays(1)
                        .atStartOfDay(zone)
                        .toInstant()
                        .toEpochMilli()
                val nowMs = System.currentTimeMillis()
                val windowEndMs = minOf(endOfDayMs, nowMs)

                if (windowEndMs <= startMs) {
                    return@withContext DailyScreenTime(date, 0L, emptyList())
                }

                val rawEvents = queryRawEvents(startMs, windowEndMs)
                val durations = UsageEventAggregator.aggregateDurations(rawEvents, startMs, windowEndMs)
                val pm = context.packageManager

                val entries =
                    durations.entries
                        .asSequence()
                        .filter { (pkg, ms) ->
                            pkg != context.packageName && ms >= 60_000L && pm.getLaunchIntentForPackage(pkg) != null
                        }.map { (pkg, ms) ->
                            val label =
                                runCatching {
                                    val info = pm.getApplicationInfo(pkg, 0)
                                    pm.getApplicationLabel(info).toString()
                                }.getOrDefault(pkg)
                            AppUsageEntry(packageName = pkg, appLabel = label, durationMs = ms)
                        }.sortedByDescending { it.durationMs }
                        .toList()

                val totalMs = entries.sumOf { it.durationMs }
                DailyScreenTime(date = date, totalMs = totalMs, apps = entries)
            }

        override suspend fun getWeeklySummaries(endDate: LocalDate): List<DailyScreenTimeSummary> =
            withContext(Dispatchers.IO) {
                (6L downTo 0L).map { offset ->
                    val day = endDate.minusDays(offset)
                    val daily = getDailyScreenTime(day)
                    DailyScreenTimeSummary(date = day, totalMs = daily.totalMs)
                }
            }

        private fun queryRawEvents(
            startMs: Long,
            endMs: Long,
        ): List<RawUsageEvent> {
            val usm = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val events = usm.queryEvents(startMs, endMs) ?: return emptyList()
            val event = UsageEvents.Event()
            val result = mutableListOf<RawUsageEvent>()

            while (events.hasNextEvent()) {
                events.getNextEvent(event)
                val mappedType =
                    when (event.eventType) {
                        UsageEvents.Event.ACTIVITY_RESUMED -> RawUsageEventType.FOREGROUND
                        UsageEvents.Event.ACTIVITY_PAUSED -> RawUsageEventType.BACKGROUND
                        UsageEvents.Event.SCREEN_NON_INTERACTIVE -> RawUsageEventType.SCREEN_OFF
                        else -> null
                    } ?: continue

                result.add(
                    RawUsageEvent(
                        packageName = event.packageName.orEmpty(),
                        type = mappedType,
                        timestampMs = event.timeStamp,
                    ),
                )
            }
            return result
        }
    }
