package com.example.rk_buildwithgrit.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ArrowDropUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.rk_buildwithgrit.data.ActionType
import com.example.rk_buildwithgrit.data.Category

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddActionItemDialog(
    onDismissRequest: () -> Unit,
    onAddItem: (name: String, type: ActionType, categoryId: String?) -> Unit,
    lastAddedType: ActionType,
    categories: List<Category> // Pass the list of available categories
) {
    var itemName by remember { mutableStateOf("") }
    var selectedType by remember(lastAddedType) { mutableStateOf(lastAddedType) }
    var selectedCategory by remember { mutableStateOf<Category?>(null) }
    var categoryDropdownExpanded by remember { mutableStateOf(false) }
    val keyboardController = LocalSoftwareKeyboardController.current

    val canAddItem = itemName.isNotBlank() && (selectedType == ActionType.TODO || (selectedType == ActionType.HABIT && selectedCategory != null))

    Dialog(onDismissRequest = onDismissRequest) {
        Card(
            modifier = Modifier.fillMaxWidth(0.95f), // Dialog doesn't take full screen width
            shape = MaterialTheme.shapes.large
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text("Add New Item", style = MaterialTheme.typography.headlineSmall)

                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    label = { Text("What's your goal?") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions.Default.copy(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = if (selectedType == ActionType.HABIT && categories.isNotEmpty()) ImeAction.Next else ImeAction.Done
                    ),
                    keyboardActions = KeyboardActions(onDone = {
                        if (canAddItem) {
                            onAddItem(itemName.trim(), selectedType, selectedCategory?.categoryName)
                            keyboardController?.hide()
                        }
                    })
                )

                // Type Selector (e.g., Segmented Button or RadioGroup)
                SegmentedButtonToggle(
                    options = ActionType.values().toList(),
                    selectedOption = selectedType,
                    onOptionSelect = { selectedType = it }
                )

                // Category Selector (only if type is HABIT and categories exist)
                if (selectedType == ActionType.HABIT && categories.isNotEmpty()) {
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
                            modifier = Modifier.menuAnchor().fillMaxWidth().clickable { categoryDropdownExpanded = true }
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
                        }
                    }
                    if (selectedCategory == null) {
                        Text(
                            "*Category is required for habits.",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.align(Alignment.Start)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onDismissRequest) {
                        Text("Cancel")
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            onAddItem(itemName.trim(), selectedType, selectedCategory?.categoryName)
                            keyboardController?.hide()
                        },
                        enabled = canAddItem
                    ) {
                        Text("Add")
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SegmentedButtonToggle(
    options: List<T>,
    selectedOption: T,
    onOptionSelect: (T) -> Unit,
    labelProvider: (T) -> String = { it.toString() } // Default label provider
) {
    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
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