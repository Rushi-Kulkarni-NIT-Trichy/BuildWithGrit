package com.example.rk_buildwithgrit.ui

import android.app.Application
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image // For App Icon
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
// Check and MoreVert are not used if filter trigger is in HomeScreen
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource // For App Icon
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.rk_buildwithgrit.R // For app icon R.drawable
import com.example.rk_buildwithgrit.data.ActionType
import com.example.rk_buildwithgrit.data.AppDatabase
import com.example.rk_buildwithgrit.data.Category
import com.example.rk_buildwithgrit.data.UserProfileRepository
import com.example.rk_buildwithgrit.ui.home.AddActionItemSheet
import com.example.rk_buildwithgrit.ui.home.HomeScreen
import com.example.rk_buildwithgrit.ui.home.HomeViewModel
import com.example.rk_buildwithgrit.ui.insights.InsightsScreen
import com.example.rk_buildwithgrit.ui.navigation.Screen
import com.example.rk_buildwithgrit.ui.navigation.bottomNavItems
import com.example.rk_buildwithgrit.ui.profile.ProfileScreen
import com.example.rk_buildwithgrit.ui.profile.ProfileViewModelFactory
import com.example.rk_buildwithgrit.ui.tracker.TrackerScreen
import com.example.rk_buildwithgrit.ui.tracker.TrackerViewModelFactory
import com.example.rk_buildwithgrit.ui.theme.AppPoppyPurple
import com.example.rk_buildwithgrit.ui.theme.AppPurpleDark
import com.example.rk_buildwithgrit.ui.theme.AppPurpleLight
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import kotlin.math.sqrt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainAppScaffold() {
    val bottomBarNavController = rememberNavController()
    val systemUiController = rememberSystemUiController()
    val isSystemDark = isSystemInDarkTheme()

    val navBackStackEntry by bottomBarNavController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topAppBarStartColor = AppPurpleLight
    val topAppBarEndColor = AppPurpleDark
    val onTopAppBarColor = remember(topAppBarStartColor) {
        if (topAppBarStartColor.isPerceivedLight()) Color.Black else Color.White
    }
    val useDarkStatusBarIcons = remember(topAppBarStartColor) { topAppBarStartColor.isPerceivedLight() }

    DisposableEffect(systemUiController, useDarkStatusBarIcons, isSystemDark) {
        systemUiController.setStatusBarColor(color = Color.Transparent, darkIcons = useDarkStatusBarIcons)
        systemUiController.setNavigationBarColor(color = Color.Transparent, darkIcons = !isSystemDark, navigationBarContrastEnforced = false)
        onDispose {}
    }

    var showAddItemSheet by rememberSaveable { mutableStateOf(false) }
    val application = LocalContext.current.applicationContext as Application
    val appDatabase = AppDatabase.getDatabase(application)

    val homeViewModel: HomeViewModel = viewModel()
    val lastAddedType by homeViewModel.lastAddedType.collectAsState()
    val availableCategories by homeViewModel.availableCategories.collectAsState()
    // Filter states are managed within HomeScreen now

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0,0,0,0), // Crucial for edge-to-edge
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.srk), // REPLACE with your icon
                            contentDescription = "App Logo",
                            modifier = Modifier.size(140.dp).padding(end = 8.dp)
                        )
                        // Text("Build With Grit", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = onTopAppBarColor) // Removed as per your screenshot
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = onTopAppBarColor,
                    actionIconContentColor = onTopAppBarColor
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.horizontalGradient(colors = listOf(topAppBarStartColor, topAppBarEndColor)))
                    .statusBarsPadding(),
                actions = {
                    // Filter actions are now in HomeScreen
                }
            )
        },
        bottomBar = {
            AppBottomNavigationBar(navController = bottomBarNavController)
        },
        floatingActionButton = {
            if (currentRoute == Screen.Home.route) {
                FloatingActionButton(
                    onClick = { showAddItemSheet = true },
                    containerColor = topAppBarStartColor,
                    contentColor = Color.White
                ) { Icon(Icons.Filled.Add, "Add Item") }
            }
        }
    ) { innerPadding ->
        // innerPadding from Scaffold correctly accounts for TopAppBar AND the space
        // that an OPAQUE BottomNavigationBar would take.
        // If BottomNavigationBar applies its own navigationBarsPadding to lift itself
        // over a transparent system nav bar, then NavHost also needs navigationBarsPadding.
        NavHost(
            navController = bottomBarNavController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .padding(innerPadding) // This handles space for TopAppBar and BottomAppBar
                .fillMaxSize()
            // .navigationBarsPadding() // REMOVE THIS IF BottomNavBar handles its own insets AND IS OPAQUE
            // ADD BACK IF BottomNavBar is drawing edge-to-edge behind transparent system bar
            // Given the goal, let's keep it for now as BottomNavBar will use .navigationBarsPadding()
            // to lift itself.
        ) {
            composable(Screen.Home.route) { HomeScreen(homeViewModel = homeViewModel, modifier = Modifier.fillMaxSize()) }
            composable(Screen.Tracker.route) { TrackerScreen(trackerViewModel = viewModel(factory = TrackerViewModelFactory(application, appDatabase.actionItemDao())), modifier = Modifier.fillMaxSize()) }
            composable(Screen.Insights.route) { InsightsScreen(modifier = Modifier.fillMaxSize()) }
            composable(Screen.Profile.route) { ProfileScreen(profileViewModel = viewModel(factory = ProfileViewModelFactory(application, UserProfileRepository(appDatabase.userProfileDao()))), modifier = Modifier.fillMaxSize()) }
        }
    }

    if (showAddItemSheet) {
        AddActionItemSheet(
            onDismiss = { showAddItemSheet = false },
            onAddItem = { name, type, categoryId ->
                homeViewModel.addActionItemFromDialog(name, type, categoryId)
                showAddItemSheet = false
            },
            lastAddedType = lastAddedType,
            categories = availableCategories
        )
    }
}

