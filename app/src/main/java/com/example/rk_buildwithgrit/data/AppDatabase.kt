// Filename: AppDatabase.kt
package com.example.rk_buildwithgrit.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [ActionItem::class, UserProfile::class, Category::class],
    version = 4, // INCREMENTED to reflect all schema changes
    exportSchema = false
)
@TypeConverters(ActionTypeConverter::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun actionItemDao(): ActionItemDao
    abstract fun userProfileDao(): UserProfileDao
    abstract fun categoryDao(): CategoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "rk_build_with_grit_db"
                )
                    .addCallback(AppDatabaseCallback(context.applicationContext)) // Pass application context
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(private val context: Context) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    prePopulateCategories(database.categoryDao())
                }
            }
        }
        // Also consider onOpen if you want to ensure categories are there after destructive migration
        override fun onOpen(db: SupportSQLiteDatabase) {
            super.onOpen(db)
            INSTANCE?.let { database ->
                CoroutineScope(Dispatchers.IO).launch {
                    // Check if categories are empty before populating to avoid duplicates on every open
                    if (database.categoryDao().getCategoryCount() == 0) {
                        prePopulateCategories(database.categoryDao())
                    }
                }
            }
        }

        suspend fun prePopulateCategories(categoryDao: CategoryDao) {
            val predefinedCategories = listOf(
                Category("Personal Growth"),
                Category("Fitness & Wellness"),
                Category("Self-Care & Mindfulness"),
                Category("Learning & Skills"),
                Category("Work & Productivity"),
                Category("Home & Organization"),
                Category("Finance")
            )
            categoryDao.insertCategories(predefinedCategories)
        }
    }
}
// Add a utility count method to CategoryDao for the onOpen check:
// In CategoryDao.kt:
// @Query("SELECT COUNT(*) FROM categories")
// suspend fun getCategoryCount(): Int