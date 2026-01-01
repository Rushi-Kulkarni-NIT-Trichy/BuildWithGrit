// Filename: ActionItemDao.kt
// Data access object (DAO) for the ActionItem entity
package com.example.rk_buildwithgrit.data

import androidx.room.Dao
import androidx.room.Delete // Import the Delete annotation
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ActionItemDao {

    @Query("SELECT * FROM action_items WHERE date = :date ORDER BY type ASC, isCompleted ASC, id ASC")
    fun getActionItemsForDate(date: String): Flow<List<ActionItem>> // Flow for real-time updates

    @Insert(onConflict = OnConflictStrategy.IGNORE) // Ignore if the item already exists
    suspend fun insertActionItem(item: ActionItem)

    @Update
    suspend fun updateActionItem(item: ActionItem) //

    @Delete // Add this annotation and function
    suspend fun delete(item: ActionItem) // This function will be called from your repository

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

    @Query("SELECT DISTINCT name FROM action_items WHERE type = 'HABIT' ORDER BY name ASC") // Get unique habit names
    fun getAllUniqueHabitActionNames(): Flow<List<String>>

    @Query("SELECT * FROM action_items WHERE type = 'TODO' AND isCompleted = 0 AND date < :todayDate ORDER BY date ASC") // Incomplete and overdue
    fun getOverdueIncompleteTodos(todayDate: String): Flow<List<ActionItem>>

    @Query("SELECT * FROM action_items WHERE name = :habitName AND type = 'HABIT' ORDER BY date DESC") // Get habit action history
    fun getHabitActionHistory(habitName: String): Flow<List<ActionItem>>
}