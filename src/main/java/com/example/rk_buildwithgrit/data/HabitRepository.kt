package com.example.rk_buildwithgrit.data // Changed

import kotlinx.coroutines.flow.Flow

class HabitRepository(private val habitDao: HabitDao) {

    fun getHabitsForDate(date: String): Flow<List<Habit>> {
        return habitDao.getHabitsForDate(date)
    }

    suspend fun insertHabit(habit: Habit) {
        val existingHabit = habitDao.getHabitByNameAndDate(habit.name, habit.date)
        if (existingHabit == null) {
            habitDao.insertHabit(habit)
        }
    }

    suspend fun updateHabit(habit: Habit) {
        habitDao.updateHabit(habit)
    }
}