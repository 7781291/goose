package com.goose.ui.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class WelcomeStepTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysAppTitle() {
        composeTestRule.setContent { GooseTheme { WelcomeStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Goose").assertIsDisplayed()
    }

    @Test
    fun displaysSubtitle() {
        composeTestRule.setContent { GooseTheme { WelcomeStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Your WHOOP 5.0 Companion").assertIsDisplayed()
    }

    @Test
    fun displaysDescriptionText() {
        composeTestRule.setContent { GooseTheme { WelcomeStep(onContinue = {}) } }
        composeTestRule.onNodeWithText(
            "Connect to your WHOOP strap, track recovery, strain, sleep, and more — all on your Android device."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysGetStartedButton() {
        composeTestRule.setContent { GooseTheme { WelcomeStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Get Started").assertIsDisplayed()
    }

    @Test
    fun getStartedButtonCallsOnContinue() {
        var clicked = false
        composeTestRule.setContent {
            GooseTheme { WelcomeStep(onContinue = { clicked = true }) }
        }
        composeTestRule.onNodeWithText("Get Started").performClick()
        assert(clicked)
    }
}
