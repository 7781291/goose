package com.goose.ui.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.goose.data.OnboardingPreferences
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class ProfileStepTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private fun createViewModel(): OnboardingViewModel {
        val context = composeTestRule.activity.applicationContext
        val preferences = OnboardingPreferences(context)
        return OnboardingViewModel(preferences)
    }

    @Test
    fun displaysProfileTitle() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Your Profile").assertIsDisplayed()
    }

    @Test
    fun displaysPrivacyNotice() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText(
            "This information is used to calculate your health metrics. All data stays on your device."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysFirstNameField() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("First Name").assertIsDisplayed()
    }

    @Test
    fun displaysDateOfBirthField() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Date of Birth (YYYY-MM-DD)").assertIsDisplayed()
    }

    @Test
    fun displaysGenderLabel() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Gender").assertIsDisplayed()
    }

    @Test
    fun displaysMaleGenderChip() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Male").assertIsDisplayed()
    }

    @Test
    fun displaysFemaleGenderChip() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Female").assertIsDisplayed()
    }

    @Test
    fun displaysOtherGenderChip() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Other").assertIsDisplayed()
    }

    @Test
    fun displaysUnitSystemLabel() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Unit System").assertIsDisplayed()
    }

    @Test
    fun displaysImperialChip() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Imperial").assertIsDisplayed()
    }

    @Test
    fun displaysMetricChip() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Metric").assertIsDisplayed()
    }

    @Test
    fun displaysImperialHeightFieldsByDefault() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        // Default is Imperial, so Feet and Inches fields should be shown
        composeTestRule.onNodeWithText("Feet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Inches").assertIsDisplayed()
    }

    @Test
    fun displaysImperialWeightFieldByDefault() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        // Default is Imperial, so Weight (lbs) should be shown
        composeTestRule.onNodeWithText("Weight (lbs)").assertIsDisplayed()
    }

    @Test
    fun switchingToMetricShowsCmAndKgFields() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        // Click Metric chip to switch unit system
        composeTestRule.onNodeWithText("Metric").performClick()
        composeTestRule.onNodeWithText("Height (cm)").assertIsDisplayed()
        composeTestRule.onNodeWithText("Weight (kg)").assertIsDisplayed()
    }

    @Test
    fun displaysContinueButton() {
        val viewModel = createViewModel()
        composeTestRule.setContent { GooseTheme { ProfileStep(viewModel = viewModel) } }
        composeTestRule.onNodeWithText("Continue").assertIsDisplayed()
    }
}
