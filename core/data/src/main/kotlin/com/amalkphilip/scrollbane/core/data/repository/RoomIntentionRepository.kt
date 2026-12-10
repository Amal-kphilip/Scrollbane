package com.amalkphilip.scrollbane.core.data.repository

import com.amalkphilip.scrollbane.core.database.dao.IntentionDao
import com.amalkphilip.scrollbane.core.database.entity.IntentionEntity
import com.amalkphilip.scrollbane.core.database.entity.IntentionUsageEntity
import com.amalkphilip.scrollbane.core.domain.model.AppIntention
import com.amalkphilip.scrollbane.core.domain.repository.IntentionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RoomIntentionRepository
    @Inject
    constructor(
        private val intentionDao: IntentionDao,
    ) : IntentionRepository {
        override fun observeIntentionsForDate(dateKey: String): Flow<List<AppIntention>> =
            combine(
                intentionDao.observeAllIntentions(),
                intentionDao.observeUsageForDate(dateKey),
            ) { intentions, usages ->
                val usageMap = usages.associateBy { it.packageName }
                intentions.map { entity ->
                    val usage = usageMap[entity.packageName]
                    AppIntention(
                        packageName = entity.packageName,
                        appLabel = entity.appLabel,
                        maxOpensPerDay = entity.maxOpens,
                        minutesPerOpen = entity.minutesPerOpen,
                        opensToday = usage?.opens ?: 0,
                        usedMsToday = usage?.usedMs ?: 0L,
                    )
                }
            }

        override suspend fun getIntentionForApp(
            packageName: String,
            dateKey: String,
        ): AppIntention? {
            val entity = intentionDao.getIntention(packageName) ?: return null
            val usage = intentionDao.getUsage(packageName, dateKey)
            return AppIntention(
                packageName = entity.packageName,
                appLabel = entity.appLabel,
                maxOpensPerDay = entity.maxOpens,
                minutesPerOpen = entity.minutesPerOpen,
                opensToday = usage?.opens ?: 0,
                usedMsToday = usage?.usedMs ?: 0L,
            )
        }

        override suspend fun upsertIntention(
            packageName: String,
            appLabel: String,
            maxOpens: Int,
            minutesPerOpen: Int,
        ) {
            intentionDao.upsertIntention(
                IntentionEntity(
                    packageName = packageName,
                    appLabel = appLabel,
                    maxOpens = maxOpens.coerceIn(1, 50),
                    minutesPerOpen = minutesPerOpen.coerceIn(1, 60),
                ),
            )
        }

        override suspend fun deleteIntention(packageName: String) {
            intentionDao.deleteIntention(packageName)
        }

        override suspend fun recordOpen(
            packageName: String,
            dateKey: String,
        ) {
            val prev = intentionDao.getUsage(packageName, dateKey)
            intentionDao.upsertUsage(
                IntentionUsageEntity(
                    packageName = packageName,
                    date = dateKey,
                    opens = (prev?.opens ?: 0) + 1,
                    usedMs = prev?.usedMs ?: 0L,
                ),
            )
        }
    }
