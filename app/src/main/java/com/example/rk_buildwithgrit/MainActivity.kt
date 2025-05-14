package com.example.rk_buildwithgrit

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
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
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.rk_buildwithgrit.ui.habits.HabitScreen
import com.example.rk_buildwithgrit.ui.habits.PreviewHabitViewModel
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import com.example.rk_buildwithgrit.ui.theme.AppPurpleDark
import com.example.rk_buildwithgrit.ui.theme.AppPurpleLight
import com.google.accompanist.systemuicontroller.rememberSystemUiController

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RkBuildWithGritTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RkBuildWithGritApp()
                }
            }
        }
    }
}

@Composable
fun RkBuildWithGritApp(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Welcome.route) {
        composable(Screen.Welcome.route) {
            WelcomeScreen(onGetStartedClick = {
                navController.navigate(Screen.Habits.route) {
                    popUpTo(Screen.Welcome.route) { inclusive = true }
                    launchSingleTop = true
                }
            })
        }
        composable(Screen.Habits.route) {
            HabitScreen() // Uses viewModel() internally
        }
    }
}

sealed class Screen(val route: String) {
    object Welcome : Screen("welcome_screen")
    object Habits : Screen("habits_screen")
}

@Composable
fun WelcomeScreen(onGetStartedClick: () -> Unit) {
    val systemUiController = rememberSystemUiController()
    // For WelcomeScreen, make status bar transparent to show image behind it
    systemUiController.setStatusBarColor(
        color = Color.Transparent,
        darkIcons = false // Assuming rk.jpg is dark, so light icons on status bar
    )
    systemUiController.setNavigationBarColor(
        color = Color.Transparent, // Or a semi-transparent scrim
        darkIcons = false
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.rk), // Ensure rk.jpg/png is in res/drawable
            contentDescription = "Background Image",
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.55f)) // Dark overlay for text readability
                .systemBarsPadding() // Handles insets for status and navigation bars
                .padding(all = 24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Build With Grit",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 40.sp,
                    color = Color.White,
                    textAlign = TextAlign.Center,
                    lineHeight = 48.sp
                ),
                modifier = Modifier.padding(bottom = 40.dp)
            )

            val buttonGradient = Brush.horizontalGradient(
                colors = listOf(AppPurpleLight, AppPurpleDark)
            )

            Button(
                onClick = onGetStartedClick,
                modifier = Modifier
                    .fillMaxWidth(0.8f)
                    .height(60.dp)
                    .background(buttonGradient, shape = MaterialTheme.shapes.medium),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.Transparent // Make default button color transparent
                ),
                elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
            ) {
                Text(
                    text = "Get Started",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color.White
                )
            }
        }
    }
}

@Preview(showBackground = true, name = "Welcome Screen Light")
@Composable
fun WelcomeScreenPreviewLight() {
    RkBuildWithGritTheme(darkTheme = false) {
        WelcomeScreen(onGetStartedClick = {})
    }
}

@Preview(showBackground = true, name = "Welcome Screen Dark")
@Composable
fun WelcomeScreenPreviewDark() {
    RkBuildWithGritTheme(darkTheme = true) {
        WelcomeScreen(onGetStartedClick = {})
    }
}

@Preview(showBackground = true, name = "Habit Screen From Main Preview")
@Composable
fun HabitScreenMainPreview() {
    RkBuildWithGritTheme {
        // For AndroidViewModel previews that need Application context
        val application = LocalContext.current.applicationContext as Application
        HabitScreen(habitViewModel = PreviewHabitViewModel(application))
    }
}