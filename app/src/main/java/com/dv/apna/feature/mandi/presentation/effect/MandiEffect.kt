package com.dv.apna.feature.mandi.presentation.effect

sealed interface MandiEffect {
    data object NavigateBack : MandiEffect
    data object NavigateToTodayMarket : MandiEffect
    data object NavigateToLocalBuyers : MandiEffect
    data class NavigateToCategory(val categoryId: String, val title: String) : MandiEffect
    data class DialPhone(val phone: String) : MandiEffect
}
