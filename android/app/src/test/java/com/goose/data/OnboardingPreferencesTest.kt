package com.goose.data

import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*

class OnboardingPreferencesTest {

    private fun validSnapshot() = OnboardingProfileSnapshot(
        firstName = "Alice",
        dateOfBirthString = "1990-05-15",
        unitSystemRaw = "imperial",
        heightInput = "",
        heightFeetInput = "5",
        heightInchesInput = "7",
        weightInput = "150",
        genderRaw = "female",
        heightMm = 1700,
        weightGrams = 68000,
        createdAtUnixMs = 1700000000000L,
        timezoneID = "America/New_York"
    )

    // --- hasRequiredDetails: true cases ---

    @Test
    fun `hasRequiredDetails returns true when all required fields are set`() {
        val snapshot = validSnapshot()
        assertTrue(snapshot.hasRequiredDetails)
    }

    @Test
    fun `hasRequiredDetails returns true with minimal valid data`() {
        val snapshot = OnboardingProfileSnapshot(
            firstName = "A",
            dateOfBirthString = "2000-01-01",
            genderRaw = "male",
            heightMm = 1,
            weightGrams = 1
        )
        assertTrue(snapshot.hasRequiredDetails)
    }

    // --- hasRequiredDetails: false when firstName is empty or blank ---

    @Test
    fun `hasRequiredDetails returns false when firstName is empty`() {
        val snapshot = validSnapshot().copy(firstName = "")
        assertFalse(snapshot.hasRequiredDetails)
    }

    @Test
    fun `hasRequiredDetails returns false when firstName is blank`() {
        val snapshot = validSnapshot().copy(firstName = "   ")
        assertFalse(snapshot.hasRequiredDetails)
    }

    @Test
    fun `hasRequiredDetails returns false when firstName is whitespace only`() {
        val snapshot = validSnapshot().copy(firstName = "\t\n ")
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- hasRequiredDetails: false when dateOfBirth is empty ---

    @Test
    fun `hasRequiredDetails returns false when dateOfBirthString is empty`() {
        val snapshot = validSnapshot().copy(dateOfBirthString = "")
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- hasRequiredDetails: false when gender is empty ---

    @Test
    fun `hasRequiredDetails returns false when genderRaw is empty`() {
        val snapshot = validSnapshot().copy(genderRaw = "")
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- hasRequiredDetails: false when heightMm is 0 ---

    @Test
    fun `hasRequiredDetails returns false when heightMm is 0`() {
        val snapshot = validSnapshot().copy(heightMm = 0)
        assertFalse(snapshot.hasRequiredDetails)
    }

    @Test
    fun `hasRequiredDetails returns false when heightMm is negative`() {
        val snapshot = validSnapshot().copy(heightMm = -1)
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- hasRequiredDetails: false when weightGrams is 0 ---

    @Test
    fun `hasRequiredDetails returns false when weightGrams is 0`() {
        val snapshot = validSnapshot().copy(weightGrams = 0)
        assertFalse(snapshot.hasRequiredDetails)
    }

    @Test
    fun `hasRequiredDetails returns false when weightGrams is negative`() {
        val snapshot = validSnapshot().copy(weightGrams = -1)
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- Default values ---

    @Test
    fun `default snapshot has empty firstName`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals("", snapshot.firstName)
    }

    @Test
    fun `default snapshot has empty dateOfBirthString`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals("", snapshot.dateOfBirthString)
    }

    @Test
    fun `default snapshot has imperial unit system`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals("imperial", snapshot.unitSystemRaw)
    }

    @Test
    fun `default snapshot has zero heightMm and weightGrams`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals(0, snapshot.heightMm)
        assertEquals(0, snapshot.weightGrams)
    }

    @Test
    fun `default snapshot has zero createdAtUnixMs`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals(0L, snapshot.createdAtUnixMs)
    }

    @Test
    fun `default snapshot has empty timezoneID`() {
        val snapshot = OnboardingProfileSnapshot()
        assertEquals("", snapshot.timezoneID)
    }

    @Test
    fun `default snapshot hasRequiredDetails is false`() {
        val snapshot = OnboardingProfileSnapshot()
        assertFalse(snapshot.hasRequiredDetails)
    }

    // --- Data class features ---

    @Test
    fun `snapshot equality works`() {
        val a = validSnapshot()
        val b = validSnapshot()
        assertEquals(a, b)
    }

    @Test
    fun `snapshot copy preserves unmodified fields`() {
        val original = validSnapshot()
        val copied = original.copy(firstName = "Bob")
        assertEquals("Bob", copied.firstName)
        assertEquals(original.dateOfBirthString, copied.dateOfBirthString)
        assertEquals(original.heightMm, copied.heightMm)
        assertEquals(original.weightGrams, copied.weightGrams)
    }
}
