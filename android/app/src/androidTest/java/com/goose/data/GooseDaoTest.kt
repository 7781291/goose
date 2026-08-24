package com.goose.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Instrumented tests for [GooseDao] using an in-memory Room database.
 * Verifies insertion, natural-key deduplication, queries, Flow observation, and deletion.
 */
@RunWith(AndroidJUnit4::class)
class GooseDaoTest {

    private lateinit var database: GooseDatabase
    private lateinit var dao: GooseDao

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            GooseDatabase::class.java
        ).allowMainThreadQueries().build()
        dao = database.gooseDao()
    }

    @After
    fun tearDown() {
        database.close()
    }

    // --- DailyMetricSummary tests ---

    @Test
    fun insertAndQueryDailyMetric() = runTest {
        val metric = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = 85.0,
            strainScore = 12.5,
            hrvRmssd = 45.0,
            restingHeartRate = 55.0,
            sleepPerformance = 90.0,
            sleepDurationMs = 28800000L,
            respiratoryRate = 16.0,
            spo2 = 98.0,
            skinTempC = 33.5,
            updatedAt = 1000L
        )
        dao.upsertDailyMetric(metric)

        val result = dao.observeDailyMetric("2024-01-15").first()
        assertNotNull(result)
        assertEquals("2024-01-15", result!!.date)
        assertEquals(85.0, result.recoveryScore!!, 0.01)
        assertEquals(12.5, result.strainScore!!, 0.01)
    }

    @Test
    fun naturalKeyDeduplication_sameDateReplacesOldValues() = runTest {
        val original = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = 50.0,
            strainScore = 5.0,
            hrvRmssd = null,
            restingHeartRate = null,
            sleepPerformance = null,
            sleepDurationMs = null,
            respiratoryRate = null,
            spo2 = null,
            skinTempC = null,
            updatedAt = 1000L
        )
        dao.upsertDailyMetric(original)

        val updated = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = 92.0,
            strainScore = 18.0,
            hrvRmssd = 55.0,
            restingHeartRate = 52.0,
            sleepPerformance = 95.0,
            sleepDurationMs = 30000000L,
            respiratoryRate = 15.0,
            spo2 = 99.0,
            skinTempC = 34.0,
            updatedAt = 2000L
        )
        dao.upsertDailyMetric(updated)

        val all = dao.observeAllDailyMetrics().first()
        assertEquals(1, all.size)
        assertEquals(92.0, all[0].recoveryScore!!, 0.01)
        assertEquals(2000L, all[0].updatedAt)
    }

    @Test
    fun queryDailyMetricsByRange() = runTest {
        val metrics = listOf(
            makeDailyMetric("2024-01-10"),
            makeDailyMetric("2024-01-15"),
            makeDailyMetric("2024-01-20"),
            makeDailyMetric("2024-01-25")
        )
        dao.upsertDailyMetrics(metrics)

        val range = dao.observeDailyMetricsRange("2024-01-12", "2024-01-22").first()
        assertEquals(2, range.size)
        assertTrue(range.any { it.date == "2024-01-15" })
        assertTrue(range.any { it.date == "2024-01-20" })
    }

    @Test
    fun deleteAllDailyMetrics() = runTest {
        dao.upsertDailyMetric(makeDailyMetric("2024-01-15"))
        dao.upsertDailyMetric(makeDailyMetric("2024-01-16"))

        dao.deleteAllDailyMetrics()

        val all = dao.observeAllDailyMetrics().first()
        assertTrue(all.isEmpty())
    }

    // --- SleepSession tests ---

    @Test
    fun insertAndQuerySleepSession() = runTest {
        val session = SleepSession(
            id = "sleep-1",
            startTimeMs = 1000L,
            endTimeMs = 29000L,
            sleepPerformance = 88.0,
            sleepConsistency = 75.0,
            sleepEfficiency = 92.0,
            totalDurationMs = 28000L,
            remDurationMs = 7000L,
            deepDurationMs = 6000L,
            lightDurationMs = 12000L,
            awakeDurationMs = 3000L,
            sleepStagesJson = null,
            updatedAt = 1000L
        )
        dao.upsertSleepSession(session)

        val result = dao.observeSleepSession("sleep-1").first()
        assertNotNull(result)
        assertEquals("sleep-1", result!!.id)
        assertEquals(88.0, result.sleepPerformance!!, 0.01)
    }

    @Test
    fun querySleepSessionsByTimeRange() = runTest {
        dao.upsertSleepSessions(listOf(
            makeSleepSession("s1", startTimeMs = 1000L, endTimeMs = 2000L),
            makeSleepSession("s2", startTimeMs = 5000L, endTimeMs = 6000L),
            makeSleepSession("s3", startTimeMs = 9000L, endTimeMs = 10000L)
        ))

        val range = dao.observeSleepSessionsRange(4000L, 7000L).first()
        assertEquals(1, range.size)
        assertEquals("s2", range[0].id)
    }

    @Test
    fun deleteAllSleepSessions() = runTest {
        dao.upsertSleepSession(makeSleepSession("s1"))
        dao.deleteAllSleepSessions()
        val all = dao.observeAllSleepSessions().first()
        assertTrue(all.isEmpty())
    }

    // --- HeartRateSample tests ---

    @Test
    fun insertAndQueryHeartRateSamples() = runTest {
        val samples = listOf(
            HeartRateSample(timestampMs = 1000L, bpm = 72, source = "live"),
            HeartRateSample(timestampMs = 2000L, bpm = 75, source = "live"),
            HeartRateSample(timestampMs = 3000L, bpm = 68, source = "historical")
        )
        dao.upsertHeartRateSamples(samples)

        val range = dao.observeHeartRateSamples(1000L, 3000L).first()
        assertEquals(3, range.size)
        // Should be ordered by timestampMs ASC
        assertEquals(1000L, range[0].timestampMs)
        assertEquals(3000L, range[2].timestampMs)
    }

    @Test
    fun queryRecentHeartRateSamples() = runTest {
        val samples = (1..10).map {
            HeartRateSample(timestampMs = it.toLong() * 1000, bpm = 60 + it, source = "live")
        }
        dao.upsertHeartRateSamples(samples)

        val recent = dao.observeRecentHeartRateSamples(3).first()
        assertEquals(3, recent.size)
        // Ordered DESC, so most recent first
        assertEquals(10000L, recent[0].timestampMs)
        assertEquals(9000L, recent[1].timestampMs)
        assertEquals(8000L, recent[2].timestampMs)
    }

    @Test
    fun deleteOldHeartRateSamples() = runTest {
        val samples = listOf(
            HeartRateSample(timestampMs = 1000L, bpm = 72, source = "live"),
            HeartRateSample(timestampMs = 5000L, bpm = 75, source = "live"),
            HeartRateSample(timestampMs = 9000L, bpm = 68, source = "live")
        )
        dao.upsertHeartRateSamples(samples)

        dao.deleteOldHeartRateSamples(beforeMs = 6000L)

        val remaining = dao.observeHeartRateSamples(0L, Long.MAX_VALUE).first()
        assertEquals(1, remaining.size)
        assertEquals(9000L, remaining[0].timestampMs)
    }

    @Test
    fun deleteAllHeartRateSamples() = runTest {
        dao.upsertHeartRateSamples(listOf(
            HeartRateSample(timestampMs = 1000L, bpm = 72, source = "live")
        ))
        dao.deleteAllHeartRateSamples()
        val all = dao.observeHeartRateSamples(0L, Long.MAX_VALUE).first()
        assertTrue(all.isEmpty())
    }

    // --- ActivitySession tests ---

    @Test
    fun insertAndQueryActivitySession() = runTest {
        val session = ActivitySession(
            id = "act-1",
            startTimeMs = 1000L,
            endTimeMs = 5000L,
            activityType = "running",
            strain = 14.5,
            avgHeartRate = 155,
            maxHeartRate = 180,
            calories = 450.0,
            durationMs = 4000L,
            updatedAt = 1000L
        )
        dao.upsertActivitySession(session)

        val result = dao.observeActivitySession("act-1").first()
        assertNotNull(result)
        assertEquals("act-1", result!!.id)
        assertEquals("running", result.activityType)
        assertEquals(14.5, result.strain!!, 0.01)
    }

    @Test
    fun queryActivitySessionsByTimeRange() = runTest {
        dao.upsertActivitySessions(listOf(
            makeActivitySession("a1", startTimeMs = 1000L, endTimeMs = 2000L),
            makeActivitySession("a2", startTimeMs = 5000L, endTimeMs = 6000L),
            makeActivitySession("a3", startTimeMs = 9000L, endTimeMs = 10000L)
        ))

        val range = dao.observeActivitySessionsRange(4000L, 7000L).first()
        assertEquals(1, range.size)
        assertEquals("a2", range[0].id)
    }

    @Test
    fun deleteAllActivitySessions() = runTest {
        dao.upsertActivitySession(makeActivitySession("a1"))
        dao.deleteAllActivitySessions()
        val all = dao.observeAllActivitySessions().first()
        assertTrue(all.isEmpty())
    }

    // --- Flow observation test ---

    @Test
    fun flowEmitsUpdatesOnInsert() = runTest {
        // First emission: empty
        val initial = dao.observeAllDailyMetrics().first()
        assertTrue(initial.isEmpty())

        // Insert a metric, then collect the flow again
        dao.upsertDailyMetric(makeDailyMetric("2024-01-15"))
        val afterInsert = dao.observeAllDailyMetrics().first()
        assertEquals(1, afterInsert.size)
        assertEquals("2024-01-15", afterInsert[0].date)
    }

    // --- Bulk insert test ---

    @Test
    fun bulkInsertDailyMetrics() = runTest {
        val metrics = (1..5).map { makeDailyMetric("2024-01-%02d".format(it)) }
        dao.upsertDailyMetrics(metrics)

        val all = dao.observeAllDailyMetrics().first()
        assertEquals(5, all.size)
    }

    // --- Helper factories ---

    private fun makeDailyMetric(date: String) = DailyMetricSummary(
        date = date,
        recoveryScore = 80.0,
        strainScore = 10.0,
        hrvRmssd = 40.0,
        restingHeartRate = 55.0,
        sleepPerformance = 85.0,
        sleepDurationMs = 28800000L,
        respiratoryRate = 16.0,
        spo2 = 98.0,
        skinTempC = 33.5,
        updatedAt = System.currentTimeMillis()
    )

    private fun makeSleepSession(
        id: String,
        startTimeMs: Long = 1000L,
        endTimeMs: Long = 29000L
    ) = SleepSession(
        id = id,
        startTimeMs = startTimeMs,
        endTimeMs = endTimeMs,
        sleepPerformance = 85.0,
        sleepConsistency = 70.0,
        sleepEfficiency = 90.0,
        totalDurationMs = endTimeMs - startTimeMs,
        remDurationMs = null,
        deepDurationMs = null,
        lightDurationMs = null,
        awakeDurationMs = null,
        sleepStagesJson = null,
        updatedAt = System.currentTimeMillis()
    )

    private fun makeActivitySession(
        id: String,
        startTimeMs: Long = 1000L,
        endTimeMs: Long = 5000L
    ) = ActivitySession(
        id = id,
        startTimeMs = startTimeMs,
        endTimeMs = endTimeMs,
        activityType = "running",
        strain = 10.0,
        avgHeartRate = 140,
        maxHeartRate = 170,
        calories = 300.0,
        durationMs = endTimeMs - startTimeMs,
        updatedAt = System.currentTimeMillis()
    )
}
