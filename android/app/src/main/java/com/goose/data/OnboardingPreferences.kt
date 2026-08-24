package com.goose.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.onboardingDataStore: DataStore<Preferences> by preferencesDataStore(name = "onboarding_preferences")

data class OnboardingProfileSnapshot(
    val firstName: String = "",
    val dateOfBirthString: String = "",
    val unitSystemRaw: String = "imperial",
    val heightInput: String = "",
    val heightFeetInput: String = "",
    val heightInchesInput: String = "",
    val weightInput: String = "",
    val genderRaw: String = "",
    val heightMm: Int = 0,
    val weightGrams: Int = 0,
    val createdAtUnixMs: Long = 0L,
    val timezoneID: String = ""
) {
    val hasRequiredDetails: Boolean
        get() = firstName.trim().isNotEmpty()
            && dateOfBirthString.isNotEmpty()
            && genderRaw.isNotEmpty()
            && heightMm > 0
            && weightGrams > 0
}

class OnboardingPreferences(private val context: Context) {

    private object Keys {
        val ONBOARDING_COMPLETE = booleanPreferencesKey("goose.onboardingComplete")
        val ONBOARDING_REDO_REQUESTED = booleanPreferencesKey("goose.onboardingRedoRequested")
        val FIRST_NAME = stringPreferencesKey("goose.profile.firstName")
        val DATE_OF_BIRTH = stringPreferencesKey("goose.profile.dateOfBirth")
        val UNIT_SYSTEM = stringPreferencesKey("goose.profile.unitSystem")
        val HEIGHT_INPUT = stringPreferencesKey("goose.profile.heightInput")
        val HEIGHT_FEET_INPUT = stringPreferencesKey("goose.profile.heightFeetInput")
        val HEIGHT_INCHES_INPUT = stringPreferencesKey("goose.profile.heightInchesInput")
        val WEIGHT_INPUT = stringPreferencesKey("goose.profile.weightInput")
        val GENDER = stringPreferencesKey("goose.profile.gender")
        val HEIGHT_MM = intPreferencesKey("goose.profile.heightMm")
        val WEIGHT_GRAMS = intPreferencesKey("goose.profile.weightGrams")
        val CREATED_AT_UNIX_MS = longPreferencesKey("goose.profile.createdAtUnixMs")
        val TIMEZONE_ID = stringPreferencesKey("goose.profile.timezoneID")
        val HEALTH_PERMISSION_HANDLED = booleanPreferencesKey("goose.permissions.healthHandled")
        val LOCATION_PERMISSION_HANDLED = booleanPreferencesKey("goose.permissions.locationHandled")
        val NOTIFICATION_PERMISSION_HANDLED = booleanPreferencesKey("goose.permissions.notificationHandled")
        val BLE_PERMISSION_HANDLED = booleanPreferencesKey("goose.permissions.bleHandled")
    }

    val isOnboardingComplete: Flow<Boolean> = context.onboardingDataStore.data
        .map { prefs -> prefs[Keys.ONBOARDING_COMPLETE] ?: false }

    val isOnboardingRedoRequested: Flow<Boolean> = context.onboardingDataStore.data
        .map { prefs -> prefs[Keys.ONBOARDING_REDO_REQUESTED] ?: false }

    val profile: Flow<OnboardingProfileSnapshot> = context.onboardingDataStore.data
        .map { prefs ->
            OnboardingProfileSnapshot(
                firstName = prefs[Keys.FIRST_NAME] ?: "",
                dateOfBirthString = prefs[Keys.DATE_OF_BIRTH] ?: "",
                unitSystemRaw = prefs[Keys.UNIT_SYSTEM] ?: "imperial",
                heightInput = prefs[Keys.HEIGHT_INPUT] ?: "",
                heightFeetInput = prefs[Keys.HEIGHT_FEET_INPUT] ?: "",
                heightInchesInput = prefs[Keys.HEIGHT_INCHES_INPUT] ?: "",
                weightInput = prefs[Keys.WEIGHT_INPUT] ?: "",
                genderRaw = prefs[Keys.GENDER] ?: "",
                heightMm = prefs[Keys.HEIGHT_MM] ?: 0,
                weightGrams = prefs[Keys.WEIGHT_GRAMS] ?: 0,
                createdAtUnixMs = prefs[Keys.CREATED_AT_UNIX_MS] ?: 0L,
                timezoneID = prefs[Keys.TIMEZONE_ID] ?: ""
            )
        }

    suspend fun saveProfile(snapshot: OnboardingProfileSnapshot) {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.FIRST_NAME] = snapshot.firstName
            prefs[Keys.DATE_OF_BIRTH] = snapshot.dateOfBirthString
            prefs[Keys.UNIT_SYSTEM] = snapshot.unitSystemRaw
            prefs[Keys.HEIGHT_INPUT] = snapshot.heightInput
            prefs[Keys.HEIGHT_FEET_INPUT] = snapshot.heightFeetInput
            prefs[Keys.HEIGHT_INCHES_INPUT] = snapshot.heightInchesInput
            prefs[Keys.WEIGHT_INPUT] = snapshot.weightInput
            prefs[Keys.GENDER] = snapshot.genderRaw
            prefs[Keys.HEIGHT_MM] = snapshot.heightMm
            prefs[Keys.WEIGHT_GRAMS] = snapshot.weightGrams
            prefs[Keys.CREATED_AT_UNIX_MS] = snapshot.createdAtUnixMs
            prefs[Keys.TIMEZONE_ID] = snapshot.timezoneID
        }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETE] = complete
            if (complete) {
                prefs[Keys.ONBOARDING_REDO_REQUESTED] = false
            }
        }
    }

    suspend fun requestOnboardingRedo() {
        context.onboardingDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_COMPLETE] = false
            prefs[Keys.ONBOARDING_REDO_REQUESTED] = true
        }
    }

    suspend fun setPermissionHandled(permission: String, handled: Boolean) {
        context.onboardingDataStore.edit { prefs ->
            when (permission) {
                "health" -> prefs[Keys.HEALTH_PERMISSION_HANDLED] = handled
                "location" -> prefs[Keys.LOCATION_PERMISSION_HANDLED] = handled
                "notification" -> prefs[Keys.NOTIFICATION_PERMISSION_HANDLED] = handled
                "ble" -> prefs[Keys.BLE_PERMISSION_HANDLED] = handled
            }
        }
    }

    fun isPermissionHandled(permission: String): Flow<Boolean> = context.onboardingDataStore.data
        .map { prefs ->
            when (permission) {
                "health" -> prefs[Keys.HEALTH_PERMISSION_HANDLED] ?: false
                "location" -> prefs[Keys.LOCATION_PERMISSION_HANDLED] ?: false
                "notification" -> prefs[Keys.NOTIFICATION_PERMISSION_HANDLED] ?: false
                "ble" -> prefs[Keys.BLE_PERMISSION_HANDLED] ?: false
                else -> false
            }
        }
}
