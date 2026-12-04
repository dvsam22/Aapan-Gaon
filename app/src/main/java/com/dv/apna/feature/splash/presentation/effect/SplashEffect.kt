package com.dv.apna.feature.splash.presentation.effect

sealed interface SplashEffect {
    data object NavigateToHome : SplashEffect
    data object NavigateToLogin : SplashEffect
    data class NavigateToNotificationDetails(val id: String, val type: String?) : SplashEffect
}
