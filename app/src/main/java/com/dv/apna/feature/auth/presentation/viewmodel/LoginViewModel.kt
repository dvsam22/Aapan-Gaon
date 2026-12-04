package com.dv.apna.feature.auth.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.feature.auth.presentation.effect.LoginEffect
import com.dv.apna.feature.auth.presentation.event.LoginEvent
import com.dv.apna.feature.auth.presentation.state.LoginState
import com.dv.apna.feature.profile.data.UserProfileRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val userProfileRepository: UserProfileRepository
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<LoginEffect>()
    val effect = _effect.asSharedFlow()

    fun onEvent(event: LoginEvent) {
        when (event) {
            LoginEvent.GoogleSignInClicked -> {
                viewModelScope.launch {
                    _state.update { it.copy(isGoogleLoading = true, generalError = null) }
                    _effect.emit(LoginEffect.LaunchGoogleSignIn)
                }
            }

            is LoginEvent.GoogleIdTokenReceived -> signInWithGoogle(event.idToken)

            is LoginEvent.GoogleSignInFailed -> {
                _state.update { it.copy(isGoogleLoading = false, generalError = event.message) }
                viewModelScope.launch {
                    _effect.emit(LoginEffect.ShowMessage(event.message))
                }
            }

            LoginEvent.ClearGeneralError -> {
                _state.update { it.copy(generalError = null) }
            }
        }
    }

    private fun signInWithGoogle(idToken: String) {
        viewModelScope.launch {
            _state.update { it.copy(isGoogleLoading = true, generalError = null) }
            try {
                val credential = GoogleAuthProvider.getCredential(idToken, null)
                firebaseAuth.signInWithCredential(credential).await()
                userProfileRepository.syncProfileFromCloud()
                _state.update { it.copy(isGoogleLoading = false) }
                _effect.emit(LoginEffect.NavigateToHome)
            } catch (e: Exception) {
                val message = e.localizedMessage ?: "Google Sign-In failed"
                _state.update { it.copy(isGoogleLoading = false, generalError = message) }
                _effect.emit(LoginEffect.ShowMessage(message))
            }
        }
    }
}
