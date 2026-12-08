package com.dv.apna.feature.mandi.presentation.state

import com.dv.apna.core.common.UiText
import com.dv.apna.feature.mandi.domain.model.LocalBuyerModel
import com.dv.apna.feature.mandi.domain.model.MarketPriceModel

data class MandiState(
    val isLoading: Boolean = true,
    val isMarketPricesLoading: Boolean = true,
    val isLocalBuyersLoading: Boolean = true,
    val isCategoryLoading: Boolean = true,
    val activeCategoryId: String = "",
    val marketPrices: List<MarketPriceModel> = emptyList(),
    val localBuyers: List<LocalBuyerModel> = emptyList(),
    val categoryBuyers: List<LocalBuyerModel> = emptyList(),
    val error: UiText? = null
)
