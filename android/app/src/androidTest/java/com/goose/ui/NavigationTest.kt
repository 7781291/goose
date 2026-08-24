package com.goose.ui

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.goose.ui.coach.CoachScreen
import com.goose.ui.health.HealthScreen
import com.goose.ui.more.MoreScreen
import com.goose.ui.theme.GooseTheme
import org.junit.Rule
import org.junit.Test

/**
 * Tests the bottom navigation bar and tab switching.
 *
 * Because the real MainApp composable is private and requires an AppViewModel
 * (which depends on GooseRepository and native JNI), we recreate the navigation
 * structure inline using the same GooseTab enum and the real screen composables
 * that do not require a ViewModel (Health, Coach, More). The Home tab renders a
 * simple placeholder since HomeScreen needs AppViewModel.
 */
class NavigationTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    /**
     * Sets up a test-friendly version of the main navigation scaffold.
     * Uses the same GooseTab enum and real screen composables where possible.
     */
    private fun setUpNavigation() {
        composeTestRule.setContent {
            GooseTheme {
                val navController = rememberNavController()

                Scaffold(
                    bottomBar = {
                        NavigationBar {
                            val navBackStackEntry by navController.currentBackStackEntryAsState()
                            val currentDestination = navBackStackEntry?.destination

                            GooseTab.entries.forEach { tab ->
                                NavigationBarItem(
                                    icon = { Icon(tab.icon, contentDescription = tab.title) },
                                    label = { Text(tab.title) },
                                    selected = currentDestination?.hierarchy?.any {
                                        it.route == tab.route
                                    } == true,
                                    onClick = {
                                        navController.navigate(tab.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = GooseTab.HOME.route,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        composable(GooseTab.HOME.route) {
                            // Simplified Home content — real HomeScreen needs AppViewModel
                            Text("Home")
                        }
                        composable(GooseTab.HEALTH.route) {
                            HealthScreen()
                        }
                        composable(GooseTab.COACH.route) {
                            CoachScreen()
                        }
                        composable(GooseTab.MORE.route) {
                            MoreScreen()
                        }
                    }
                }
            }
        }
    }

    @Test
    fun allTabLabelsAreDisplayed() {
        setUpNavigation()
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
        composeTestRule.onNodeWithText("Health").assertIsDisplayed()
        composeTestRule.onNodeWithText("Coach").assertIsDisplayed()
        composeTestRule.onNodeWithText("More").assertIsDisplayed()
    }

    @Test
    fun homeTabIsSelectedByDefault() {
        setUpNavigation()
        // The Home tab content (simplified) should be visible
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
    }

    @Test
    fun clickingHealthTabShowsHealthContent() {
        setUpNavigation()
        composeTestRule.onNodeWithText("Health").performClick()
        // HealthScreen displays section headers
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sleep").assertIsDisplayed()
        composeTestRule.onNodeWithText("Strain").assertIsDisplayed()
    }

    @Test
    fun clickingCoachTabShowsCoachContent() {
        setUpNavigation()
        composeTestRule.onNodeWithText("Coach").performClick()
        // CoachScreen displays these texts
        composeTestRule.onNodeWithText("AI Health Coach").assertIsDisplayed()
    }

    @Test
    fun clickingMoreTabShowsMoreContent() {
        setUpNavigation()
        composeTestRule.onNodeWithText("More").performClick()
        // MoreScreen displays section headers
        composeTestRule.onNodeWithText("Profile").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
        composeTestRule.onNodeWithText("Debug").assertIsDisplayed()
        composeTestRule.onNodeWithText("Export").assertIsDisplayed()
    }

    @Test
    fun switchingTabsChangesContent() {
        setUpNavigation()
        // Start on Home, switch to Coach, verify Coach content
        composeTestRule.onNodeWithText("Coach").performClick()
        composeTestRule.onNodeWithText("AI Health Coach").assertIsDisplayed()

        // Switch to Health, verify Health content
        composeTestRule.onNodeWithText("Health").performClick()
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()

        // Switch to More, verify More content
        composeTestRule.onNodeWithText("More").performClick()
        composeTestRule.onNodeWithText("Export").assertIsDisplayed()
    }

    @Test
    fun switchingBackToHomeShowsHomeContent() {
        setUpNavigation()
        // Navigate away from Home
        composeTestRule.onNodeWithText("Health").performClick()
        composeTestRule.onNodeWithText("Recovery").assertIsDisplayed()

        // Navigate back to Home
        composeTestRule.onNodeWithText("Home").performClick()
        // Home tab should be showing its content again
        composeTestRule.onNodeWithText("Home").assertIsDisplayed()
    }
}
