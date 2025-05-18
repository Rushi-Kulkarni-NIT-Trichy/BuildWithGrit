// Filename: ActionItem.kt
package com.example.rk_buildwithgrit.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class ActionType {
    HABIT, // Daily recurring
    TODO   // One-off for a specific date
}

@Entity(
    tableName = "action_items",
    foreignKeys = [ForeignKey(
        entity = Category::class,
        parentColumns = ["categoryName"],
        childColumns = ["categoryId"],
        onDelete = ForeignKey.SET_NULL
    )],
    indices = [Index(value = ["categoryId"])]
)
data class ActionItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val name: String,
    var isCompleted: Boolean = false,
    val date: String,
    val type: ActionType,
    val categoryId: String? = null,
    val originalHabitId: Int? = null
)