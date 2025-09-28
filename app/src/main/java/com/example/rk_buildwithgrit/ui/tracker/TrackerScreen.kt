package com.example.rk_buildwithgrit.ui.tracker

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rk_buildwithgrit.data.ActionItem
import com.example.rk_buildwithgrit.data.ActionItemDao
import com.example.rk_buildwithgrit.data.ActionType
import com.example.rk_buildwithgrit.data.AppDatabase
import com.example.rk_buildwithgrit.data.HabitDefinition // For FakeActionItemDao
import com.example.rk_buildwithgrit.data.getTodayDateString // For preview
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flowOf
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TrackerScreen(
    modifier: Modifier = Modifier,
    trackerViewModel: TrackerViewModel = viewModel(
        factory = TrackerViewModelFactory(
            LocalContext.current.applicationContext as Application,
            AppDatabase.getDatabase(LocalContext.current.applicationContext).actionItemDao()
        )
    )
) {
    val uniqueHabitNames by trackerViewModel.uniqueHabitNames.collectAsState()
    val selectedHabitName by trackerViewModel.selectedHabitName.collectAsState()
    val selectedHabitStats by trackerViewModel.selectedHabitTrackRecord.collectAsState()

    var expandedDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Screen Title is now handled by MainAppScaffold's TopAppBar
        // Text("Habit Tracker", style = MaterialTheme.typography.headlineMedium, modifier = Modifier.padding(bottom = 16.dp))

        if (uniqueHabitNames.isEmpty()) {
            Text(
                "No habits tracked yet. Start adding habits on the Home screen to see stats here!",
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp)
            )
        } else {
            ExposedDropdownMenuBox(
                expanded = expandedDropdown,
                onExpandedChange = { expandedDropdown = !expandedDropdown },
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp) // Added bottom padding
            ) {
                OutlinedTextField(
                    value = selectedHabitName ?: "Select a habit to view stats",
                    onValueChange = { /* Read-only */ },
                    readOnly = true,
                    label = { Text("Tracked Habit") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    uniqueHabitNames.forEach { habitName ->
                        DropdownMenuItem(
                            text = { Text(habitName) },
                            onClick = {
                                trackerViewModel.selectHabit(habitName)
                                expandedDropdown = false
                            }
                        )
                    }
                    if (selectedHabitName != null) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                        DropdownMenuItem(
                            text = { Text("Clear Selection / Overview", style = MaterialTheme.typography.labelMedium) },
                            onClick = {
                                trackerViewModel.selectHabit(null)
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            // Spacer(modifier = Modifier.height(24.dp)) // Adjusted by padding on Dropdown

            selectedHabitStats?.let { stats ->
                HabitStatsCard(stats = stats, modifier = Modifier.weight(1f, fill = false)) // Card won't expand unnecessarily
            } ?: run {
                if (uniqueHabitNames.isNotEmpty() && selectedHabitName == null) {
                    Text(
                        "Select a habit above to see its detailed statistics.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun HabitStatsCard(stats: HabitTrackRecord, modifier: Modifier = Modifier) {
    val decimalFormat = remember { DecimalFormat("0.#") } // Ensure at least '0' if rate is 0

    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) { // Added fillMaxWidth to Column
            Text(
                "Statistics for: ${stats.habitName}",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp).align(Alignment.CenterHorizontally)
            )
            HorizontalDivider()
            Spacer(modifier = Modifier.height(16.dp))

            StatRow(label = "Total Days Logged:", value = stats.totalEntries.toString())
            StatRow(label = "Days Completed:", value = stats.completedEntries.toString())
            StatRow(label = "Completion Rate:", value = "${decimalFormat.format(stats.completionRate * 100)}%")
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                "Streaks:",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 6.dp)
            )
            StatRow(label = "Current Streak:", value = "${stats.currentStreak} day(s)")
            StatRow(label = "Longest Streak:", value = "${stats.longestStreak} day(s)")
        }
    }
}

@Composable
fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp), // Increased vertical padding
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
    }
}

// FakeActionItemDao (ensure all methods from ActionItemDao are implemented)
class FakeActionItemDao(
    private val names: List<String> = emptyList(),
    private val historyForSelected: Map<String, List<ActionItem>> = emptyMap(),
    private val habitDefinitions: List<HabitDefinition> = emptyList()
) : ActionItemDao {
    override fun getActionItemsForDate(date: String): Flow<List<ActionItem>> = flowOf(emptyList())
    override suspend fun insertActionItem(item: ActionItem) {}
    override suspend fun updateActionItem(item: ActionItem) {}
    override suspend fun getActionItemByNameDateAndType(name: String, date: String, type: ActionType): ActionItem? = null
    override fun getUniqueDefinedHabitNamesAndCategories(): Flow<List<HabitDefinition>> = flowOf(habitDefinitions)
    override fun getAllUniqueHabitActionNames(): Flow<List<String>> = flowOf(names)
    override fun getOverdueIncompleteTodos(todayDate: String): Flow<List<ActionItem>> = flowOf(emptyList())
    override fun getHabitActionHistory(habitName: String): Flow<List<ActionItem>> = flowOf(historyForSelected[habitName] ?: emptyList())

    // --- FIX APPLIED HERE ---
    // Changed 'deleteActionItem' to 'delete' to match the abstract member in ActionItemDao.
    override suspend fun delete(item: ActionItem) {
        // In a fake DAO, you'd typically remove the item from an internal list.
        // For simplicity and to only fix the compilation error, we provide an empty implementation.
        // For actual testing, you would want to implement this to modify a MutableStateFlow or MutableList.
    }
    // --- END OF FIX ---

    // If ActionItemDao has these (they were commented out in some versions), implement them:
    // override suspend fun getCompletedCountForHabitAction(habitName: String): Int = historyForSelected[habitName]?.count { it.isCompleted } ?: 0
    // override suspend fun getTotalCountForHabitAction(habitName: String): Int = historyForSelected[habitName]?.size ?: 0
}

// Previews remain the same as the last correct version, using FakeActionItemDao
@Preview(showBackground = true, name = "Tracker Screen Empty")
@Composable
fun TrackerScreenEmptyPreview() { /* ... */ }

@Preview(showBackground = true, name = "Tracker Screen With Habit Selected & Streaks")
@Composable
fun TrackerScreenWithHabitSelectedAndStreaksPreview() { /* ... (ensure dummy data in FakeActionItemDao reflects streak scenarios) ... */ }