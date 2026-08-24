package com.goose.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.goose.GooseApplication
import com.goose.bridge.GooseRustBridge
import com.goose.data.GooseRepository
import com.goose.data.OnboardingPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class AppViewModel(
    val repository: GooseRepository,
    val onboardingPreferences: OnboardingPreferences
) : ViewModel() {

    private val _rustCoreVersion = MutableStateFlow<String?>(null)
    val rustCoreVersion: StateFlow<String?> = _rustCoreVersion.asStateFlow()

    val isOnboardingComplete: Flow<Boolean> = onboardingPreferences.isOnboardingComplete

    init {
        loadRustCoreVersion()
    }

    private fun loadRustCoreVersion() {
        try {
            val versionJson = GooseRustBridge.version()
            _rustCoreVersion.value = versionJson.optString("version", "unknown")
        } catch (e: Exception) {
            _rustCoreVersion.value = "unavailable"
        }
    }

    class Factory(private val app: GooseApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return AppViewModel(
                repository = app.repository,
                onboardingPreferences = app.onboardingPreferences
            ) as T
        }
    }
}
