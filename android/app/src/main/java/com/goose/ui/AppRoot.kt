package com.goose.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.goose.ui.home.HomeScreen
import com.goose.ui.health.HealthScreen
import com.goose.ui.coach.CoachScreen
import com.goose.ui.more.MoreScreen
import com.goose.ui.onboarding.OnboardingScreen

enum class GooseTab(
    val route: String,
    val title: String,
    val icon: ImageVector
) {
    HOME("home", "Home", Icons.Default.Home),
    HEALTH("health", "Health", Icons.Default.FavoriteBorder),
    COACH("coach", "Coach", Icons.Default.AutoAwesome),
    MORE("more", "More", Icons.Default.MoreHoriz)
}

@Composable
fun AppRoot(viewModel: AppViewModel) {
    val isOnboardingComplete by viewModel.isOnboardingComplete
        .collectAsStateWithLifecycle(initialValue = false)

    if (!isOnboardingComplete) {
        OnboardingScreen(onboardingPreferences = viewModel.onboardingPreferences)
    } else {
        MainApp(viewModel = viewModel)
    }
}

@Composable
private fun MainApp(viewModel: AppViewModel) {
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
                        selected = currentDestination?.hierarchy?.any { it.route == tab.route } == true,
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
                HomeScreen(viewModel = viewModel)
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
