package com.dv.apna.feature.home.presentation.event

sealed interface HomeEvent {
    data object Refresh : HomeEvent
    data class UpdateProfileAvatar(val uri: String) : HomeEvent
    data object ClearProfileOnLogout : HomeEvent
    data class DeleteAccount(
        val onSuccess: () -> Unit,
        val onRequiresReauth: () -> Unit,
        val onError: () -> Unit
    ) : HomeEvent
}