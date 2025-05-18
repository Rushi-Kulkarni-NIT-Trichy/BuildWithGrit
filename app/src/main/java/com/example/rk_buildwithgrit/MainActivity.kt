package com.example.rk_buildwithgrit

import android.app.Application
import android.content.Context // <<< --- ADD THIS IMPORT for MODE_PRIVATE
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect // <<< --- ADD THIS IMPORT
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rk_buildwithgrit.ui.MainAppScaffold
import com.example.rk_buildwithgrit.ui.home.HomeScreen // For PreviewHomeViewModel context, if needed
import com.example.rk_buildwithgrit.ui.home.PreviewHomeViewModel
import com.example.rk_buildwithgrit.ui.navigation.Screen
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import com.example.rk_buildwithgrit.ui.theme.AppPurpleDark
import com.example.rk_buildwithgrit.ui.theme.AppPurpleLight
import com.google.accompanist.systemuicontroller.rememberSystemUiController // For WelcomeScreen

// SharedPreference constants
const val PREFS_NAME_MAIN = "BuildWithGritPrefsMain"
const val KEY_ONBOARDING_COMPLETE_MAIN = "onboardingCompleteMain"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RkBuildWithGritTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    AppEntryNavigation()
                }
            }
        }
    }
}

@Composable
fun AppEntryNavigation() {
    val context = LocalContext.current
    val sharedPrefs = remember(context) {
        context.getSharedPreferences(PREFS_NAME_MAIN, Context.MODE_PRIVATE) // <<< Use Context.MODE_PRIVATE
    }
    var isOnboardingComplete by remember(sharedPrefs) {
        mutableStateOf(sharedPrefs.getBoolean(KEY_ONBOARDING_COMPLETE_MAIN, false))
    }

    val navController = rememberNavController()
    val startDestination = if (isOnboardingComplete) Screen.MainApp.route else Screen.Welcome.route

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(onGetStartedClick = {
                with(sharedPrefs.edit()) {
                    putBoolean(KEY_ONBOARDING_COMPLETE_MAIN, true)
                    apply()
                }
                isOnboardingComplete = true
                navController.navigate(Screen.MainApp.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }
        composable(Screen.MainApp.route) {
            MainAppScaffold()
        }
    }
}

@Composable
fun WelcomeScreen(onGetStartedClick: () -> Unit) {
    val systemUiController = rememberSystemUiController()
    // SideEffect is a Composable, so this usage is fine
    SideEffect {
        systemUiController.setStatusBarColor(color = Color.Transparent, darkIcons = false)
        systemUiController.setNavigationBarColor(color = Color.Transparent, darkIcons = false)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(painter = painterResource(id = R.drawable.rk), contentDescription = "Background Image", modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)
        Column(
            modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.55f)).systemBarsPadding().padding(all = 24.dp),
            verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text("Build With Grit", style = MaterialTheme.typography.headlineLarge.copy(fontWeight = FontWeight.ExtraBold, fontSize = 40.sp, color = Color.White, textAlign = TextAlign.Center, lineHeight = 48.sp), modifier = Modifier.padding(bottom = 40.dp))
            val buttonGradient = Brush.horizontalGradient(colors = listOf(AppPurpleLight, AppPurpleDark))
            Button(
                onClick = onGetStartedClick, modifier = Modifier.fillMaxWidth(0.8f).height(60.dp).background(buttonGradient, shape = MaterialTheme.shapes.medium),
                colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent), elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) { Text("Get Started", fontSize = 20.sp, fontWeight = FontWeight.SemiBold, color = Color.White) }
        }
    }
}

@Preview(showBackground = true, name = "Welcome Screen Light")
@Composable
fun WelcomeScreenPreviewLight() { RkBuildWithGritTheme(darkTheme=false){WelcomeScreen(onGetStartedClick = {}) }}

@Preview(showBackground = true, name = "Welcome Screen Dark")
@Composable
fun WelcomeScreenPreviewDark() { RkBuildWithGritTheme(darkTheme=true){WelcomeScreen(onGetStartedClick = {}) }}

@Preview(showBackground = true, name = "Main App Scaffold Preview")
@Composable
fun MainAppScaffoldPreview() {
    RkBuildWithGritTheme {
        MainAppScaffold()
    }
}

@Preview(showBackground = true, name = "Home Screen Isolated Preview")
@Composable
fun HomeScreenIsolatedPreview() {
    RkBuildWithGritTheme {
        val application = LocalContext.current.applicationContext as Application
        HomeScreen(homeViewModel = PreviewHomeViewModel(application), modifier = Modifier.padding(16.dp))
    }
}