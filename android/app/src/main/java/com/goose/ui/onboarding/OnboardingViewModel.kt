package com.goose.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.goose.data.OnboardingPreferences
import com.goose.data.OnboardingProfileSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.TimeZone

enum class OnboardingStep {
    WELCOME,
    PERMISSIONS,
    PROFILE,
    COMPLETE
}

enum class UnitSystem(val label: String) {
    IMPERIAL("Imperial"),
    METRIC("Metric")
}

enum class Gender(val label: String, val raw: String) {
    MALE("Male", "male"),
    FEMALE("Female", "female"),
    OTHER("Other", "other")
}

class OnboardingViewModel(
    private val preferences: OnboardingPreferences
) : ViewModel() {

    private val _currentStep = MutableStateFlow(OnboardingStep.WELCOME)
    val currentStep: StateFlow<OnboardingStep> = _currentStep.asStateFlow()

    private val _firstName = MutableStateFlow("")
    val firstName: StateFlow<String> = _firstName.asStateFlow()

    private val _dateOfBirth = MutableStateFlow("")
    val dateOfBirth: StateFlow<String> = _dateOfBirth.asStateFlow()

    private val _unitSystem = MutableStateFlow(UnitSystem.IMPERIAL)
    val unitSystem: StateFlow<UnitSystem> = _unitSystem.asStateFlow()

    private val _heightFeet = MutableStateFlow("")
    val heightFeet: StateFlow<String> = _heightFeet.asStateFlow()

    private val _heightInches = MutableStateFlow("")
    val heightInches: StateFlow<String> = _heightInches.asStateFlow()

    private val _heightCm = MutableStateFlow("")
    val heightCm: StateFlow<String> = _heightCm.asStateFlow()

    private val _weightLbs = MutableStateFlow("")
    val weightLbs: StateFlow<String> = _weightLbs.asStateFlow()

    private val _weightKg = MutableStateFlow("")
    val weightKg: StateFlow<String> = _weightKg.asStateFlow()

    private val _gender = MutableStateFlow<Gender?>(null)
    val gender: StateFlow<Gender?> = _gender.asStateFlow()

    val isProfileValid: Boolean
        get() = _firstName.value.trim().isNotEmpty()
            && _dateOfBirth.value.isNotEmpty()
            && _gender.value != null
            && computeHeightMm() > 0
            && computeWeightGrams() > 0

    fun updateFirstName(value: String) { _firstName.value = value }
    fun updateDateOfBirth(value: String) { _dateOfBirth.value = value }
    fun updateUnitSystem(value: UnitSystem) { _unitSystem.value = value }
    fun updateHeightFeet(value: String) { _heightFeet.value = value }
    fun updateHeightInches(value: String) { _heightInches.value = value }
    fun updateHeightCm(value: String) { _heightCm.value = value }
    fun updateWeightLbs(value: String) { _weightLbs.value = value }
    fun updateWeightKg(value: String) { _weightKg.value = value }
    fun updateGender(value: Gender) { _gender.value = value }

    fun advanceStep() {
        _currentStep.value = when (_currentStep.value) {
            OnboardingStep.WELCOME -> OnboardingStep.PERMISSIONS
            OnboardingStep.PERMISSIONS -> OnboardingStep.PROFILE
            OnboardingStep.PROFILE -> {
                if (isProfileValid) {
                    saveProfile()
                    OnboardingStep.COMPLETE
                } else {
                    OnboardingStep.PROFILE
                }
            }
            OnboardingStep.COMPLETE -> OnboardingStep.COMPLETE
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            preferences.setOnboardingComplete(true)
        }
    }

    private fun saveProfile() {
        val heightMm = computeHeightMm()
        val weightGrams = computeWeightGrams()
        val snapshot = OnboardingProfileSnapshot(
            firstName = _firstName.value.trim(),
            dateOfBirthString = _dateOfBirth.value,
            unitSystemRaw = _unitSystem.value.name.lowercase(),
            heightInput = if (_unitSystem.value == UnitSystem.METRIC) _heightCm.value else "",
            heightFeetInput = _heightFeet.value,
            heightInchesInput = _heightInches.value,
            weightInput = if (_unitSystem.value == UnitSystem.METRIC) _weightKg.value else _weightLbs.value,
            genderRaw = _gender.value?.raw ?: "",
            heightMm = heightMm,
            weightGrams = weightGrams,
            createdAtUnixMs = System.currentTimeMillis(),
            timezoneID = TimeZone.getDefault().id
        )
        viewModelScope.launch {
            preferences.saveProfile(snapshot)
        }
    }

    private fun computeHeightMm(): Int {
        return if (_unitSystem.value == UnitSystem.METRIC) {
            val cm = _heightCm.value.toDoubleOrNull() ?: 0.0
            (cm * 10).toInt()
        } else {
            val feet = _heightFeet.value.toIntOrNull() ?: 0
            val inches = _heightInches.value.toDoubleOrNull() ?: 0.0
            ((feet * 12 + inches) * 25.4).toInt()
        }
    }

    private fun computeWeightGrams(): Int {
        return if (_unitSystem.value == UnitSystem.METRIC) {
            val kg = _weightKg.value.toDoubleOrNull() ?: 0.0
            (kg * 1000).toInt()
        } else {
            val lbs = _weightLbs.value.toDoubleOrNull() ?: 0.0
            (lbs * 453.592).toInt()
        }
    }
}
