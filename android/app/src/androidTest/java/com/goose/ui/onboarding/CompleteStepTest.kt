package com.goose.ui.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class CompleteStepTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysAllSetMessage() {
        composeTestRule.setContent { GooseTheme { CompleteStep(onFinish = {}) } }
        composeTestRule.onNodeWithText("You're All Set!").assertIsDisplayed()
    }

    @Test
    fun displaysCompletionDescription() {
        composeTestRule.setContent { GooseTheme { CompleteStep(onFinish = {}) } }
        composeTestRule.onNodeWithText(
            "Your profile is saved. Pair your WHOOP 5.0 strap to start tracking your health metrics."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysEnterGooseButton() {
        composeTestRule.setContent { GooseTheme { CompleteStep(onFinish = {}) } }
        composeTestRule.onNodeWithText("Enter Goose").assertIsDisplayed()
    }

    @Test
    fun enterGooseButtonCallsOnFinish() {
        var clicked = false
        composeTestRule.setContent {
            GooseTheme { CompleteStep(onFinish = { clicked = true }) }
        }
        composeTestRule.onNodeWithText("Enter Goose").performClick()
        assert(clicked)
    }
}
