package com.example.rk_buildwithgrit.ui.home

import android.app.Application
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete // Import for delete icon
import androidx.compose.material.icons.filled.FormatQuote
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.Tune // Filter Icon
import androidx.compose.material.icons.outlined.CheckBoxOutlineBlank
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable // For showFilterBottomSheet
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rk_buildwithgrit.data.ActionItem
import com.example.rk_buildwithgrit.data.ActionType
import com.example.rk_buildwithgrit.data.Category // For AddActionItemSheet preview
import com.example.rk_buildwithgrit.data.getTodayDateString
import com.example.rk_buildwithgrit.ui.theme.AppPurpleDark
import com.example.rk_buildwithgrit.ui.theme.AppPurpleLight
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    homeViewModel: HomeViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    val actionItems by homeViewModel.todaysActionItems.collectAsState()
    val quote by homeViewModel.currentQuote.collectAsState()

    // States for controlling the filter bottom sheet, managed by HomeScreen
    var showFilterBottomSheet by rememberSaveable { mutableStateOf(false) }
    val itemTypeFilterState by homeViewModel.itemTypeFilter.collectAsState()
    val showFinishedItemsState by homeViewModel.showFinishedItems.collectAsState()
    val showUnfinishedItemsState by homeViewModel.showUnfinishedItems.collectAsState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // --- ADDED QUOTE CARD ---
        if (quote.isNotBlank()) {
            QuoteCard(
                quote = quote,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 12.dp)
            )
        } else {
            Spacer(modifier = Modifier.height(16.dp + 12.dp + 16.dp)) // Keep spacing if no quote
        }
        // --- END QUOTE CARD ---

        // --- "Today's Actions" Header with Inline Filter Trigger ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 16.dp, bottom = 8.dp), // Spacing around the header
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween // Pushes items to ends
        ) {
            Text(
                text = "Today's Actions",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            )
            IconButton(onClick = { showFilterBottomSheet = true }) {
                Icon(
                    imageVector = Icons.Filled.Tune, // Filter icon
                    contentDescription = "Filter Actions",
                    tint = MaterialTheme.colorScheme.primary // Use a theme color
                )
            }
        }
        // --- END HEADER & FILTER TRIGGER ---

        if (actionItems.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth().padding(horizontal = 16.dp, vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    "No items for today, or none match current filters.\nTap '+' in the bottom bar to add!",
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(actionItems, key = { "action_item_${it.id}" }) { item ->
                    HomeActionItemRow(
                        actionItem = item,
                        onToggleComplete = { homeViewModel.toggleActionItemCompleted(item) },
                        onDeleteItem = { homeViewModel.deleteActionItem(item) }, // Pass delete action
                        modifier = Modifier.animateItemPlacement( // Animation for item movement
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        )
                    )
                }
            }
        }
    }

    // --- Filter Bottom Sheet shown conditionally from HomeScreen ---
    if (showFilterBottomSheet) {
        HomeFilterBottomSheet(
            currentItemTypeFilter = itemTypeFilterState,
            currentShowFinishedItems = showFinishedItemsState,
            currentShowUnfinishedItems = showUnfinishedItemsState,
            onItemTypeFilterChange = { homeViewModel.setItemTypeFilter(it) },
            onShowFinishedItemsChange = { homeViewModel.setShowFinishedItems(it) },
            onShowUnfinishedItemsChange = { homeViewModel.setShowUnfinishedItems(it) },
            onDismiss = { showFilterBottomSheet = false }
        )
    }
}

// QuoteCard (from your working version)
@Composable
fun QuoteCard(quote: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
    ) {
        Box(modifier = Modifier
            .background(Brush.horizontalGradient(colors = listOf(AppPurpleLight.copy(alpha = 0.9f), AppPurpleDark.copy(alpha = 0.9f))))
            .padding(horizontal = 16.dp, vertical = 16.dp)
            .fillMaxWidth()
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.FormatQuote, "Quote", tint = MaterialTheme.colorScheme.onPrimary, modifier = Modifier.size(36.dp))
                Spacer(modifier = Modifier.width(12.dp))
                Text("\"$quote\"", style = MaterialTheme.typography.titleMedium.copy(fontStyle = FontStyle.Italic, color = MaterialTheme.colorScheme.onPrimary), modifier = Modifier.weight(1f))
            }
        }
    }
}

