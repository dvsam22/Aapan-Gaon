package com.dv.apna.feature.home.presentation.event

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data class UpdateProfileAvatar(val uri: String) : HomeEvent
    data object ClearProfileOnLogout : HomeEvent
}