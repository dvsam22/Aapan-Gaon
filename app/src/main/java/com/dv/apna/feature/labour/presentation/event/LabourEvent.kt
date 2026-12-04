package com.dv.apna.feature.labour.presentation.event

sealed interface LabourEvent {
    data object BackClick : LabourEvent
    data object Refresh : LabourEvent
}