// HomeActionItemRow with completion animation (from your working version)
@Composable
fun HomeActionItemRow(
    actionItem: ActionItem,
    onToggleComplete: () -> Unit,
    onDeleteItem: () -> Unit, // New parameter for delete action
    modifier: Modifier = Modifier
) {
    val isCompleted = actionItem.isCompleted
    val contentColor by animateColorAsState(targetValue = if (isCompleted) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f) else MaterialTheme.colorScheme.onSurfaceVariant, animationSpec = spring(), label = "itemContentColorAnimV3")
    val checkIconColor by animateColorAsState(targetValue = if (isCompleted) Color(0xFF4CAF50) else MaterialTheme.colorScheme.outline, animationSpec = spring(), label = "itemCheckIconAnimV3")
    val cardContainerColor by animateColorAsState(targetValue = if (isCompleted) MaterialTheme.colorScheme.surfaceColorAtElevation(1.dp) else MaterialTheme.colorScheme.surfaceVariant, animationSpec = spring(), label = "itemCardBgAnimV3")

    var showDeleteConfirmDialog by remember { mutableStateOf(false) } // State to control dialog visibility

    Card(
        modifier = modifier.fillMaxWidth(), // Removed .clickable to control click behavior more granularly
        shape = MaterialTheme.shapes.medium,
        elevation = CardDefaults.cardElevation(defaultElevation = if (isCompleted) 1.dp else 3.dp),
        colors = CardDefaults.cardColors(containerColor = cardContainerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggleComplete() } // Clickable for toggling completion
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (actionItem.type == ActionType.HABIT) Icons.Filled.Repeat else Icons.Outlined.CheckBoxOutlineBlank,
                contentDescription = actionItem.type.name,
                modifier = Modifier.size(24.dp).padding(end = 12.dp),
                tint = if (isCompleted) contentColor else MaterialTheme.colorScheme.primary
            )
            Text(
                text = actionItem.name,
                style = MaterialTheme.typography.bodyLarge.copy(fontSize = 17.sp),
                textDecoration = if (isCompleted) TextDecoration.LineThrough else null,
                color = contentColor,
                modifier = Modifier.weight(1f) // Text takes available space
            )
            Spacer(Modifier.width(12.dp))

            // Completion Icon
            Crossfade(targetState = isCompleted, animationSpec = spring(), label = "completionIconCrossfadeV3") { completed ->
                if (completed) {
                    Icon(Icons.Filled.CheckCircle, "Mark as Incomplete", tint = checkIconColor, modifier = Modifier.size(28.dp))
                } else {
                    Icon(Icons.Filled.RadioButtonUnchecked, "Mark as Complete", tint = checkIconColor, modifier = Modifier.size(28.dp))
                }
            }

            // Delete Button
            IconButton(onClick = { showDeleteConfirmDialog = true }) {
                Icon(
                    imageVector = Icons.Filled.Delete,
                    contentDescription = "Delete ${actionItem.name}",
                    tint = MaterialTheme.colorScheme.error // Use error color for delete
                )
            }
        }
    }

    // Delete Confirmation Dialog
    if (showDeleteConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirmDialog = false },
            title = { Text("Confirm Deletion") },
            text = { Text("Are you sure you want to delete '${actionItem.name}'?") },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteItem() // Execute deletion
                        showDeleteConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Delete")
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { showDeleteConfirmDialog = false }
                ) {
                    Text("Cancel")
                }
            }
        )
    }
}

// PreviewHomeViewModel (ensure it can provide all necessary states for preview)
open class PreviewHomeViewModel(application: Application) : HomeViewModel(application) {
    private val _previewTodaysActionItems = MutableStateFlow<List<ActionItem>>(emptyList())
    override val todaysActionItems: StateFlow<List<ActionItem>> = _previewTodaysActionItems
    private val _previewCurrentQuote = MutableStateFlow("")
    override val currentQuote: StateFlow<String> = _previewCurrentQuote
    private val _previewItemTypeFilter = MutableStateFlow(HomeItemTypeFilter.ALL)
    override val itemTypeFilter: StateFlow<HomeItemTypeFilter> = _previewItemTypeFilter
    private val _previewShowFinishedItems = MutableStateFlow(true)
    override val showFinishedItems: StateFlow<Boolean> = _previewShowFinishedItems
    private val _previewShowUnfinishedItems = MutableStateFlow(true)
    override val showUnfinishedItems: StateFlow<Boolean> = _previewShowUnfinishedItems

    fun setPreviewItems(items: List<ActionItem>) { _previewTodaysActionItems.value = items }
    fun setPreviewQuote(quote: String) { _previewCurrentQuote.value = quote }
    // Add setters for filter states if needed for more complex previews

    // Override deleteActionItem for preview purposes to avoid actual DB operations
    override fun deleteActionItem(item: ActionItem) {
        val currentList = _previewTodaysActionItems.value.toMutableList()
        currentList.remove(item)
        _previewTodaysActionItems.value = currentList
    }
}

@Preview(showBackground = true, name = "Home Screen With Items and Filters")
@Composable
fun HomeScreenWithItemsAndFiltersPreview() {
    RkBuildWithGritTheme { Surface {
        val app = LocalContext.current.applicationContext as Application
        val previewViewModel = remember {
            PreviewHomeViewModel(app).apply {
                setPreviewQuote("This is a great preview quote for testing the screen.")
                setPreviewItems(listOf(
                    ActionItem(1, "Daily Read", false, getTodayDateString(), ActionType.HABIT, "Learning"),
                    ActionItem(2, "Call Project Lead", true, getTodayDateString(), ActionType.TODO, "Work"),
                    ActionItem(3, "30 min Cardio", false, getTodayDateString(), ActionType.HABIT, "Fitness & Wellness")
                ))
            }
        }
        HomeScreen(homeViewModel = previewViewModel)
    }}
}