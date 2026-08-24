package com.goose.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        DailyMetricSummary::class,
        SleepSession::class,
        HeartRateSample::class,
        ActivitySession::class
    ],
    version = 1,
    exportSchema = false
)
abstract class GooseDatabase : RoomDatabase() {
    abstract fun gooseDao(): GooseDao

    companion object {
        @Volatile
        private var INSTANCE: GooseDatabase? = null

        fun getInstance(context: Context): GooseDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GooseDatabase::class.java,
                    "goose-cache.db"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
