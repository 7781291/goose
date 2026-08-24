package com.goose.ui.theme

import androidx.compose.ui.graphics.Color

// Primary dark background matching iOS GooseTheme.deviceBackground
val GooseDeviceBackground = Color(0xFF0F1720)  // RGB(0.06, 0.09, 0.11) → approx #0F171C but slightly adjusted for richness

// Dark theme palette
val GooseDarkBackground = Color(0xFF0F171C)     // deviceBackground exact: 15, 23, 28
val GooseDarkSurface = Color(0xFF1A2530)         // slightly lighter surface for cards
val GooseDarkSurfaceVariant = Color(0xFF243340)  // elevated surface

// Primary colors (teal/cyan accent — common in health apps)
val GoosePrimary = Color(0xFF00BCD4)             // cyan accent
val GoosePrimaryVariant = Color(0xFF0097A7)      // darker cyan
val GooseOnPrimary = Color(0xFF000000)

// Secondary colors
val GooseSecondary = Color(0xFF4DB6AC)           // teal
val GooseSecondaryVariant = Color(0xFF00897B)
val GooseOnSecondary = Color(0xFF000000)

// Functional colors
val GooseError = Color(0xFFEF5350)
val GooseOnError = Color(0xFFFFFFFF)

// Text colors for dark theme
val GooseOnBackground = Color(0xFFE0E0E0)
val GooseOnSurface = Color(0xFFE0E0E0)
val GooseOnSurfaceVariant = Color(0xFF9E9E9E)

// Metric-specific colors (for health dashboards)
val GooseRecoveryGreen = Color(0xFF4CAF50)
val GooseStrainBlue = Color(0xFF2196F3)
val GooseSleepPurple = Color(0xFF7E57C2)
val GooseHeartRateRed = Color(0xFFE53935)
val GooseStressAmber = Color(0xFFFFB300)
