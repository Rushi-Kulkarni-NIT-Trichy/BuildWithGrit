package com.example.rk_buildwithgrit.ui.home

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk_buildwithgrit.R
import com.example.rk_buildwithgrit.data.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.random.Random

enum class HomeItemTypeFilter { ALL, HABITS_ONLY, TODOS_ONLY }

open class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: ActionItemRepository
    private val categoryDao: CategoryDao
    private val todayDateString: String = getTodayDateString()
    private val appContext = application
    private val sharedPreferences = application.getSharedPreferences("BuildWithGrit_HomePrefs", Context.MODE_PRIVATE)

    private val _displayedActionItems = MutableStateFlow<List<ActionItem>>(emptyList())
    open val todaysActionItems: StateFlow<List<ActionItem>> = _displayedActionItems.asStateFlow()

    private val _currentQuote = MutableStateFlow("")
    open val currentQuote: StateFlow<String> = _currentQuote.asStateFlow()

    private val _lastAddedType = MutableStateFlow(
        ActionType.valueOf(sharedPreferences.getString("lastAddedType", ActionType.HABIT.name) ?: ActionType.HABIT.name)
    )
    open val lastAddedType: StateFlow<ActionType> = _lastAddedType.asStateFlow()

    private val _itemTypeFilter = MutableStateFlow(HomeItemTypeFilter.ALL)
    open val itemTypeFilter: StateFlow<HomeItemTypeFilter> = _itemTypeFilter.asStateFlow()

    private val _showFinishedItems = MutableStateFlow(true)
    open val showFinishedItems: StateFlow<Boolean> = _showFinishedItems.asStateFlow()

    private val _showUnfinishedItems = MutableStateFlow(true)
    open val showUnfinishedItems: StateFlow<Boolean> = _showUnfinishedItems.asStateFlow()

    private val _availableCategories = MutableStateFlow<List<Category>>(emptyList())
    open val availableCategories: StateFlow<List<Category>> = _availableCategories.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(appContext)
        val localActionItemDao = db.actionItemDao()
        categoryDao = db.categoryDao()
        repository = ActionItemRepository(localActionItemDao)

        viewModelScope.launch {
            categoryDao.getAllCategories().collect { categories ->
                _availableCategories.value = categories
            }
        }

        viewModelScope.launch {
            ensureDailyItemsAreSetupAndCollect()
        }
        loadRandomQuote()
    }

    private suspend fun ensureDailyItemsAreSetupAndCollect() {
        // Collect habit definitions separately to avoid issues with flow combinations
        val uniqueHabitDefinitions = repository.getUniqueDefinedHabitNamesAndCategories().firstOrNull() ?: emptyList()
        uniqueHabitDefinitions.forEach { habitDef ->
            val existingInstanceForToday = repository.getActionItemByNameDateAndType(habitDef.name, todayDateString, ActionType.HABIT)
            if (existingInstanceForToday == null) {
                repository.insertActionItem(
                    ActionItem(name = habitDef.name, date = todayDateString, type = ActionType.HABIT, isCompleted = false, categoryId = habitDef.categoryId)
                )
            }
        }

        combine(
            repository.getActionItemsForDate(todayDateString),
            repository.getOverdueIncompleteTodos(todayDateString),
            _itemTypeFilter,
            _showFinishedItems,
            _showUnfinishedItems
        ) { todaysItems, overdueTodos, currentTypeFilterValue, showFinishedValue, showUnfinishedValue ->
            val allRelevantItems = (todaysItems + overdueTodos).distinctBy { it.id }

            allRelevantItems.filter { item ->
                val typeMatch = when (currentTypeFilterValue) {
                    HomeItemTypeFilter.ALL -> true
                    HomeItemTypeFilter.HABITS_ONLY -> item.type == ActionType.HABIT
                    HomeItemTypeFilter.TODOS_ONLY -> item.type == ActionType.TODO
                }
                val completionMatch = (showFinishedValue && item.isCompleted) || (showUnfinishedValue && !item.isCompleted)
                if (!showFinishedValue && !showUnfinishedValue) {
                    false
                } else {
                    typeMatch && completionMatch
                }
            }.sortedWith(compareBy<ActionItem> { it.isCompleted }
                .thenBy { if (it.type == ActionType.HABIT) 0 else 1 }
                .thenByDescending { it.date }
                .thenBy { it.id })
        }.collectLatest { newActionItemList ->
            _displayedActionItems.value = newActionItemList
        }
    }

    private fun loadRandomQuote() {
        viewModelScope.launch {
            val quotesArray = appContext.resources.getStringArray(R.array.motivational_quotes)
            _currentQuote.value = if (quotesArray.isNotEmpty()) {
                quotesArray[Random.nextInt(quotesArray.size)]
            } else { "Embrace the process, build with grit!" }
        }
    }

    fun addActionItemFromDialog(name: String, type: ActionType, categoryId: String?) {
        val itemName = name.trim()
        if (itemName.isNotBlank()) {
            if (type == ActionType.HABIT && categoryId == null) {
                println("Warning: Adding a HABIT without a categoryId from dialog.")
                return
            }
            viewModelScope.launch {
                val newItem = ActionItem(
                    name = itemName, date = todayDateString, type = type,
                    categoryId = if (type == ActionType.HABIT) categoryId else null,
                    isCompleted = false
                )
                repository.insertActionItem(newItem)
                setLastAddedType(type)
                if (type == ActionType.HABIT) {
                    // Re-collect to ensure the UI updates if a new habit definition was created
                    ensureDailyItemsAreSetupAndCollect()
                }
            }
        }
    }

    fun toggleActionItemCompleted(item: ActionItem) {
        viewModelScope.launch {
            val updatedItem = item.copy(isCompleted = !item.isCompleted)
            repository.updateActionItem(updatedItem)
        }
    }

    // New function to delete an action item
    open fun deleteActionItem(item: ActionItem) {
        viewModelScope.launch {
            repository.deleteActionItem(item)
            // The collection in ensureDailyItemsAreSetupAndCollect() will automatically
            // update _displayedActionItems after deletion, so no explicit update needed here.
        }
    }

    private fun setLastAddedType(type: ActionType) {
        _lastAddedType.value = type
        sharedPreferences.edit().putString("lastAddedType", type.name).apply()
    }

    fun setItemTypeFilter(filter: HomeItemTypeFilter) {
        _itemTypeFilter.value = filter
    }

    fun setShowFinishedItems(show: Boolean) {
        _showFinishedItems.value = show
        if (!show && !_showUnfinishedItems.value) _showUnfinishedItems.value = true
    }

    fun setShowUnfinishedItems(show: Boolean) {
        _showUnfinishedItems.value = show
        if (!show && !_showFinishedItems.value) _showFinishedItems.value = true
    }
}