package com.dv.apna.feature.profile.presentation.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.profile.data.UserProfileRepository
import com.dv.apna.feature.profile.presentation.effect.EditProfileEffect
import com.dv.apna.feature.profile.presentation.event.EditProfileEvent
import com.dv.apna.feature.profile.presentation.state.EditProfileState
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager,
    private val firebaseAuth: FirebaseAuth,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(EditProfileState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<EditProfileEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadInitialProfile()
    }

    private fun loadInitialProfile() {
        viewModelScope.launch {
            userProfileRepository.syncProfileFromCloud()
            val stored = preferenceManager.userProfile.firstOrNull()
            val authUser = firebaseAuth.currentUser
            val authParts = authUser?.displayName?.trim()
                ?.takeIf { it.isNotEmpty() }
                ?.split(" ", limit = 2)
                .orEmpty()

            val firstName = stored?.firstName?.takeIf { it.isNotBlank() }
                ?: authParts.getOrNull(0).orEmpty()
            val lastName = stored?.lastName?.takeIf { it.isNotBlank() }
                ?: authParts.getOrNull(1).orEmpty()
            val email = stored?.email?.takeIf { it.isNotBlank() }
                ?: authUser?.email.orEmpty()
            val gender = stored?.gender.orEmpty()
            val avatarUri = stored?.avatarUri ?: authUser?.photoUrl?.toString()

            _state.update {
                it.copy(
                    firstName = firstName,
                    lastName = lastName,
                    email = email,
                    gender = gender,
                    avatarUri = avatarUri,
                    initialFirstName = firstName.trim(),
                    initialLastName = lastName.trim(),
                    initialEmail = email.trim(),
                    initialGender = gender.trim(),
                    initialAvatarUri = avatarUri
                )
            }
        }
    }

    fun onEvent(event: EditProfileEvent) {
        when (event) {
            is EditProfileEvent.FirstNameChanged -> {
                _state.update { it.copy(firstName = event.value) }
            }

            is EditProfileEvent.LastNameChanged -> {
                _state.update { it.copy(lastName = event.value) }
            }

            is EditProfileEvent.EmailChanged -> {
                _state.update { it.copy(email = event.value) }
            }

            is EditProfileEvent.GenderSelected -> {
                _state.update { it.copy(gender = event.value) }
            }

            is EditProfileEvent.AvatarSelected -> {
                _state.update { it.copy(avatarUri = event.uri) }
            }

            EditProfileEvent.SaveClicked -> saveProfile()
        }
    }

    private fun saveProfile() {
        val current = _state.value
        if (!current.canSaveChanges) return

        viewModelScope.launch {
            _state.update { it.copy(isSaving = true) }
            userProfileRepository.saveProfile(
                firstName = current.firstName,
                lastName = current.lastName,
                email = current.email,
                gender = current.gender,
                avatarUri = current.avatarUri
            )
            _state.update { it.copy(isSaving = false) }
            _effect.emit(EditProfileEffect.ProfileSaved)
        }
    }
}
