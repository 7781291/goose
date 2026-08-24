package com.goose.ui.health

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class HealthScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysHealthTitle() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Health").assertIsDisplayed()
    }

    @Test
    fun displaysRecoverySection() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()
    }

    @Test
    fun displaysSleepSection() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
    }

    @Test
    fun displaysStrainSection() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Strain").assertIsDisplayed()
    }

    @Test
    fun displaysStressSection() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Stress").assertIsDisplayed()
    }

    @Test
    fun displaysCardioSection() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        composeTestRule.onNodeWithText("Cardio").assertIsDisplayed()
    }

    @Test
    fun displaysNoDataPlaceholder() {
        composeTestRule.setContent { GooseTheme { HealthScreen() } }
        // Each section card shows "No data yet" — verify at least one is displayed
        composeTestRule.onAllNodesWithText("No data yet")[0].assertIsDisplayed()
    }
}
