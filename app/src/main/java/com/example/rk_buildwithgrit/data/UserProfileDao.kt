// Filename: UserProfileDao.kt
package com.example.rk_buildwithgrit.data
// ... (Content as provided previously for getProfile and insertOrUpdateProfile)
import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface UserProfileDao {
    @Query("SELECT * FROM user_profile WHERE id = :id")
    fun getProfile(id: Int = UserProfile.DEFAULT_PROFILE_ID): Flow<UserProfile?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateProfile(userProfile: UserProfile)
}