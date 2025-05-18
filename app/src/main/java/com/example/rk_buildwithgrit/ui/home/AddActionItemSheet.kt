package com.example.rk_buildwithgrit.ui.home

import androidx.compose.foundation.clickable // If used for category dropdown text field
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.rk_buildwithgrit.data.ActionType
import com.example.rk_buildwithgrit.data.Category // Import Category
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActionItemSheet( // Or AddActionItemDialog if you changed the name
    onDismiss: () -> Unit,
    onAddItem: (name: String, type: ActionType, categoryId: String?) -> Unit, // <<< EXPECTS 3 PARAMS
    lastAddedType: ActionType,
    categories: List<Category> // <<< EXPECTS CATEGORIES
) {
    var itemName by remember { mutableStateOf("") }
    var selectedType by remember(lastAddedType) { mutableStateOf(lastAddedType) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) } // For category selection
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val keyboardController = LocalSoftwareKeyboardController.current

    val canAddItem = itemName.isNotBlank() && (selectedType == ActionType.TODO || (selectedType == ActionType.HABIT && selectedCategory != null))

    ModalBottomSheet( // Or Dialog(...) if you named it AddActionItemDialog and used Dialog
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        modifier = Modifier.fillMaxWidth(),
        windowInsets = WindowInsets(0.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(start = 16.dp, end = 16.dp, bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding() + 24.dp, top = 16.dp)
                .imePadding(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp) // Reduced spacing slightly
        ) {
            Text("Add New Item", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.padding(bottom = 12.dp))

            OutlinedTextField(
                value = itemName,
                onValueChange = { itemName = it },
                label = { Text("What's your goal?") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                shape = MaterialTheme.shapes.medium,
                keyboardOptions = KeyboardOptions.Default.copy(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = if (selectedType == ActionType.HABIT && categories.isNotEmpty() && selectedCategory == null) ImeAction.Next else ImeAction.Done
                ),
                keyboardActions = KeyboardActions(onDone = {
                    if (canAddItem) {
                        onAddItem(itemName.trim(), selectedType, selectedCategory?.categoryName)
                        keyboardController?.hide()
                        // onDismiss() // Caller will handle dismissal
                    }
                }),
                trailingIcon = {
                    if (itemName.isNotBlank() && canAddItem) { // Show Done only if item can be added
                        IconButton(onClick = {
                            onAddItem(itemName.trim(), selectedType, selectedCategory?.categoryName)
                            keyboardController?.hide()
                        }) { Icon(Icons.Filled.Done, "Add item") }
                    }
                }
            )

            SegmentedButtonToggle( // Assuming this custom composable exists and works
                options = ActionType.values().toList(),
                selectedOption = selectedType,
                onOptionSelect = { selectedType = it },
                labelProvider = { it.name.replaceFirstChar { char -> if (char.isLowerCase()) char.titlecase() else char.toString() } }
            )


            if (selectedType == ActionType.HABIT) {
                Spacer(modifier = Modifier.height(8.dp))
                ExposedDropdownMenuBox(
                    expanded = categoryDropdownExpanded,
                    onExpandedChange = { categoryDropdownExpanded = !categoryDropdownExpanded },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = selectedCategory?.categoryName ?: "Select Category*",
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Category for Habit*") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = categoryDropdownExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth().clickable { categoryDropdownExpanded = true },
                        shape = MaterialTheme.shapes.medium,
                        isError = selectedCategory == null // Show error if no category selected for habit
                    )
                    ExposedDropdownMenu(
                        expanded = categoryDropdownExpanded,
                        onDismissRequest = { categoryDropdownExpanded = false }
                    ) {
                        categories.forEach { category ->
                            DropdownMenuItem(
                                text = { Text(category.categoryName) },
                                onClick = {
                                    selectedCategory = category
                                    categoryDropdownExpanded = false
                                }
                            )
                        }
                        if (categories.isEmpty()) {
                            DropdownMenuItem(
                                text = { Text("No categories available") },
                                onClick = { categoryDropdownExpanded = false },
                                enabled = false
                            )
                        }
                    }
                }
                if (selectedCategory == null && categories.isNotEmpty()) { // Only show error if categories exist but none selected
                    Text(
                        "*Category is required for habits.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Start).padding(start = 16.dp, top = 4.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) { Text("Cancel") }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = {
                        onAddItem(itemName.trim(), selectedType, selectedCategory?.categoryName)
                        // keyboardController?.hide() // Already handled by TextField
                        // onDismiss() // Caller handles dismissal
                    },
                    enabled = canAddItem,
                    shape = MaterialTheme.shapes.medium
                ) { Text("Add") }
            }
        }
    }
}

// SegmentedButtonToggle needs to be defined or imported
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SegmentedButtonToggle(
    options: List<T>,
    selectedOption: T,
    onOptionSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    labelProvider: (T) -> String = { it.toString() }
) {
    SingleChoiceSegmentedButtonRow(modifier = modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selectedOption,
                onClick = { onOptionSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size)
            ) {
                Text(labelProvider(option))
            }
        }
    }
}

// Previews for AddActionItemSheet (ensure they call with all parameters)
@Preview(showBackground = true)
@Composable
fun AddActionItemSheetPreviewHabit() {
    RkBuildWithGritTheme { Surface { Column(Modifier.padding(16.dp)){
        var lastType by remember { mutableStateOf(ActionType.HABIT) }
        AddActionItemSheet(
            onDismiss = {},
            onAddItem = { _, _, _ -> },
            lastAddedType = lastType,
            categories = listOf(Category("Personal Growth"), Category("Fitness"))
        )
    }}}
}