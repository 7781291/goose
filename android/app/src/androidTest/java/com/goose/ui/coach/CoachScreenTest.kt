package com.goose.ui.coach

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class CoachScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysCoachTitle() {
        composeTestRule.setContent { GooseTheme { CoachScreen() } }
        composeTestRule.onNodeWithText("Coach").assertIsDisplayed()
    }

    @Test
    fun displaysAiHealthCoachText() {
        composeTestRule.setContent { GooseTheme { CoachScreen() } }
        composeTestRule.onNodeWithText("AI Health Coach").assertIsDisplayed()
    }

    @Test
    fun displaysHealthDataPrompt() {
        composeTestRule.setContent { GooseTheme { CoachScreen() } }
        composeTestRule.onNodeWithText("Ask questions about your health data")
            .assertIsDisplayed()
    }

    @Test
    fun displaysBringYourOwnApiKeyText() {
        composeTestRule.setContent { GooseTheme { CoachScreen() } }
        composeTestRule.onNodeWithText("Bring your own API key to get started")
            .assertIsDisplayed()
    }
}
