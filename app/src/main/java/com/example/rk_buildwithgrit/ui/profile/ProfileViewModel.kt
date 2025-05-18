package com.example.rk_buildwithgrit.ui.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.rk_buildwithgrit.data.AppDatabase
import com.example.rk_buildwithgrit.data.UserProfile
import com.example.rk_buildwithgrit.data.UserProfileRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// UI State for Profile Screen
data class ProfileUiState(
    val name: String = "",
    val country: String = "",
    val appUsefulnessFeedback: String = "",
    val consistencyGoals: String = "",
    val isLoading: Boolean = true,
    val isSaved: Boolean = false // To show a temporary saved message
)

open class ProfileViewModel(
    application: Application,
    private val userProfileRepository: UserProfileRepository
) : AndroidViewModel(application) {

    private val _uiState = MutableStateFlow(ProfileUiState())
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    init {
        loadProfile()
    }

    private fun loadProfile() {
        viewModelScope.launch {
            userProfileRepository.getProfile().collectLatest { profile ->
                if (profile != null) {
                    _uiState.update {
                        it.copy(
                            name = profile.name,
                            country = profile.country,
                            appUsefulnessFeedback = profile.appUsefulnessFeedback,
                            consistencyGoals = profile.consistencyGoals,
                            isLoading = false,
                            isSaved = false
                        )
                    }
                } else {
                    // No profile found, use defaults (empty strings), stop loading
                    _uiState.update { it.copy(isLoading = false, isSaved = false) }
                }
            }
        }
    }

    fun onNameChange(newName: String) {
        _uiState.update { it.copy(name = newName, isSaved = false) }
    }

    fun onCountryChange(newCountry: String) {
        _uiState.update { it.copy(country = newCountry, isSaved = false) }
    }

    fun onUsefulnessFeedbackChange(newFeedback: String) {
        _uiState.update { it.copy(appUsefulnessFeedback = newFeedback, isSaved = false) }
    }

    fun onConsistencyGoalsChange(newGoals: String) {
        _uiState.update { it.copy(consistencyGoals = newGoals, isSaved = false) }
    }

    fun saveProfile() {
        viewModelScope.launch {
            val currentProfileState = _uiState.value
            val userProfile = UserProfile(
                id = UserProfile.DEFAULT_PROFILE_ID, // Always use the fixed ID
                name = currentProfileState.name.trim(),
                country = currentProfileState.country.trim(),
                appUsefulnessFeedback = currentProfileState.appUsefulnessFeedback.trim(),
                consistencyGoals = currentProfileState.consistencyGoals.trim()
            )
            userProfileRepository.insertOrUpdateProfile(userProfile)
            _uiState.update { it.copy(isSaved = true) } // Indicate save successful
            // Optionally, reset isSaved after a delay
            // kotlinx.coroutines.delay(2000L)
            // _uiState.update { it.copy(isSaved = false) }
        }
    }
}

// ViewModel Factory for ProfileViewModel
class ProfileViewModelFactory(
    private val application: Application,
    private val userProfileRepository: UserProfileRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ProfileViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return ProfileViewModel(application, userProfileRepository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}