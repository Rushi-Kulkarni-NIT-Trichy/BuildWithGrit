package com.example.rk_buildwithgrit.ui.theme

import androidx.compose.ui.graphics.Color

// Your Brand Colors (Make sure these are what you want)
val AppPurpleLight = Color(0xFF7A5AF8) // Vibrant light purple for gradient start / TopAppBar
val AppPurpleDark = Color(0xFF5A3BF6)  // Deeper purple for gradient end

// --- Poppy Purple for FAB and other accents ---
val AppPoppyPurple = Color(0xFF9C27B0) // Example: Vibrant magenta/poppy purple for FAB

// Material Theme Builder Colors (Light)
val md_theme_light_primary = AppPurpleLight
val md_theme_light_onPrimary = Color.White // Text on primary (e.g., TopAppBar gradient)
val md_theme_light_primaryContainer = Color(0xFFEADDFF)
val md_theme_light_onPrimaryContainer = Color(0xFF21005D)
val md_theme_light_secondary = Color(0xFF625B71)
val md_theme_light_onSecondary = Color.White
val md_theme_light_secondaryContainer = Color(0xFFE8DEF8) // For BottomNav indicator
val md_theme_light_onSecondaryContainer = Color(0xFF1D192B)
val md_theme_light_tertiary = AppPoppyPurple // Using poppy purple for FAB
val md_theme_light_onTertiary = Color.White // Text on FAB
// ... (rest of your light theme colors: background, surface, onSurface, etc.)
val md_theme_light_background = Color(0xFFFDF7FF)
val md_theme_light_onBackground = Color(0xFF1C1B1F)
val md_theme_light_surface = Color(0xFFFEF7FF)
val md_theme_light_onSurface = Color(0xFF1C1B1F)
val md_theme_light_surfaceVariant = Color(0xFFE7E0EC)
val md_theme_light_onSurfaceVariant = Color(0xFF49454F) // For unselected bottom nav
val md_theme_light_outline = Color(0xFF79747E)
val md_theme_light_error = Color(0xFFB3261E)
val md_theme_light_onError = Color.White


// Material Theme Builder Colors (Dark)
val md_theme_dark_primary = AppPurpleLight // Can use the same vibrant primary
val md_theme_dark_onPrimary = Color.White
val md_theme_dark_primaryContainer = AppPurpleDark
val md_theme_dark_onPrimaryContainer = Color(0xFFEADDFF)
val md_theme_dark_secondary = Color(0xFFCCC2DC)
val md_theme_dark_onSecondary = Color(0xFF332D41)
val md_theme_dark_secondaryContainer = AppPurpleDark.copy(alpha = 0.3f) // For BottomNav indicator
val md_theme_dark_onSecondaryContainer = Color(0xFFEADDFF)
val md_theme_dark_tertiary = AppPoppyPurple.copy(alpha = 0.9f) // FAB color for dark theme
val md_theme_dark_onTertiary = Color.White // Text on FAB
// ... (rest of your dark theme colors: background, surface, onSurface, etc.)
val md_theme_dark_background = Color(0xFF121212)
val md_theme_dark_onBackground = Color(0xFFE6E1E5)
val md_theme_dark_surface = Color(0xFF1A1A1A)
val md_theme_dark_onSurface = Color(0xFFE6E1E5)
val md_theme_dark_surfaceVariant = Color(0xFF2C2C2E) // For unselected bottom nav
val md_theme_dark_onSurfaceVariant = Color(0xFFCAC4D0) // For unselected bottom nav text/icon
val md_theme_dark_outline = Color(0xFF938F99)
val md_theme_dark_error = Color(0xFFF2B8B5)
val md_theme_dark_onError = Color(0xFF601410)