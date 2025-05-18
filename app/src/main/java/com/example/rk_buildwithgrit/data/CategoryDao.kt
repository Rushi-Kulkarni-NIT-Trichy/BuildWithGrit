// Filename: CategoryDao.kt
package com.example.rk_buildwithgrit.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface CategoryDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCategories(categories: List<Category>)

    @Query("SELECT * FROM categories ORDER BY categoryName ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE categoryName = :name")
    suspend fun getCategoryByName(name: String): Category?
    @Query("SELECT COUNT(*) FROM categories")
    suspend fun getCategoryCount(): Int
}