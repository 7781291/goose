package com.goose.data

import com.goose.bridge.GooseRustBridge
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import org.json.JSONObject

class GooseRepository(
    private val dao: GooseDao,
    private val bridge: GooseRustBridge = GooseRustBridge
) {
    // --- Bridge queries with Room cache pattern ---

    suspend fun refreshDailyMetricsFromBridge(date: String) = withContext(Dispatchers.IO) {
        try {
            val args = JSONObject().put("date", date)
            val result = bridge.request("get_daily_metrics", args)
            val metric = DailyMetricSummary(
                date = date,
                recoveryScore = result.optDouble("recovery_score").takeIf { !it.isNaN() },
                strainScore = result.optDouble("strain_score").takeIf { !it.isNaN() },
                hrvRmssd = result.optDouble("hrv_rmssd").takeIf { !it.isNaN() },
                restingHeartRate = result.optDouble("resting_heart_rate").takeIf { !it.isNaN() },
                sleepPerformance = result.optDouble("sleep_performance").takeIf { !it.isNaN() },
                sleepDurationMs = result.optLong("sleep_duration_ms").takeIf { it != 0L },
                respiratoryRate = result.optDouble("respiratory_rate").takeIf { !it.isNaN() },
                spo2 = result.optDouble("spo2").takeIf { !it.isNaN() },
                skinTempC = result.optDouble("skin_temp_c").takeIf { !it.isNaN() }
            )
            dao.upsertDailyMetric(metric)
        } catch (_: Exception) {
            // Bridge not available (stub .so) or method not implemented yet
        }
    }

    suspend fun queryBridge(method: String, args: JSONObject = JSONObject()): JSONObject? =
        withContext(Dispatchers.IO) {
            try {
                bridge.request(method, args)
            } catch (_: Exception) {
                null
            }
        }

    // --- Room DAO observables (UI layer reads from cache) ---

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
