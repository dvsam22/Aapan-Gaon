package com.dv.apna.feature.auth.presentation.state

data class LoginState(
    val isGoogleLoading: Boolean = false,
    val generalError: String? = null
)
