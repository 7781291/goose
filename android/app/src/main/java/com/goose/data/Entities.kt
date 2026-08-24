package com.goose.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "daily_metric_summary")
data class DailyMetricSummary(
    @PrimaryKey val date: String,  // ISO date "2024-01-15"
    val recoveryScore: Double?,
    val strainScore: Double?,
    val hrvRmssd: Double?,
    val restingHeartRate: Double?,
    val sleepPerformance: Double?,
    val sleepDurationMs: Long?,
    val respiratoryRate: Double?,
    val spo2: Double?,
    val skinTempC: Double?,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "sleep_session")
data class SleepSession(
    @PrimaryKey val id: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val sleepPerformance: Double?,
    val sleepConsistency: Double?,
    val sleepEfficiency: Double?,
    val totalDurationMs: Long,
    val remDurationMs: Long?,
    val deepDurationMs: Long?,
    val lightDurationMs: Long?,
    val awakeDurationMs: Long?,
    val sleepStagesJson: String?,  // JSON array of stage transitions
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "heart_rate_sample")
data class HeartRateSample(
    @PrimaryKey val timestampMs: Long,
    val bpm: Int,
    val source: String  // "live" or "historical"
)

@Entity(tableName = "activity_session")
data class ActivitySession(
    @PrimaryKey val id: String,
    val startTimeMs: Long,
    val endTimeMs: Long,
    val activityType: String,
    val strain: Double?,
    val avgHeartRate: Int?,
    val maxHeartRate: Int?,
    val calories: Double?,
    val durationMs: Long,
    val updatedAt: Long = System.currentTimeMillis()
)
