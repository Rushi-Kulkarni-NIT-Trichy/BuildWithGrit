package com.example.rk_buildwithgrit.ui.habits

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.rk_buildwithgrit.data.AppDatabase
import com.example.rk_buildwithgrit.data.Habit
import com.example.rk_buildwithgrit.data.HabitRepository
import com.example.rk_buildwithgrit.data.getTodayDateString
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Make the class open so it can be extended for previews
open class HabitViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: HabitRepository
    private val todayDateString: String = getTodayDateString()

    val todaysHabits: StateFlow<List<Habit>>

    private val _newHabitName = MutableStateFlow("")
    val newHabitName: StateFlow<String> = _newHabitName.asStateFlow()

    init {
        val habitDao = AppDatabase.getDatabase(application).habitDao()
        repository = HabitRepository(habitDao)

        todaysHabits = repository.getHabitsForDate(todayDateString)
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(5000L),
                initialValue = emptyList()
            )
    }

    fun onNewHabitNameChange(name: String) {
        _newHabitName.value = name
    }

    fun addHabit() {
        val habitName = _newHabitName.value.trim()
        if (habitName.isNotBlank()) {
            viewModelScope.launch {
                val newHabit = Habit(name = habitName, date = todayDateString)
                repository.insertHabit(newHabit)
                _newHabitName.value = "" // Clear input field after adding
            }
        }
    }

    fun toggleHabitCompleted(habit: Habit) {
        viewModelScope.launch {
            val updatedHabit = habit.copy(isCompleted = !habit.isCompleted)
            repository.updateHabit(updatedHabit)
        }
    }
}