// Filename: Category.kt
package com.example.rk_buildwithgrit.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey
    val categoryName: String
)