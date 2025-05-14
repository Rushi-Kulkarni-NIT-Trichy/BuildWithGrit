package com.example.rk_buildwithgrit.data // Changed

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitDao {
    @Query("SELECT * FROM habits WHERE date = :date ORDER BY id ASC")
    fun getHabitsForDate(date: String): Flow<List<Habit>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertHabit(habit: Habit)

    @Update
    suspend fun updateHabit(habit: Habit)

    @Query("SELECT * FROM habits WHERE name = :name AND date = :date LIMIT 1")
    suspend fun getHabitByNameAndDate(name: String, date: String): Habit?
}