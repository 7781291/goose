package com.goose.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface GooseDao {
    // Daily metrics
    @Query("SELECT * FROM daily_metric_summary ORDER BY date DESC")
    fun observeAllDailyMetrics(): Flow<List<DailyMetricSummary>>

    @Query("SELECT * FROM daily_metric_summary WHERE date = :date")
    fun observeDailyMetric(date: String): Flow<DailyMetricSummary?>

    @Query("SELECT * FROM daily_metric_summary WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC")
    fun observeDailyMetricsRange(startDate: String, endDate: String): Flow<List<DailyMetricSummary>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMetric(metric: DailyMetricSummary)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyMetrics(metrics: List<DailyMetricSummary>)

    @Query("DELETE FROM daily_metric_summary")
    suspend fun deleteAllDailyMetrics()

    // Sleep sessions
    @Query("SELECT * FROM sleep_session ORDER BY startTimeMs DESC")
    fun observeAllSleepSessions(): Flow<List<SleepSession>>

    @Query("SELECT * FROM sleep_session WHERE id = :id")
    fun observeSleepSession(id: String): Flow<SleepSession?>

    @Query("SELECT * FROM sleep_session WHERE startTimeMs BETWEEN :startMs AND :endMs ORDER BY startTimeMs DESC")
    fun observeSleepSessionsRange(startMs: Long, endMs: Long): Flow<List<SleepSession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSleepSession(session: SleepSession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSleepSessions(sessions: List<SleepSession>)

    @Query("DELETE FROM sleep_session")
    suspend fun deleteAllSleepSessions()

    // Heart rate samples
    @Query("SELECT * FROM heart_rate_sample WHERE timestampMs BETWEEN :startMs AND :endMs ORDER BY timestampMs ASC")
    fun observeHeartRateSamples(startMs: Long, endMs: Long): Flow<List<HeartRateSample>>

    @Query("SELECT * FROM heart_rate_sample ORDER BY timestampMs DESC LIMIT :limit")
    fun observeRecentHeartRateSamples(limit: Int): Flow<List<HeartRateSample>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHeartRateSamples(samples: List<HeartRateSample>)

    @Query("DELETE FROM heart_rate_sample WHERE timestampMs < :beforeMs")
    suspend fun deleteOldHeartRateSamples(beforeMs: Long)

    @Query("DELETE FROM heart_rate_sample")
    suspend fun deleteAllHeartRateSamples()

    // Activity sessions
    @Query("SELECT * FROM activity_session ORDER BY startTimeMs DESC")
    fun observeAllActivitySessions(): Flow<List<ActivitySession>>

    @Query("SELECT * FROM activity_session WHERE id = :id")
    fun observeActivitySession(id: String): Flow<ActivitySession?>

    @Query("SELECT * FROM activity_session WHERE startTimeMs BETWEEN :startMs AND :endMs ORDER BY startTimeMs DESC")
    fun observeActivitySessionsRange(startMs: Long, endMs: Long): Flow<List<ActivitySession>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivitySession(session: ActivitySession)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertActivitySessions(sessions: List<ActivitySession>)

    @Query("DELETE FROM activity_session")
    suspend fun deleteAllActivitySessions()
}
