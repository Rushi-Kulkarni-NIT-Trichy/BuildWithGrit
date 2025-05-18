// Filename: UserProfile.kt
package com.example.rk_buildwithgrit.data
// ... (Content as provided previously, with DEFAULT_PROFILE_ID)
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfile(
    @PrimaryKey
    val id: Int = DEFAULT_PROFILE_ID,
    val name: String = "",
    val country: String = "",
    val appUsefulnessFeedback: String = "",
    val consistencyGoals: String = ""
) {
    companion object {
        const val DEFAULT_PROFILE_ID = 1
    }
}