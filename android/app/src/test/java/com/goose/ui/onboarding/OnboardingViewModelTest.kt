package com.goose.ui.onboarding

import com.goose.data.OnboardingPreferences
import io.mockk.mockk
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import java.lang.reflect.Method

/**
 * Tests for OnboardingViewModel logic including step transitions, unit conversions,
 * profile validation, and enum values.
 *
 * OnboardingPreferences is mocked (relaxed) because it requires an Android Context
 * that is unavailable in JVM unit tests. The tested code paths (isProfileValid,
 * advanceStep with invalid profile, computeHeightMm, computeWeightGrams, enums)
 * never call preferences methods.
 */
class OnboardingViewModelTest {

    private lateinit var viewModel: OnboardingViewModel

    @BeforeEach
    fun setUp() {
        val fakePrefs = mockk<OnboardingPreferences>(relaxed = true)
        viewModel = OnboardingViewModel(fakePrefs)
    }

    // --- Initial state ---

    @Test
    fun `initial step is WELCOME`() {
        assertEquals(OnboardingStep.WELCOME, viewModel.currentStep.value)
    }

    @Test
    fun `initial firstName is empty`() {
        assertEquals("", viewModel.firstName.value)
    }

    @Test
    fun `initial gender is null`() {
        assertNull(viewModel.gender.value)
    }

    @Test
    fun `initial unitSystem is IMPERIAL`() {
        assertEquals(UnitSystem.IMPERIAL, viewModel.unitSystem.value)
    }

    // --- Step transitions ---

    @Test
    fun `advanceStep from WELCOME goes to PERMISSIONS`() {
        assertEquals(OnboardingStep.WELCOME, viewModel.currentStep.value)
        viewModel.advanceStep()
        assertEquals(OnboardingStep.PERMISSIONS, viewModel.currentStep.value)
    }

    @Test
    fun `advanceStep from PERMISSIONS goes to PROFILE`() {
        viewModel.advanceStep() // WELCOME -> PERMISSIONS
        viewModel.advanceStep() // PERMISSIONS -> PROFILE
        assertEquals(OnboardingStep.PROFILE, viewModel.currentStep.value)
    }

    @Test
    fun `advanceStep from PROFILE stays on PROFILE when profile is invalid`() {
        viewModel.advanceStep() // WELCOME -> PERMISSIONS
        viewModel.advanceStep() // PERMISSIONS -> PROFILE
        // Profile is invalid (all fields are empty/default)
        assertFalse(viewModel.isProfileValid)
        viewModel.advanceStep() // PROFILE -> PROFILE (invalid)
        assertEquals(OnboardingStep.PROFILE, viewModel.currentStep.value)
    }

    // --- Unit conversion: imperial height (feet + inches) to mm ---

    @Test
    fun `computeHeightMm imperial 5 feet 10 inches`() {
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("10")
        val heightMm = invokeComputeHeightMm()
        // (5 * 12 + 10) * 25.4 = 70 * 25.4 = 1778
        assertEquals(1778, heightMm)
    }

    @Test
    fun `computeHeightMm imperial 6 feet 0 inches`() {
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("6")
        viewModel.updateHeightInches("0")
        val heightMm = invokeComputeHeightMm()
        // (6 * 12 + 0) * 25.4 = 72 * 25.4 = 1828.8 -> 1828
        assertEquals(1828, heightMm)
    }

    @Test
    fun `computeHeightMm imperial with empty inputs returns 0`() {
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        val heightMm = invokeComputeHeightMm()
        assertEquals(0, heightMm)
    }

    // --- Unit conversion: metric height (cm) to mm ---