private fun Color.isPerceivedLight(): Boolean {
    val red = this.red; val green = this.green; val blue = this.blue
    val lightness = sqrt(0.299 * red * red + 0.587 * green * green + 0.114 * blue * blue)
    return lightness > 0.5
}

// HomeScreenTopBarActions Composable is REMOVED from this file.

@Composable
fun AppBottomNavigationBar(navController: NavHostController) {
    val isSystemDark = isSystemInDarkTheme() // Get system theme for B&W logic

    Column(modifier = Modifier.fillMaxWidth()) { // Wrap NavigationBar in a Column to add a Divider
        // --- UI CHANGE 1: Subtle Separator Line ---
        HorizontalDivider(
            thickness = 0.5.dp, // Make it very thin
            color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f) // Very subtle color
        )
        // --- END UI CHANGE 1 ---

        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                .height(76.dp) // Keep taller height for better icon centering
                .navigationBarsPadding(), // Crucial for edge-to-edge: lifts the bar's content
            // --- UI CHANGE 2: Black/White Theming for Container ---
            containerColor = MaterialTheme.colorScheme.surface, // Typically white in light, dark grey/black in dark
            tonalElevation = 1.dp // Remove tonal elevation for a flatter, more distinct look
            // This makes the separator line more effective.
            // --- END UI CHANGE 2 ---
        ) {
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentDestination = navBackStackEntry?.destination

            bottomNavItems.forEach { screen ->
                val isSelected = currentDestination?.hierarchy?.any { it.route == screen.route } == true

                // --- UI CHANGE 2: Black/White Theming for Icon/Text ---
                val selectedContentColor = MaterialTheme.colorScheme.primary // Your brand's poppy purple or primary
                val unselectedContentColor = if (isSystemDark) Color.White.copy(alpha = 0.99f) else Color.Black.copy(alpha = 0.99f)
                // --- END UI CHANGE 2 ---

                val itemContentColor by animateColorAsState(
                    targetValue = if (isSelected) selectedContentColor else unselectedContentColor,
                    animationSpec = spring(stiffness = Spring.StiffnessMedium), label = "bottomNavThemedColor"
                )

                NavigationBarItem(
                    selected = isSelected,
                    onClick = {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    icon = {
                        val iconToShow = if (isSelected) screen.selectedIcon else screen.unselectedIcon
                        iconToShow?.let {
                            Box(Modifier.padding(vertical = 6.dp)) { // Padding for icon centering in taller bar
                                Icon(
                                    imageVector = it,
                                    contentDescription = screen.title,
                                    tint = itemContentColor, // Apply themed color
                                    modifier = Modifier.size(if (isSelected) 26.dp else 24.dp)
                                )
                            }
                        }
                    },
                    label = {
                        screen.title?.let { title ->
                            Text(
                                text = title,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = itemContentColor, // Apply themed color
                                fontSize = 11.sp,
                                modifier = Modifier.padding(bottom = 5.dp)
                            )
                        }
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        // --- UI CHANGE 2: Indicator for Black/White Theming ---
                        indicatorColor = if (isSelected) selectedContentColor.copy(alpha = 0.10f) else Color.Transparent
                    )
                )
            }
        }
    }
}