// Filename: AppNavigation.kt
// Location: app/src/main/java/com/example/rk_buildwithgrit/ui/navigation/
package com.example.rk_buildwithgrit.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.BarChart // For Tracker
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lightbulb // For Insights
import androidx.compose.material.icons.outlined.AccountCircle
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Lightbulb
import androidx.compose.ui.graphics.vector.ImageVector

sealed class Screen(
    val route: String,
    val title: String? = null,
    val selectedIcon: ImageVector? = null,
    val unselectedIcon: ImageVector? = null
) {
    object Welcome : Screen(route = "welcome_screen", title = "Welcome")
    object MainApp : Screen(route = "main_app_scaffold_route", title = "BuildWithGrit")

    object Home : Screen("home_screen", "Home", Icons.Filled.Home, Icons.Outlined.Home)
    object Tracker : Screen("tracker_screen", "Tracker", Icons.Filled.BarChart, Icons.Outlined.BarChart)
    object Insights : Screen("insights_screen", "Insights", Icons.Filled.Lightbulb, Icons.Outlined.Lightbulb) // INSIGHTS TAB
    object Profile : Screen("profile_screen", "Profile", Icons.Filled.AccountCircle, Icons.Outlined.AccountCircle)
}

val bottomNavItems = listOf(
    Screen.Home,
    Screen.Tracker,
    Screen.Insights, // INSIGHTS TAB ADDED HERE
    Screen.Profile
)