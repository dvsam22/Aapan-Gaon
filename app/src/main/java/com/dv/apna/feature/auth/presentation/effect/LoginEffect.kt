package com.dv.apna.feature.auth.presentation.effect

sealed interface LoginEffect {
    data object NavigateToHome : LoginEffect
    data object LaunchGoogleSignIn : LoginEffect
    data class ShowMessage(val message: String) : LoginEffect
}
