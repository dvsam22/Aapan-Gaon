package com.dv.apna.feature.auth.presentation.event

sealed interface LoginEvent {
    data object GoogleSignInClicked : LoginEvent
    data class GoogleIdTokenReceived(val idToken: String) : LoginEvent
    data class GoogleSignInFailed(val message: String) : LoginEvent
    data object ClearGeneralError : LoginEvent
}
