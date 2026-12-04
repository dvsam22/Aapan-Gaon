package com.dv.apna.feature.profile.presentation.event

sealed interface EditProfileEvent {
    data class FirstNameChanged(val value: String) : EditProfileEvent
    data class LastNameChanged(val value: String) : EditProfileEvent
    data class EmailChanged(val value: String) : EditProfileEvent
    data class GenderSelected(val value: String) : EditProfileEvent
    data class AvatarSelected(val uri: String) : EditProfileEvent
    data object SaveClicked : EditProfileEvent
}
