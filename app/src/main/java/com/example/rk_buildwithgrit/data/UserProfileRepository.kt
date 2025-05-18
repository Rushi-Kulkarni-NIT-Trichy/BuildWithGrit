// Filename: UserProfileRepository.kt
package com.example.rk_buildwithgrit.data
// ... (Content as provided previously)
import kotlinx.coroutines.flow.Flow

class UserProfileRepository(private val userProfileDao: UserProfileDao) {
    fun getProfile(): Flow<UserProfile?> {
        return userProfileDao.getProfile()
    }
    suspend fun insertOrUpdateProfile(userProfile: UserProfile) {
        userProfileDao.insertOrUpdateProfile(userProfile)
    }
}