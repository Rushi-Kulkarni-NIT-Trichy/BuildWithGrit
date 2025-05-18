package com.example.rk_buildwithgrit.ui.profile

import android.app.Application
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.rk_buildwithgrit.R // For stringResource
import com.example.rk_buildwithgrit.data.AppDatabase
import com.example.rk_buildwithgrit.data.UserProfile // For FakeUserProfileDao & data model
import com.example.rk_buildwithgrit.data.UserProfileDao
import com.example.rk_buildwithgrit.data.UserProfileRepository
import com.example.rk_buildwithgrit.ui.theme.RkBuildWithGritTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow // For FakeUserProfileDao
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    modifier: Modifier = Modifier,
    profileViewModel: ProfileViewModel = viewModel(
        factory = ProfileViewModelFactory(
            LocalContext.current.applicationContext as Application,
            UserProfileRepository(AppDatabase.getDatabase(LocalContext.current.applicationContext).userProfileDao())
        )
    )
) {
    val uiState by profileViewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    LaunchedEffect(uiState.isSaved) {
        if (uiState.isSaved) {
            snackbarHostState.showSnackbar(
                message = "Profile Saved!",
                duration = SnackbarDuration.Short
            )
            focusManager.clearFocus() // Clear focus after saving
            // ViewModel should ideally have a way to reset `isSaved` after Snackbar is shown
            // profileViewModel.resetSavedConfirmation()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { scaffoldPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(scaffoldPadding)
                .verticalScroll(scrollState)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (uiState.isLoading) {
                CircularProgressIndicator()
            } else {
                Text("My Profile", style = MaterialTheme.typography.headlineSmall)

                OutlinedTextField(
                    value = uiState.name,
                    onValueChange = profileViewModel::onNameChange,
                    label = { Text("Name (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = uiState.country,
                    onValueChange = profileViewModel::onCountryChange,
                    label = { Text("Country (Optional)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = uiState.appUsefulnessFeedback,
                    onValueChange = profileViewModel::onUsefulnessFeedbackChange,
                    label = { Text("How useful is this app for you?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next)
                )

                OutlinedTextField(
                    value = uiState.consistencyGoals,
                    onValueChange = profileViewModel::onConsistencyGoalsChange,
                    label = { Text("What are you trying to be consistent with?") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3,
                    maxLines = 5,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done)
                )

                Button(
                    onClick = {
                        profileViewModel.saveProfile()
                    },
                    modifier = Modifier.fillMaxWidth(0.8f)
                ) {
                    Text("Save Profile")
                }

                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    "A Guide to Consistency",
                    style = MaterialTheme.typography.titleLarge,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = stringResource(id = R.string.consistency_guide_text),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Justify
                )
                Spacer(modifier = Modifier.height(16.dp)) // Space at the very bottom
            }
        }
    }
}

// Fake UserProfileDao for previews (ensure this is the version you are using)
class FakeUserProfileDao(private var profile: UserProfile? = UserProfile()) : UserProfileDao {
    private val flow = MutableStateFlow(profile) // Requires kotlinx.coroutines.flow.MutableStateFlow
    override fun getProfile(id: Int): Flow<UserProfile?> = flow
    override suspend fun insertOrUpdateProfile(userProfile: UserProfile) {
        this.profile = userProfile
        flow.value = userProfile
    }
}

@Preview(showBackground = true, name = "Profile Screen Empty")
@Composable
fun ProfileScreenEmptyPreview() {
    RkBuildWithGritTheme {
        Surface {
            val app = LocalContext.current.applicationContext as Application
            val fakeDao = FakeUserProfileDao(null)
            val repo = UserProfileRepository(fakeDao)
            ProfileScreen(profileViewModel = remember { ProfileViewModel(app, repo) }) // Requires androidx.compose.runtime.remember
        }
    }
}

@Preview(showBackground = true, name = "Profile Screen With Data")
@Composable
fun ProfileScreenWithDataPreview() {
    RkBuildWithGritTheme {
        Surface {
            val app = LocalContext.current.applicationContext as Application
            val initialProfile = UserProfile(
                name = "Rk",
                country = "Gritland",
                appUsefulnessFeedback = "Very useful!",
                consistencyGoals = "Daily coding, reading"
            )
            val fakeDao = FakeUserProfileDao(initialProfile)
            val repo = UserProfileRepository(fakeDao)
            val previewViewModel = remember { ProfileViewModel(app, repo) } // Requires androidx.compose.runtime.remember
            ProfileScreen(profileViewModel = previewViewModel)
        }
    }
}