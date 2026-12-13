package com.amalkphilip.scrollbane.core.data.sync

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.amalkphilip.scrollbane.core.data.auth.TokenStorage
import com.amalkphilip.scrollbane.core.data.remote.SupabaseApiClient
import com.amalkphilip.scrollbane.core.database.dao.OutboxDao
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.serialization.json.jsonObject
import java.util.concurrent.TimeUnit
import kotlin.math.min

@HiltWorker
class SyncOutboxWorker
    @AssistedInject
    constructor(
        @Assisted appContext: Context,
        @Assisted params: WorkerParameters,
        private val outboxDao: OutboxDao,
        private val apiClient: SupabaseApiClient,
        private val tokenStorage: TokenStorage,
    ) : CoroutineWorker(appContext, params) {
        override suspend fun doWork(): Result {
            if (!apiClient.isConfigured) return Result.success()
            val token = tokenStorage.accessToken ?: return Result.success()

            val now = System.currentTimeMillis()
            val ready = outboxDao.getReadyEvents(now)
            var anyTransientFailure = false

            for (item in ready) {
                val payload =
                    runCatching {
                        apiClient.json.parseToJsonElement(item.payloadJson).jsonObject
                    }.getOrNull()
                if (payload == null) {
                    outboxDao.deleteById(item.id)
                    continue
                }

                val res =
                    runCatching {
                        apiClient.postJson("/functions/v1/submit-session", payload, bearerToken = token)
                    }.getOrNull()

                if (res != null && (res.isSuccessful || res.code == 409)) {
                    outboxDao.deleteById(item.id)
                } else {
                    val nextAttempts = item.attempts + 1
                    val backoffMs = min(3_600_000L, 15_000L * (1L shl min(nextAttempts, 7)))
                    outboxDao.markRetry(item.id, nextAttempts, now + backoffMs)
                    anyTransientFailure = true
                }
            }

            return if (anyTransientFailure) Result.retry() else Result.success()
        }

        companion object {
            private const val WORK_NAME = "scrollbane_sync_outbox"

            fun enqueue(context: Context) {
                val req =
                    OneTimeWorkRequestBuilder<SyncOutboxWorker>()
                        .setConstraints(
                            Constraints
                                .Builder()
                                .setRequiredNetworkType(NetworkType.CONNECTED)
                                .build(),
                        ).setBackoffCriteria(BackoffPolicy.EXPONENTIAL, 30, TimeUnit.SECONDS)
                        .build()
                WorkManager.getInstance(context).enqueueUniqueWork(
                    WORK_NAME,
                    ExistingWorkPolicy.KEEP,
                    req,
                )
            }
        }
    }
