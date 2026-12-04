package com.dv.apna.feature.profile.presentation.state

data class EditProfileState(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val gender: String = "",
    val avatarUri: String? = null,
    val initialFirstName: String = "",
    val initialLastName: String = "",
    val initialEmail: String = "",
    val initialGender: String = "",
    val initialAvatarUri: String? = null,
    val isSaving: Boolean = false
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")

    val hasChanges: Boolean
        get() = firstName.trim() != initialFirstName ||
            lastName.trim() != initialLastName ||
            email.trim() != initialEmail ||
            gender.trim() != initialGender ||
            avatarUri != initialAvatarUri

    val canSaveChanges: Boolean
        get() = !isSaving && firstName.isNotBlank() && hasChanges
}
