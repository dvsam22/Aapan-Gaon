package com.dv.apna.feature.profile.presentation.effect

sealed interface EditProfileEffect {
    data object ProfileSaved : EditProfileEffect
}
