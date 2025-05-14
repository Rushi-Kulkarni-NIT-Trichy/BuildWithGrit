package com.example.rk_buildwithgrit.ui.habits

import android.app.Application
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
// No specific import for RadioButtonUnchecked; it's accessed via Icons.Outlined
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rk_buildwithgrit.data.Habit
// import com.example.rk_buildwithgrit.data.getTodayDateString // Not directly needed here, but PreviewVM might use it
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import com.google.accompanist.systemuicontroller.rememberSystemUiController
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
// import kotlinx.coroutines.flow.MutableStateFlow // Not needed for PreviewVM with current structure
// import kotlinx.coroutines.launch // Not needed for PreviewVM with current structure

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HabitScreen(habitViewModel: HabitViewModel = viewModel()) {
    val systemUiController = rememberSystemUiController()
    val isDarkTheme = isSystemInDarkTheme()

    val statusBarColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.95f)
    val useDarkIconsForStatusBar = !isDarkTheme // Adjust this based on your primaryContainer's actual light/darkness

    systemUiController.setStatusBarColor(
        color = statusBarColor,
        darkIcons = useDarkIconsForStatusBar
    )

    val habits by habitViewModel.todaysHabits.collectAsState()
    val newHabitName by habitViewModel.newHabitName.collectAsState()
    val keyboardController = LocalSoftwareKeyboardController.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Grit Habits") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = statusBarColor,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    habitViewModel.addHabit()
                    keyboardController?.hide()
                },
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            ) {
                Icon(Icons.Filled.Add, contentDescription = "Add new habit")
            }
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            OutlinedTextField(
                value = newHabitName,
                onValueChange = { habitViewModel.onNewHabitNameChange(it) },
                label = { Text("Add a new habit for today...") },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                singleLine = true,
                keyboardOptions = KeyboardOptions.Default.copy(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    habitViewModel.addHabit()
                    keyboardController?.hide()
                })
            )

            if (habits.isEmpty() && newHabitName.isBlank()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        "No habits added for today yet. Start building your grit!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(habits, key = { it.id }) { habit ->
                        HabitItem(
                            habit = habit,
                            onToggleComplete = { habitViewModel.toggleHabitCompleted(habit) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun HabitItem(
    habit: Habit,
    onToggleComplete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onToggleComplete() },
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = habit.name,
                fontSize = 18.sp,
                textDecoration = if (habit.isCompleted) TextDecoration.LineThrough else null,
                color = if (habit.isCompleted) Color.Gray else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(12.dp))
            Icon(
                imageVector = if (habit.isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = if (habit.isCompleted) "Mark as Incomplete" else "Mark as Complete",
                tint = if (habit.isCompleted) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                modifier = Modifier.size(28.dp)
            )
        }
    }
}

// PreviewHabitViewModel now correctly extends the open HabitViewModel
class PreviewHabitViewModel(application: Application) : HabitViewModel(application) {
    // The inherited init block from HabitViewModel will run.
    // For previews, this means it will try to fetch from the database,
    // which might be empty or have test data depending on your setup.
    // If you need specific, isolated data for previews without hitting a real DB,
    // you'd typically mock the repository/dao and inject it into HabitViewModel,
    // or design HabitViewModel to accept an initial list for testing/preview.
    // For this guide's scope, inheriting the default behavior is the simplest.
}


@Preview(showBackground = true, name = "Habit Screen Light")
@Composable
fun HabitScreenPreviewLight() {
    RkBuildWithGritTheme(darkTheme = false) {
        Surface {
            // Pass a real Application context for the AndroidViewModel in preview
            HabitScreen(habitViewModel = PreviewHabitViewModel(LocalContext.current.applicationContext as Application))
        }
    }
}

@Preview(showBackground = true, name = "Habit Screen Dark")
@Composable
fun HabitScreenPreviewDark() {
    RkBuildWithGritTheme(darkTheme = true) {
        Surface {
            HabitScreen(habitViewModel = PreviewHabitViewModel(LocalContext.current.applicationContext as Application))
        }
    }
}

@Preview(showBackground = true, name = "Habit Item Completed")
@Composable
fun HabitItemCompletedPreview() {
    RkBuildWithGritTheme {
        HabitItem(
            habit = Habit(id = 1, name = "Completed Habit Example", isCompleted = true, date = "2024-01-01"),
            onToggleComplete = {}
        )
    }
}

@Preview(showBackground = true, name = "Habit Item Incomplete")
@Composable
fun HabitItemIncompletePreview() {
    RkBuildWithGritTheme {
        HabitItem(
            habit = Habit(id = 1, name = "Incomplete Habit Example", isCompleted = false, date = "2024-01-01"),
            onToggleComplete = {}
        )
    }
}