    @Test
    fun `computeHeightMm metric 175 cm`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        viewModel.updateHeightCm("175")
        val heightMm = invokeComputeHeightMm()
        // 175 * 10 = 1750
        assertEquals(1750, heightMm)
    }

    @Test
    fun `computeHeightMm metric 180_5 cm`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        viewModel.updateHeightCm("180.5")
        val heightMm = invokeComputeHeightMm()
        // 180.5 * 10 = 1805
        assertEquals(1805, heightMm)
    }

    @Test
    fun `computeHeightMm metric with empty input returns 0`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        val heightMm = invokeComputeHeightMm()
        assertEquals(0, heightMm)
    }

    // --- Unit conversion: imperial weight (lbs) to grams ---

    @Test
    fun `computeWeightGrams imperial 150 lbs`() {
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateWeightLbs("150")
        val weightGrams = invokeComputeWeightGrams()
        // 150 * 453.592 = 68038.8 -> 68038
        assertEquals(68038, weightGrams)
    }

    @Test
    fun `computeWeightGrams imperial with empty input returns 0`() {
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        val weightGrams = invokeComputeWeightGrams()
        assertEquals(0, weightGrams)
    }

    // --- Unit conversion: metric weight (kg) to grams ---

    @Test
    fun `computeWeightGrams metric 70 kg`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        viewModel.updateWeightKg("70")
        val weightGrams = invokeComputeWeightGrams()
        // 70 * 1000 = 70000
        assertEquals(70000, weightGrams)
    }

    @Test
    fun `computeWeightGrams metric 82_5 kg`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        viewModel.updateWeightKg("82.5")
        val weightGrams = invokeComputeWeightGrams()
        // 82.5 * 1000 = 82500
        assertEquals(82500, weightGrams)
    }

    @Test
    fun `computeWeightGrams metric with empty input returns 0`() {
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        val weightGrams = invokeComputeWeightGrams()
        assertEquals(0, weightGrams)
    }

    // --- isProfileValid ---

    @Test
    fun `isProfileValid with valid imperial profile data`() {
        viewModel.updateFirstName("Alice")
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        viewModel.updateWeightLbs("135")
        assertTrue(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid with valid metric profile data`() {
        viewModel.updateFirstName("Bob")
        viewModel.updateDateOfBirth("1985-03-20")
        viewModel.updateGender(Gender.MALE)
        viewModel.updateUnitSystem(UnitSystem.METRIC)
        viewModel.updateHeightCm("180")
        viewModel.updateWeightKg("80")
        assertTrue(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when firstName is missing`() {
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        viewModel.updateWeightLbs("135")
        assertFalse(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when dateOfBirth is missing`() {
        viewModel.updateFirstName("Alice")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        viewModel.updateWeightLbs("135")
        assertFalse(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when gender is missing`() {
        viewModel.updateFirstName("Alice")
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        viewModel.updateWeightLbs("135")
        assertFalse(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when height is missing`() {
        viewModel.updateFirstName("Alice")
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateWeightLbs("135")
        assertFalse(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when weight is missing`() {
        viewModel.updateFirstName("Alice")
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        assertFalse(viewModel.isProfileValid)
    }

    @Test
    fun `isProfileValid false when firstName is blank`() {
        viewModel.updateFirstName("   ")
        viewModel.updateDateOfBirth("1990-05-15")
        viewModel.updateGender(Gender.FEMALE)
        viewModel.updateUnitSystem(UnitSystem.IMPERIAL)
        viewModel.updateHeightFeet("5")
        viewModel.updateHeightInches("7")
        viewModel.updateWeightLbs("135")
        assertFalse(viewModel.isProfileValid)
    }

    // --- Gender enum ---

    @Test
    fun `Gender MALE has correct raw value`() {
        assertEquals("male", Gender.MALE.raw)
        assertEquals("Male", Gender.MALE.label)
    }

    @Test
    fun `Gender FEMALE has correct raw value`() {
        assertEquals("female", Gender.FEMALE.raw)
        assertEquals("Female", Gender.FEMALE.label)
    }

    @Test
    fun `Gender OTHER has correct raw value`() {
        assertEquals("other", Gender.OTHER.raw)
        assertEquals("Other", Gender.OTHER.label)
    }

    @Test
    fun `Gender enum has exactly three values`() {
        assertEquals(3, Gender.entries.size)
    }

    // --- OnboardingStep enum ---

    @Test
    fun `OnboardingStep has four values in expected order`() {
        val steps = OnboardingStep.entries
        assertEquals(4, steps.size)
        assertEquals(OnboardingStep.WELCOME, steps[0])
        assertEquals(OnboardingStep.PERMISSIONS, steps[1])
        assertEquals(OnboardingStep.PROFILE, steps[2])
        assertEquals(OnboardingStep.COMPLETE, steps[3])
    }

    // --- UnitSystem enum ---

    @Test
    fun `UnitSystem IMPERIAL has correct label`() {
        assertEquals("Imperial", UnitSystem.IMPERIAL.label)
    }

    @Test
    fun `UnitSystem METRIC has correct label`() {
        assertEquals("Metric", UnitSystem.METRIC.label)
    }

    @Test
    fun `UnitSystem enum has exactly two values`() {
        assertEquals(2, UnitSystem.entries.size)
    }

    // --- Helpers to invoke private methods via reflection ---

    private fun invokeComputeHeightMm(): Int {
        val method: Method = OnboardingViewModel::class.java.getDeclaredMethod("computeHeightMm")
        method.isAccessible = true
        return method.invoke(viewModel) as Int
    }

    private fun invokeComputeWeightGrams(): Int {
        val method: Method = OnboardingViewModel::class.java.getDeclaredMethod("computeWeightGrams")
        method.isAccessible = true
        return method.invoke(viewModel) as Int
    }
}
