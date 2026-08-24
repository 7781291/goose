package com.goose

import android.app.Application
import com.goose.data.GooseDatabase
import com.goose.data.GooseRepository
import com.goose.data.OnboardingPreferences

class GooseApplication : Application() {
    lateinit var database: GooseDatabase
        private set
    lateinit var repository: GooseRepository
        private set
    lateinit var onboardingPreferences: OnboardingPreferences
        private set

    override fun onCreate() {
        super.onCreate()
        database = GooseDatabase.getInstance(this)
        repository = GooseRepository(database.gooseDao())
        onboardingPreferences = OnboardingPreferences(this)
    }
}
