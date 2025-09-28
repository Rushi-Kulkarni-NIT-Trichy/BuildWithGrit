// Filename: ActionItemRepository.kt
package com.example.rk_buildwithgrit.data

import kotlinx.coroutines.flow.Flow

class ActionItemRepository(private val actionItemDao: ActionItemDao) {

    fun getActionItemsForDate(date: String): Flow<List<ActionItem>> {
        return actionItemDao.getActionItemsForDate(date)
    }

    suspend fun insertActionItem(item: ActionItem) {
        val existingItem = actionItemDao.getActionItemByNameDateAndType(item.name, item.date, item.type)
        if (existingItem == null || item.type == ActionType.TODO) {
            actionItemDao.insertActionItem(item)
        }
    }

    suspend fun updateActionItem(item: ActionItem) {
        actionItemDao.updateActionItem(item)
    }
    suspend fun deleteActionItem(item: ActionItem) { // Add this function
        actionItemDao.delete(item)
    }


    fun getUniqueDefinedHabitNamesAndCategories(): Flow<List<HabitDefinition>> {
        return actionItemDao.getUniqueDefinedHabitNamesAndCategories()
    }

    fun getOverdueIncompleteTodos(todayDate: String): Flow<List<ActionItem>> {
        return actionItemDao.getOverdueIncompleteTodos(todayDate)
    }

    suspend fun getActionItemByNameDateAndType(name: String, date: String, type: ActionType): ActionItem? {
        return actionItemDao.getActionItemByNameDateAndType(name, date, type)
    }

    fun getAllUniqueHabitActionNames(): Flow<List<String>> { // For TrackerViewModel
        return actionItemDao.getAllUniqueHabitActionNames()
    }

    fun getHabitActionHistory(habitName: String): Flow<List<ActionItem>> { // For TrackerViewModel
        return actionItemDao.getHabitActionHistory(habitName)
    }
}