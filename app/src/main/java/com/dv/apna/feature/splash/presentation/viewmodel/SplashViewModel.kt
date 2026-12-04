package com.dv.apna.feature.splash.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.core.navigation.Route
import com.dv.apna.feature.splash.presentation.effect.SplashEffect
import com.dv.apna.feature.splash.presentation.state.SplashState
import com.dv.apna.feature.splash.presentation.event.SplashEvent
import com.google.firebase.auth.FirebaseAuth
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preferenceManager: PreferenceManager,
    private val firebaseAuth: FirebaseAuth,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(SplashState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<SplashEffect>()
    val effect = _effect.asSharedFlow()

    init {
        checkNavigation()
    }

    private fun checkNavigation() {
        viewModelScope.launch {
            // Wait for animations to complete (1200ms) + 1 second additional delay
            delay(2200)
            if (firebaseAuth.currentUser == null) {
                _effect.emit(SplashEffect.NavigateToLogin)
                return@launch
            }

            val splashRoute = try { 
                savedStateHandle.toRoute<Route.Splash>() 
            } catch (e: Exception) { 
                null 
            }
            
            val notificationId = splashRoute?.notificationId
            val notificationType = splashRoute?.notificationType

            if (notificationType?.lowercase() == "home" || notificationType?.lowercase() == "bounce") {
                _effect.emit(SplashEffect.NavigateToHome)
            } else if (!notificationId.isNullOrBlank() || !notificationType.isNullOrBlank()) {
                _effect.emit(SplashEffect.NavigateToNotificationDetails(notificationId ?: "", notificationType))
            } else {
                _effect.emit(SplashEffect.NavigateToHome)
            }
        }
    }

    fun onEvent(event: SplashEvent) {}
}
