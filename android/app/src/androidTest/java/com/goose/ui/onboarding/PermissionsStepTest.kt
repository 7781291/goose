package com.goose.ui.onboarding

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class PermissionsStepTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysPermissionsTitle() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Permissions").assertIsDisplayed()
    }

    @Test
    fun displaysPermissionsDescription() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText(
            "Goose needs a few permissions to work with your WHOOP strap."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysBluetoothPermissionCard() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Bluetooth").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Required to connect to your WHOOP 5.0 strap and receive biometric data."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysNotificationsPermissionCard() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            "Receive alerts for recovery scores, sleep insights, and capture status."
        ).assertIsDisplayed()
    }

    @Test
    fun displaysGrantPermissionButtons() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        // Both Bluetooth and Notifications cards should have "Grant Permission" buttons
        val grantButtons = composeTestRule.onAllNodesWithText("Grant Permission")
        grantButtons[0].assertIsDisplayed()
        grantButtons[1].assertIsDisplayed()
    }

    @Test
    fun displaysContinueButton() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Continue").assertIsDisplayed()
    }

    @Test
    fun continueButtonCallsOnContinue() {
        var clicked = false
        composeTestRule.setContent {
            GooseTheme { PermissionsStep(onContinue = { clicked = true }) }
        }
        composeTestRule.onNodeWithText("Continue").performClick()
        assert(clicked)
    }

    @Test
    fun displaysSettingsHint() {
        composeTestRule.setContent { GooseTheme { PermissionsStep(onContinue = {}) } }
        composeTestRule.onNodeWithText("Permissions can be changed later in Settings")
            .assertIsDisplayed()
    }
}
