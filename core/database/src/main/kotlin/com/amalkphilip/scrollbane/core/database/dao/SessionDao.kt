package com.amalkphilip.scrollbane.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.amalkphilip.scrollbane.core.database.entity.DailyStatsEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionAppEntity
import com.amalkphilip.scrollbane.core.database.entity.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startedAtWallMs DESC LIMIT 1")
    fun observeActiveSession(): Flow<SessionEntity?>

    @Query("SELECT * FROM sessions WHERE status = 'ACTIVE' ORDER BY startedAtWallMs DESC LIMIT 1")
    suspend fun getActiveSession(): SessionEntity?

    @Query("SELECT packageName FROM session_apps WHERE sessionId = :sessionId")
    fun observeSessionApps(sessionId: String): Flow<List<String>>

    @Query("SELECT packageName FROM session_apps WHERE sessionId = :sessionId")
    suspend fun getSessionApps(sessionId: String): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: SessionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSessionApps(apps: List<SessionAppEntity>)

    @Transaction
    suspend fun insertSessionWithApps(
        session: SessionEntity,
        packages: Set<String>,
    ) {
        insertSession(session)
        if (packages.isNotEmpty()) {
            insertSessionApps(packages.map { SessionAppEntity(session.id, it) })
        }
    }

    @Query(
        "UPDATE sessions SET accumulatedMs = :accumulatedMs, startedAtElapsedMs = :newStartedAtElapsedMs " +
            "WHERE id = :sessionId AND status = 'ACTIVE'",
    )
    suspend fun updateCheckpoint(
        sessionId: String,
        accumulatedMs: Long,
        newStartedAtElapsedMs: Long,
    )

    @Query(
        "UPDATE sessions SET status = :status, endedAtWallMs = :endedAtWallMs, " +
            "accumulatedMs = :accumulatedMs, emergencyUnlockReason = :reason WHERE id = :sessionId",
    )
    suspend fun finishSession(
        sessionId: String,
        status: String,
        endedAtWallMs: Long,
        accumulatedMs: Long,
        reason: String?,
    )

    @Query("SELECT * FROM daily_stats WHERE date = :date LIMIT 1")
    suspend fun getDailyStats(date: String): DailyStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyStats(stats: DailyStatsEntity)
}
