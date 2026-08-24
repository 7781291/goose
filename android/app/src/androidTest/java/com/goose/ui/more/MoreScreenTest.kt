package com.goose.ui.more

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

class MoreScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    @Test
    fun displaysMoreTitle() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        composeTestRule.onNodeWithText("More").assertIsDisplayed()
    }

    @Test
    fun displaysProfileSection() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        composeTestRule.onNodeWithText("Profile").assertIsDisplayed()
    }

    @Test
    fun displaysSettingsSection() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun displaysDebugSection() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        composeTestRule.onNodeWithText("Debug").assertIsDisplayed()
    }

    @Test
    fun displaysExportSection() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        composeTestRule.onNodeWithText("Export").assertIsDisplayed()
    }

    @Test
    fun displaysComingSoonPlaceholder() {
        composeTestRule.setContent { GooseTheme { MoreScreen() } }
        // Each section card shows "Coming soon" — verify at least one is displayed
        composeTestRule.onAllNodesWithText("Coming soon")[0].assertIsDisplayed()
    }
}
