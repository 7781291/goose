package com.goose.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

/**
 * Tests for the Home screen content using the production [HomeScreenContent] composable.
 *
 * HomeScreenContent is a stateless composable extracted from HomeScreen so it can be
 * tested without AppViewModel or JNI dependencies.
 */
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysHomeTitle() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun displaysLoadingWhenRustVersionIsNull() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Rust Core: loading...").assertIsDisplayed()
    }

    @Test
    fun displaysRustVersionWhenProvided() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = "1.2.3") } }
        composeTestRule.onNodeWithText("Rust Core: 1.2.3").assertIsDisplayed()
    }

    @Test
    fun displaysConnectionSection() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Connection").assertIsDisplayed()
    }

    @Test
    fun displaysDisconnectedState() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Disconnected — pair a strap to begin")
            .assertIsDisplayed()
    }

    @Test
    fun displaysWhoopDeviceName() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("WHOOP 5.0").assertIsDisplayed()
    }

    @Test
    fun displaysRecoveryMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()
    }

    @Test
    fun displaysStrainMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Strain").assertIsDisplayed()
    }

    @Test
    fun displaysSleepMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
    }

    @Test
    fun displaysTodaySection() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
    }

    @Test
    fun displaysVitalsSection() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("Vitals").assertIsDisplayed()
    }

    @Test
    fun displaysNoDataYetMessage() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent(rustVersion = null) } }
        composeTestRule.onNodeWithText("No data yet").assertIsDisplayed()
    }
}
