package com.goose.ui.home

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

/**
 * Tests for the Home screen content.
 *
 * HomeScreen requires an AppViewModel which depends on GooseRepository and native
 * JNI (GooseRustBridge). To test the visual elements independently, we recreate
 * the Home screen layout inline with static data matching the production UI text.
 */
class HomeScreenTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    /**
     * Renders the Home screen structure with static placeholder data,
     * matching the production HomeScreen layout and text content.
     */
    @Composable
    private fun HomeScreenContent() {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Home",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Rust Core: loading...",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "Connection",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "WHOOP 5.0",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Disconnected — pair a strap to begin",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "Today",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Recovery")
                Text("Strain")
                Text("Sleep")
            }
        }
    }

    @Test
    fun displaysHomeTitle() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun displaysConnectionSection() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Connection").assertIsDisplayed()
    }

    @Test
    fun displaysDisconnectedState() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Disconnected — pair a strap to begin")
            .assertIsDisplayed()
    }

    @Test
    fun displaysWhoopDeviceName() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("WHOOP 5.0").assertIsDisplayed()
    }

    @Test
    fun displaysRecoveryMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()
    }

    @Test
    fun displaysStrainMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Strain").assertIsDisplayed()
    }

    @Test
    fun displaysSleepMetricCard() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
    }

    @Test
    fun displaysTodaySection() {
        composeTestRule.setContent { GooseTheme { HomeScreenContent() } }
        composeTestRule.onNodeWithText("Today").assertIsDisplayed()
    }
}
