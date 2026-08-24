package com.goose.data

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class EntitiesTest {

    // --- DailyMetricSummary tests ---

    @Test
    fun `DailyMetricSummary construction with all fields`() {
        val summary = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = 85.0,
            strainScore = 12.5,
            hrvRmssd = 45.0,
            restingHeartRate = 55.0,
            sleepPerformance = 92.0,
            sleepDurationMs = 28800000L,
            respiratoryRate = 16.0,
            spo2 = 98.5,
            skinTempC = 36.5,
            updatedAt = 1700000000000L
        )
        assertEquals("2024-01-15", summary.date)
        assertEquals(85.0, summary.recoveryScore)
        assertEquals(12.5, summary.strainScore)
        assertEquals(45.0, summary.hrvRmssd)
        assertEquals(55.0, summary.restingHeartRate)
        assertEquals(92.0, summary.sleepPerformance)
        assertEquals(28800000L, summary.sleepDurationMs)
        assertEquals(16.0, summary.respiratoryRate)
        assertEquals(98.5, summary.spo2)
        assertEquals(36.5, summary.skinTempC)
        assertEquals(1700000000000L, summary.updatedAt)
    }

    @Test
    fun `DailyMetricSummary nullable fields accept null`() {
        val summary = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = null,
            strainScore = null,
            hrvRmssd = null,
            restingHeartRate = null,
            sleepPerformance = null,
            sleepDurationMs = null,
            respiratoryRate = null,
            spo2 = null,
            skinTempC = null
        )
        assertNull(summary.recoveryScore)
        assertNull(summary.strainScore)
        assertNull(summary.hrvRmssd)
        assertNull(summary.restingHeartRate)
        assertNull(summary.sleepPerformance)
        assertNull(summary.sleepDurationMs)
        assertNull(summary.respiratoryRate)
        assertNull(summary.spo2)
        assertNull(summary.skinTempC)
    }

    @Test
    fun `DailyMetricSummary updatedAt defaults to current time`() {
        val before = System.currentTimeMillis()
        val summary = DailyMetricSummary(
            date = "2024-01-15",
            recoveryScore = null,
            strainScore = null,
            hrvRmssd = null,
            restingHeartRate = null,
            sleepPerformance = null,
            sleepDurationMs = null,
            respiratoryRate = null,
            spo2 = null,
            skinTempC = null
        )
        val after = System.currentTimeMillis()
        assertTrue(summary.updatedAt in before..after,
            "updatedAt should default to approximately current time")
    }

    // --- SleepSession tests ---

    @Test
    fun `SleepSession construction with all fields`() {
        val session = SleepSession(
            id = "sleep-123",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700028800000L,
            sleepPerformance = 88.0,
            sleepConsistency = 75.0,
            sleepEfficiency = 92.0,
            totalDurationMs = 28800000L,
            remDurationMs = 7200000L,
            deepDurationMs = 5400000L,
            lightDurationMs = 14400000L,
            awakeDurationMs = 1800000L,
            sleepStagesJson = """[{"stage":"deep","startMs":0}]""",
            updatedAt = 1700000000000L
        )
        assertEquals("sleep-123", session.id)
        assertEquals(1700000000000L, session.startTimeMs)
        assertEquals(1700028800000L, session.endTimeMs)
        assertEquals(88.0, session.sleepPerformance)
        assertEquals(75.0, session.sleepConsistency)
        assertEquals(92.0, session.sleepEfficiency)
        assertEquals(28800000L, session.totalDurationMs)
        assertEquals(7200000L, session.remDurationMs)
        assertEquals(5400000L, session.deepDurationMs)
        assertEquals(14400000L, session.lightDurationMs)
        assertEquals(1800000L, session.awakeDurationMs)
        assertEquals("""[{"stage":"deep","startMs":0}]""", session.sleepStagesJson)
    }

    @Test
    fun `SleepSession nullable fields accept null`() {
        val session = SleepSession(
            id = "sleep-456",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700028800000L,
            sleepPerformance = null,
            sleepConsistency = null,
            sleepEfficiency = null,
            totalDurationMs = 28800000L,
            remDurationMs = null,
            deepDurationMs = null,
            lightDurationMs = null,
            awakeDurationMs = null,
            sleepStagesJson = null
        )
        assertNull(session.sleepPerformance)
        assertNull(session.sleepConsistency)
        assertNull(session.sleepEfficiency)
        assertNull(session.remDurationMs)
        assertNull(session.deepDurationMs)
        assertNull(session.lightDurationMs)
        assertNull(session.awakeDurationMs)
        assertNull(session.sleepStagesJson)
    }

    @Test
    fun `SleepSession updatedAt defaults to current time`() {
        val before = System.currentTimeMillis()
        val session = SleepSession(
            id = "sleep-789",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700028800000L,
            sleepPerformance = null,
            sleepConsistency = null,
            sleepEfficiency = null,
            totalDurationMs = 28800000L,
            remDurationMs = null,
            deepDurationMs = null,
            lightDurationMs = null,
            awakeDurationMs = null,
            sleepStagesJson = null
        )
        val after = System.currentTimeMillis()
        assertTrue(session.updatedAt in before..after,
            "updatedAt should default to approximately current time")
    }

    // --- HeartRateSample tests ---

    @Test
    fun `HeartRateSample construction`() {
        val sample = HeartRateSample(
            timestampMs = 1700000000000L,
            bpm = 72,
            source = "live"
        )
        assertEquals(1700000000000L, sample.timestampMs)
        assertEquals(72, sample.bpm)
        assertEquals("live", sample.source)
    }

    @Test
    fun `HeartRateSample with historical source`() {
        val sample = HeartRateSample(
            timestampMs = 1700000000000L,
            bpm = 65,
            source = "historical"
        )
        assertEquals("historical", sample.source)
    }

    @Test
    fun `HeartRateSample data class equality`() {
        val a = HeartRateSample(1700000000000L, 72, "live")
        val b = HeartRateSample(1700000000000L, 72, "live")
        assertEquals(a, b)
    }

    // --- ActivitySession tests ---

    @Test
    fun `ActivitySession construction with all fields`() {
        val activity = ActivitySession(
            id = "activity-001",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700003600000L,
            activityType = "running",
            strain = 14.5,
            avgHeartRate = 145,
            maxHeartRate = 175,
            calories = 450.0,
            durationMs = 3600000L,
            updatedAt = 1700000000000L
        )
        assertEquals("activity-001", activity.id)
        assertEquals(1700000000000L, activity.startTimeMs)
        assertEquals(1700003600000L, activity.endTimeMs)
        assertEquals("running", activity.activityType)
        assertEquals(14.5, activity.strain)
        assertEquals(145, activity.avgHeartRate)
        assertEquals(175, activity.maxHeartRate)
        assertEquals(450.0, activity.calories)
        assertEquals(3600000L, activity.durationMs)
    }

    @Test
    fun `ActivitySession nullable fields accept null`() {
        val activity = ActivitySession(
            id = "activity-002",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700003600000L,
            activityType = "cycling",
            strain = null,
            avgHeartRate = null,
            maxHeartRate = null,
            calories = null,
            durationMs = 3600000L
        )
        assertNull(activity.strain)
        assertNull(activity.avgHeartRate)
        assertNull(activity.maxHeartRate)
        assertNull(activity.calories)
    }

    @Test
    fun `ActivitySession updatedAt defaults to current time`() {
        val before = System.currentTimeMillis()
        val activity = ActivitySession(
            id = "activity-003",
            startTimeMs = 1700000000000L,
            endTimeMs = 1700003600000L,
            activityType = "walking",
            strain = null,
            avgHeartRate = null,
            maxHeartRate = null,
            calories = null,
            durationMs = 3600000L
        )
        val after = System.currentTimeMillis()
        assertTrue(activity.updatedAt in before..after,
            "updatedAt should default to approximately current time")
    }
}
