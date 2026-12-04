package com.dv.apna.feature.labour.presentation.effect

sealed interface LabourEffect {
    data object NavigateBack : LabourEffect
}
