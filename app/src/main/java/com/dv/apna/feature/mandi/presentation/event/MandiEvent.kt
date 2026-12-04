package com.dv.apna.feature.mandi.presentation.event

sealed interface MandiEvent {
    data object BackClick : MandiEvent
    data object TodayMarketClick : MandiEvent
    data object LocalBuyersClick : MandiEvent
    data class CategoryClick(val categoryId: String, val title: String) : MandiEvent
    data class CallClick(val phone: String) : MandiEvent
}
