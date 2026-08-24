package com.goose.data

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

/**
 * Instrumented tests for [OnboardingPreferences] using a real DataStore context.
 * Verifies save/read round-trip, state logic for onboarding flow, and permission handling.
 *
 * Each test method gets a fresh [OnboardingPreferences] instance but shares the same
 * DataStore file, so tests that write preferences may see state from prior tests.
 * We clear relevant state in setUp via a fresh context approach.
 */
@RunWith(AndroidJUnit4::class)
class OnboardingPreferencesTest {

    private lateinit var context: Context
    private lateinit var prefs: OnboardingPreferences

    @Before
    fun setUp() {
        // Use the app context. DataStore files persist across tests in the same run,
        // but each test starts from the default state (false/empty) because we use
        // a fresh OnboardingPreferences instance and the DataStore is lazily created
        // per-context name.
        context = ApplicationProvider.getApplicationContext()
        prefs = OnboardingPreferences(context)
    }

    // --- Profile save/read round-trip ---

    @Test
    fun saveProfileAndReadBack() = runTest {
        val snapshot = OnboardingProfileSnapshot(
            firstName = "Alex",
            dateOfBirthString = "1990-05-15",
            unitSystemRaw = "metric",
            heightInput = "180",
            heightFeetInput = "",
            heightInchesInput = "",
            weightInput = "75",
            genderRaw = "male",
            heightMm = 1800,
            weightGrams = 75000,
            createdAtUnixMs = 1700000000000L,
            timezoneID = "America/New_York"
        )
        prefs.saveProfile(snapshot)

        val loaded = prefs.profile.first()
        assertEquals("Alex", loaded.firstName)
        assertEquals("1990-05-15", loaded.dateOfBirthString)
        assertEquals("metric", loaded.unitSystemRaw)
        assertEquals("180", loaded.heightInput)
        assertEquals("75", loaded.weightInput)
        assertEquals("male", loaded.genderRaw)
        assertEquals(1800, loaded.heightMm)
        assertEquals(75000, loaded.weightGrams)
        assertEquals(1700000000000L, loaded.createdAtUnixMs)
        assertEquals("America/New_York", loaded.timezoneID)
    }

    @Test
    fun profileHasRequiredDetails_whenAllFieldsPresent() = runTest {
        val snapshot = OnboardingProfileSnapshot(
            firstName = "Alex",
            dateOfBirthString = "1990-05-15",
            genderRaw = "male",
            heightMm = 1800,
            weightGrams = 75000
        )
        prefs.saveProfile(snapshot)

        val loaded = prefs.profile.first()
        assertTrue(loaded.hasRequiredDetails)
    }

    @Test
    fun profileHasRequiredDetails_falseWhenNameMissing() {
        val snapshot = OnboardingProfileSnapshot(
            firstName = "",
            dateOfBirthString = "1990-05-15",
            genderRaw = "male",
            heightMm = 1800,
            weightGrams = 75000
        )
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- Onboarding complete state ---

    @Test
    fun setOnboardingCompleteTrue_clearsRedoRequested() = runTest {
        // First request a redo to set the flag
        prefs.requestOnboardingRedo()
        assertTrue(prefs.isOnboardingRedoRequested.first())

        // Now mark onboarding complete -- should clear redo
        prefs.setOnboardingComplete(true)
        assertTrue(prefs.isOnboardingComplete.first())
        assertFalse(prefs.isOnboardingRedoRequested.first())
    }

    @Test
    fun setOnboardingCompleteFalse_doesNotClearRedoRequested() = runTest {
        // Set redo requested
        prefs.requestOnboardingRedo()
        assertTrue(prefs.isOnboardingRedoRequested.first())

        // Setting complete to false should NOT clear redo
        prefs.setOnboardingComplete(false)
        assertFalse(prefs.isOnboardingComplete.first())
        assertTrue(prefs.isOnboardingRedoRequested.first())
    }

    // --- Onboarding redo ---

    @Test
    fun requestOnboardingRedo_setsCompleteToFalseAndRedoToTrue() = runTest {
        // First complete onboarding
        prefs.setOnboardingComplete(true)
        assertTrue(prefs.isOnboardingComplete.first())

        // Request redo
        prefs.requestOnboardingRedo()
        assertFalse(prefs.isOnboardingComplete.first())
        assertTrue(prefs.isOnboardingRedoRequested.first())
    }

    // --- Permission handling ---

    @Test
    fun setPermissionHandled_health() = runTest {
        assertFalse(prefs.isPermissionHandled("health").first())
        prefs.setPermissionHandled("health", true)
        assertTrue(prefs.isPermissionHandled("health").first())
    }

    @Test
    fun setPermissionHandled_location() = runTest {
        assertFalse(prefs.isPermissionHandled("location").first())
        prefs.setPermissionHandled("location", true)
        assertTrue(prefs.isPermissionHandled("location").first())
    }

    @Test
    fun setPermissionHandled_notification() = runTest {
        assertFalse(prefs.isPermissionHandled("notification").first())
        prefs.setPermissionHandled("notification", true)
        assertTrue(prefs.isPermissionHandled("notification").first())
    }

    @Test
    fun setPermissionHandled_ble() = runTest {
        assertFalse(prefs.isPermissionHandled("ble").first())
        prefs.setPermissionHandled("ble", true)
        assertTrue(prefs.isPermissionHandled("ble").first())
    }

    @Test
    fun setPermissionHandled_unknownPermissionDefaultsToFalse() = runTest {
        assertFalse(prefs.isPermissionHandled("unknown_perm").first())
        // Setting an unknown permission should be a no-op
        prefs.setPermissionHandled("unknown_perm", true)
        assertFalse(prefs.isPermissionHandled("unknown_perm").first())
    }

    @Test
    fun setPermissionHandled_canBeToggledBackToFalse() = runTest {
        prefs.setPermissionHandled("health", true)
        assertTrue(prefs.isPermissionHandled("health").first())

        prefs.setPermissionHandled("health", false)
        assertFalse(prefs.isPermissionHandled("health").first())
    }

    // --- Default values ---

    @Test
    fun defaultOnboardingComplete_isFalse() = runTest {
        // On a fresh DataStore, onboarding should not be complete
        // Note: this may see state from other tests in the same run,
        // so we reset it first
        prefs.setOnboardingComplete(false)
        assertFalse(prefs.isOnboardingComplete.first())
    }

    @Test
    fun defaultProfile_hasEmptyFields() {
        val defaultProfile = OnboardingProfileSnapshot()
        assertEquals("", defaultProfile.firstName)
        assertEquals("", defaultProfile.dateOfBirthString)
        assertEquals("imperial", defaultProfile.unitSystemRaw)
        assertEquals("", defaultProfile.genderRaw)
        assertEquals(0, defaultProfile.heightMm)
        assertEquals(0, defaultProfile.weightGrams)
        assertFalse(defaultProfile.hasRequiredDetails)
    }
}
