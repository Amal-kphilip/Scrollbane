package com.amalkphilip.scrollbane.core.data.repository

import com.amalkphilip.scrollbane.core.database.dao.ScheduleDao
import com.amalkphilip.scrollbane.core.database.entity.ScheduleEntity
import com.amalkphilip.scrollbane.core.domain.model.BlockSchedule
import com.amalkphilip.scrollbane.core.domain.repository.ScheduleRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomScheduleRepository
    @Inject
    constructor(
        private val scheduleDao: ScheduleDao,
    ) : ScheduleRepository {
        override val schedules: Flow<List<BlockSchedule>> =
            combine(
                scheduleDao.observeSchedules(),
                scheduleDao.observeAllScheduleApps(),
            ) { entities, apps ->
                val appMap = apps.groupBy({ it.scheduleId }, { it.packageName })
                entities.map { it.toDomain(appMap[it.id].orEmpty().toSet()) }
            }

        override suspend fun getAllSnapshot(): List<BlockSchedule> =
            scheduleDao.getAllSchedules().map { entity ->
                val apps = scheduleDao.getAppsForSchedule(entity.id).map { it.packageName }.toSet()
                entity.toDomain(apps)
            }

        override suspend fun upsertSchedule(schedule: BlockSchedule) {
            scheduleDao.upsertScheduleWithApps(
                entity =
                    ScheduleEntity(
                        id = schedule.id,
                        name = schedule.name,
                        emoji = schedule.emoji,
                        startMin = schedule.startMin,
                        endMin = schedule.endMin,
                        daysMask = schedule.daysMask,
                        strict = schedule.strict,
                        enabled = schedule.enabled,
                        pausedUntilDate = schedule.pausedUntilDate,
                        xpReward = schedule.xpReward,
                    ),
                packages = schedule.blockedPackages,
            )
        }

        override suspend fun setEnabled(
            id: String,
            enabled: Boolean,
        ) {
            scheduleDao.setEnabled(id, enabled)
        }

        override suspend fun pauseForDate(
            id: String,
            dateKey: String?,
        ) {
            scheduleDao.setPausedDate(id, dateKey)
        }

        override suspend fun deleteSchedule(id: String) {
            scheduleDao.deleteSchedule(id)
        }

        private fun ScheduleEntity.toDomain(apps: Set<String>): BlockSchedule =
            BlockSchedule(
                id = id,
                name = name,
                emoji = emoji,
                startMin = startMin,
                endMin = endMin,
                daysMask = daysMask,
                strict = strict,
                enabled = enabled,
                pausedUntilDate = pausedUntilDate,
                xpReward = xpReward,
                blockedPackages = apps,
            )
    }
