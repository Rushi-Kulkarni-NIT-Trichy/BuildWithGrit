package com.example.rk_buildwithgrit.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets // For navigationBars, ime
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.* // Wildcard for Material 3 components
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme

// Assuming HomeItemTypeFilter enum is defined in HomeViewModel.kt and you will import it:
// import com.example.rk_buildwithgrit.ui.home.HomeItemTypeFilter
// If not, and it's defined here for preview purposes, that's also fine.
// For this example, let's assume it's imported or accessible.

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeFilterBottomSheet(
    // Parameters to receive current filter states from ViewModel
    currentItemTypeFilter: HomeItemTypeFilter,
    currentShowFinishedItems: Boolean,
    currentShowUnfinishedItems: Boolean,
    // Lambdas to call ViewModel methods to update filters
    onItemTypeFilterChange: (HomeItemTypeFilter) -> Unit,
    onShowFinishedItemsChange: (Boolean) -> Unit,
    onShowUnfinishedItemsChange: (Boolean) -> Unit,
    onDismiss: () -> Unit // Lambda to tell the parent to hide the sheet
) {
    // Internal states for the sheet, initialized by the ViewModel's current states
    var selectedTypeFilterInSheet by remember(currentItemTypeFilter) { mutableStateOf(currentItemTypeFilter) }
    var showFinishedInSheet by remember(currentShowFinishedItems) { mutableStateOf(currentShowFinishedItems) }
    var showUnfinishedInSheet by remember(currentShowUnfinishedItems) { mutableStateOf(currentShowUnfinishedItems) }

    val sheetState = rememberModalBottomSheetState(
        skipPartiallyExpanded = true,
        // Confirm skip hidden state when dismissing. This ensures onDismissRequest is called.
        confirmValueChange = { sheetValue ->
            if (sheetValue == SheetValue.Hidden) {
                // Apply changes when sheet is about to be hidden by any means
                if (selectedTypeFilterInSheet != currentItemTypeFilter) {
                    onItemTypeFilterChange(selectedTypeFilterInSheet)
                }
                if (showFinishedInSheet != currentShowFinishedItems) {
                    onShowFinishedItemsChange(showFinishedInSheet)
                }
                if (showUnfinishedInSheet != currentShowUnfinishedItems) {
                    onShowUnfinishedItemsChange(showUnfinishedInSheet)
                }
                // onDismiss() // Let ModalBottomSheet's onDismissRequest handle calling this
            }
            true // Allow the state change
        }
    )

    ModalBottomSheet(
        onDismissRequest = {
            // This is the primary callback when dismissal is requested (swipe, scrim, back press)
            // Apply changes if they were made inside the sheet before calling parent's onDismiss
            if (selectedTypeFilterInSheet != currentItemTypeFilter) {
                onItemTypeFilterChange(selectedTypeFilterInSheet)
            }
            if (showFinishedInSheet != currentShowFinishedItems) {
                onShowFinishedItemsChange(showFinishedInSheet)
            }
            if (showUnfinishedInSheet != currentShowUnfinishedItems) {
                onShowUnfinishedItemsChange(showUnfinishedInSheet)
            }
            onDismiss() // Call the lambda passed from MainAppScaffold to hide the sheet
        },
        sheetState = sheetState,
        modifier = Modifier.fillMaxWidth(),
        windowInsets = WindowInsets(0,0,0,0) // Typically to allow custom padding inside
    ) {
        Column(
            modifier = Modifier
                .padding(start = 24.dp, end = 24.dp, top = 20.dp, bottom = 24.dp) // Adjusted top/bottom padding
                .navigationBarsPadding() // Ensure content is above system navigation bar if drawn under
                .imePadding(), // Ensure content is above keyboard
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                "Filter Actions",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.CenterHorizontally) // Correct use in ColumnScope
            )

            // Type Filter Section
            Text("Show Item Types:", style = MaterialTheme.typography.titleMedium)
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                HomeItemTypeFilter.entries.forEachIndexed { index, filterOption ->
                    SegmentedButton(
                        selected = (selectedTypeFilterInSheet == filterOption),
                        onClick = { selectedTypeFilterInSheet = filterOption },
                        shape = SegmentedButtonDefaults.itemShape(index = index, count = HomeItemTypeFilter.entries.size)
                        // icon = {} // Optional: can add icons to SegmentedButton
                    ) {
                        Text(filterOption.name.replace("_", " ").lowercase()
                            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() })
                    }
                }
            }

            // Status Filter Section
            Text("Show Status:", style = MaterialTheme.typography.titleMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp) // Spacing between chips
            ) {
                FilterChip(
                    selected = showFinishedInSheet,
                    onClick = { showFinishedInSheet = !showFinishedInSheet },
                    label = { Text("Finished") },
                    leadingIcon = if (showFinishedInSheet) {
                        { Icon(Icons.Filled.Done, contentDescription = "Show Finished", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
                FilterChip(
                    selected = showUnfinishedInSheet,
                    onClick = { showUnfinishedInSheet = !showUnfinishedInSheet },
                    label = { Text("Unfinished") },
                    leadingIcon = if (showUnfinishedInSheet) {
                        { Icon(Icons.Filled.Done, contentDescription = "Show Unfinished", modifier = Modifier.size(FilterChipDefaults.IconSize)) }
                    } else null,
                    modifier = Modifier.weight(1f)
                )
            }
            // No explicit "Apply" button, changes are applied on dismiss via onDismissRequest or LaunchedEffect.
            // If you want an Apply button:
            // Button(onClick = { /* apply changes then onDismiss() */ }) { Text("Apply") }
            Spacer(modifier = Modifier.height(8.dp)) // Some space at the bottom
        }
    }
}

// Preview - kept simple to ensure it compiles, focuses on content layout
@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true, name = "HomeFilterBottomSheet Content Preview")
@Composable
fun HomeFilterBottomSheetContentPreview() {
    RkBuildWithGritTheme {
        Surface(modifier = Modifier.fillMaxWidth()) {
            // This Column directly renders the content that would go inside the ModalBottomSheet
            var currentItemFilter by remember { mutableStateOf(HomeItemTypeFilter.ALL) }
            var showFinished by remember { mutableStateOf(true) }
            var showUnfinished by remember { mutableStateOf(true) }

            Column( // Mimicking the content Column from HomeFilterBottomSheet
                modifier = Modifier.padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Filter Actions", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.CenterHorizontally))
                Text("Show Item Types:", style = MaterialTheme.typography.titleMedium)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    HomeItemTypeFilter.entries.forEachIndexed { index, filterOption ->
                        SegmentedButton(
                            selected = currentItemFilter == filterOption,
                            onClick = { currentItemFilter = filterOption },
                            shape = SegmentedButtonDefaults.itemShape(index = index, count = HomeItemTypeFilter.entries.size)
                        ) { Text(filterOption.name.lowercase().replaceFirstChar(Char::titlecase)) }
                    }
                }
                Text("Show Status:", style = MaterialTheme.typography.titleMedium)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    FilterChip(selected = showFinished, onClick = { showFinished = !showFinished }, label = { Text("Finished") }, leadingIcon = if (showFinished) {{Icon(Icons.Filled.Done, "")}} else null, modifier = Modifier.weight(1f))
                    FilterChip(selected = showUnfinished, onClick = { showUnfinished = !showUnfinished }, label = { Text("Unfinished") }, leadingIcon = if (showUnfinished) {{Icon(Icons.Filled.Done, "")}} else null, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}