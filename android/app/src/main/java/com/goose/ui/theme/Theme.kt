package com.goose.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val GooseDarkColorScheme = darkColorScheme(
    primary = GoosePrimary,
    onPrimary = GooseOnPrimary,
    primaryContainer = GoosePrimaryVariant,
    secondary = GooseSecondary,
    onSecondary = GooseOnSecondary,
    secondaryContainer = GooseSecondaryVariant,
    background = GooseDarkBackground,
    onBackground = GooseOnBackground,
    surface = GooseDarkSurface,
    onSurface = GooseOnSurface,
    surfaceVariant = GooseDarkSurfaceVariant,
    onSurfaceVariant = GooseOnSurfaceVariant,
    error = GooseError,
    onError = GooseOnError
)

private val GooseLightColorScheme = lightColorScheme(
    primary = GoosePrimaryVariant,
    onPrimary = Color.White,
    primaryContainer = GoosePrimary,
    secondary = GooseSecondaryVariant,
    onSecondary = Color.White,
    secondaryContainer = GooseSecondary,
    background = Color(0xFFF5F5F5),
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
    surfaceVariant = Color(0xFFE7E0EC),
    onSurfaceVariant = Color(0xFF49454F),
    error = GooseError,
    onError = Color.White
)

@Composable
fun GooseTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GooseDarkColorScheme else GooseLightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            window.navigationBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GooseTypography,
        content = content
    )
}
