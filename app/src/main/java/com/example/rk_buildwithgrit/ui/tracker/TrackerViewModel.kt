package com.example.rk_buildwithgrit.ui.tracker

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel // For ViewModelProvider.Factory
import androidx.lifecycle.ViewModelProvider // For ViewModelProvider.Factory
import androidx.lifecycle.viewModelScope
import com.example.rk_buildwithgrit.data.ActionItem // Using ActionItem
import com.example.rk_buildwithgrit.data.ActionItemDao // Using ActionItemDao
import com.example.rk_buildwithgrit.data.AppDatabase
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import java.text.ParseException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class HabitTrackRecord(
    val habitName: String,
    val totalEntries: Int = 0,
    val completedEntries: Int = 0,
    val currentStreak: Int = 0,
    val longestStreak: Int = 0,
    val completionRate: Float = 0f
)

open class TrackerViewModel(
    application: Application, // Keep application for AndroidViewModel if context is needed elsewhere
    private val actionItemDao: ActionItemDao // Injected DAO
) : AndroidViewModel(application) {

    open val uniqueHabitNames: StateFlow<List<String>> = actionItemDao.getAllUniqueHabitActionNames() // Uses DAO directly
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000L),
            initialValue = emptyList()
        )

    private val _selectedHabitName = MutableStateFlow<String?>(null)
    open val selectedHabitName: StateFlow<String?> = _selectedHabitName.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    open val selectedHabitTrackRecord: StateFlow<HabitTrackRecord?> = _selectedHabitName.flatMapLatest { name ->
        if (name == null) {
            flowOf(null)
        } else {
            actionItemDao.getHabitActionHistory(name).map { history -> // history is List<ActionItem>
                if (history.isEmpty()) {
                    HabitTrackRecord(habitName = name) // No entries for this habit yet
                } else {
                    val completedCount = history.count { it.isCompleted }
                    val totalCount = history.size
                    val rate = if (totalCount > 0) completedCount.toFloat() / totalCount.toFloat() else 0f

                    val (currentStreak, longestStreak) = calculateStreaks(history)

                    HabitTrackRecord(
                        habitName = name,
                        totalEntries = totalCount,
                        completedEntries = completedCount,
                        completionRate = rate,
                        currentStreak = currentStreak,
                        longestStreak = longestStreak
                    )
                }
            }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000L),
        initialValue = null
    )

    open fun selectHabit(habitName: String?) {
        _selectedHabitName.value = habitName
    }

    private fun calculateStreaks(history: List<ActionItem>): Pair<Int, Int> {
        if (history.isEmpty()) return Pair(0, 0)

        val dateParser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

        // Map to Pair<Calendar, Boolean> and sort MOST RECENT FIRST for current streak calculation
        val processedHistoryRecentFirst = history.mapNotNull { item ->
            parseDateToCalendar(item.date, dateParser)?.let { cal -> Pair(cal, item.isCompleted) }
        }.sortedByDescending { it.first }

        if (processedHistoryRecentFirst.isEmpty()) return Pair(0, 0)

        // Calculate Longest Streak
        var longestStreak = 0
        var currentProcessingStreak = 0
        var previousDayCalendar: Calendar? = null
        // Iterate OLDEST TO NEWEST for easier longest streak building
        for ((dayCalendar, isCompleted) in processedHistoryRecentFirst.reversed()) {
            if (isCompleted) {
                if (previousDayCalendar == null || !isConsecutiveDay(previousDayCalendar, dayCalendar)) {
                    // If first completed in sequence or streak was broken
                    currentProcessingStreak = 1
                } else { // Is consecutive to last completed day
                    currentProcessingStreak++
                }
            } else { // Not completed, streak broken
                currentProcessingStreak = 0
            }
            if (currentProcessingStreak > longestStreak) {
                longestStreak = currentProcessingStreak
            }
            previousDayCalendar = dayCalendar // Update for next iteration
        }

        // Calculate Current Streak (from most recent entries)
        var currentStreak = 0
        var expectedDate = Calendar.getInstance() // Start checking from today

        for ((dayCalendar, isCompleted) in processedHistoryRecentFirst) { // Iterating most recent first
            if (isSameDay(dayCalendar, expectedDate)) {
                if (isCompleted) {
                    currentStreak++
                    expectedDate.add(Calendar.DAY_OF_YEAR, -1) // Move to check for yesterday
                } else {
                    break // Streak broken if today/yesterday was not complete
                }
            } else if (dayCalendar.before(expectedDate)) {
                // We've encountered a logged day that is older than the current expectedDate,
                // meaning there was a gap (unlogged day(s)), so the current streak from today is broken.
                break
            }
            // If dayCalendar is after expectedDate (e.g. future date), ignore or break too.
        }
        return Pair(currentStreak, longestStreak)
    }

    private fun parseDateToCalendar(dateString: String, formatter: SimpleDateFormat): Calendar? {
        return try {
            val date: Date = formatter.parse(dateString) ?: return null
            Calendar.getInstance().apply { time = date }
        } catch (e: ParseException) {
            // Log.e("TrackerViewModel", "Date parsing error: $dateString", e)
            null
        }
    }

    private fun isSameDay(cal1: Calendar, cal2: Calendar): Boolean {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
    }

    // Checks if day2 is exactly one day after day1
    private fun isConsecutiveDay(day1: Calendar, day2: Calendar): Boolean {
        val tempCal = day1.clone() as Calendar
        tempCal.add(Calendar.DAY_OF_YEAR, 1)
        return isSameDay(tempCal, day2)
    }
}

class TrackerViewModelFactory(
    private val application: Application,
    private val actionItemDao: ActionItemDao // Expects ActionItemDao
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TrackerViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return TrackerViewModel(application, actionItemDao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}