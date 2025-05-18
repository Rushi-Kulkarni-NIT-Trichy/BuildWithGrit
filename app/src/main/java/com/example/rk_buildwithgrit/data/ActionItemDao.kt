// Filename: ActionItemDao.kt
package com.example.rk_buildwithgrit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionItemDao {

    @Query("SELECT * FROM action_items WHERE date = :date ORDER BY type ASC, isCompleted ASC, id ASC")
    fun getActionItemsForDate(date: String): Flow<List<ActionItem>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertActionItem(item: ActionItem)

    @Update
    suspend fun updateActionItem(item: ActionItem)

    @Query("SELECT * FROM action_items WHERE name = :name AND date = :date AND type = :type LIMIT 1")
    suspend fun getActionItemByNameDateAndType(name: String, date: String, type: ActionType): ActionItem?

    @Query("""
        SELECT name, categoryId 
        FROM action_items 
        WHERE type = 'HABIT' 
        GROUP BY name 
        ORDER BY MAX(id) DESC
    """)
    fun getUniqueDefinedHabitNamesAndCategories(): Flow<List<HabitDefinition>>

    @Query("SELECT DISTINCT name FROM action_items WHERE type = 'HABIT' ORDER BY name ASC")
    fun getAllUniqueHabitActionNames(): Flow<List<String>>

    @Query("SELECT * FROM action_items WHERE type = 'TODO' AND isCompleted = 0 AND date < :todayDate ORDER BY date ASC")
    fun getOverdueIncompleteTodos(todayDate: String): Flow<List<ActionItem>>

    @Query("SELECT * FROM action_items WHERE name = :habitName AND type = 'HABIT' ORDER BY date DESC")
    fun getHabitActionHistory(habitName: String): Flow<List<ActionItem>>
}