package com.goose.data

import kotlinx.coroutines.flow.Flow

class GooseRepository(private val dao: GooseDao) {
    // Daily metrics
    fun observeAllDailyMetrics(): Flow<List<DailyMetricSummary>> = dao.observeAllDailyMetrics()
    fun observeDailyMetric(date: String): Flow<DailyMetricSummary?> = dao.observeDailyMetric(date)
    fun observeDailyMetricsRange(startDate: String, endDate: String): Flow<List<DailyMetricSummary>> =
        dao.observeDailyMetricsRange(startDate, endDate)
    suspend fun upsertDailyMetric(metric: DailyMetricSummary) = dao.upsertDailyMetric(metric)
    suspend fun upsertDailyMetrics(metrics: List<DailyMetricSummary>) = dao.upsertDailyMetrics(metrics)

    // Sleep sessions
    fun observeAllSleepSessions(): Flow<List<SleepSession>> = dao.observeAllSleepSessions()
    fun observeSleepSession(id: String): Flow<SleepSession?> = dao.observeSleepSession(id)
    fun observeSleepSessionsRange(startMs: Long, endMs: Long): Flow<List<SleepSession>> =
        dao.observeSleepSessionsRange(startMs, endMs)
    suspend fun upsertSleepSession(session: SleepSession) = dao.upsertSleepSession(session)
    suspend fun upsertSleepSessions(sessions: List<SleepSession>) = dao.upsertSleepSessions(sessions)

    // Heart rate samples
    fun observeHeartRateSamples(startMs: Long, endMs: Long): Flow<List<HeartRateSample>> =
        dao.observeHeartRateSamples(startMs, endMs)
    fun observeRecentHeartRateSamples(limit: Int): Flow<List<HeartRateSample>> =
        dao.observeRecentHeartRateSamples(limit)
    suspend fun upsertHeartRateSamples(samples: List<HeartRateSample>) = dao.upsertHeartRateSamples(samples)
    suspend fun deleteOldHeartRateSamples(beforeMs: Long) = dao.deleteOldHeartRateSamples(beforeMs)

    // Activity sessions
    fun observeAllActivitySessions(): Flow<List<ActivitySession>> = dao.observeAllActivitySessions()
    fun observeActivitySession(id: String): Flow<ActivitySession?> = dao.observeActivitySession(id)
    fun observeActivitySessionsRange(startMs: Long, endMs: Long): Flow<List<ActivitySession>> =
        dao.observeActivitySessionsRange(startMs, endMs)
    suspend fun upsertActivitySession(session: ActivitySession) = dao.upsertActivitySession(session)
    suspend fun upsertActivitySessions(sessions: List<ActivitySession>) = dao.upsertActivitySessions(sessions)

    // Cache management
    suspend fun clearAllCaches() {
        dao.deleteAllDailyMetrics()
        dao.deleteAllSleepSessions()
        dao.deleteAllHeartRateSamples()
        dao.deleteAllActivitySessions()
    }
}
