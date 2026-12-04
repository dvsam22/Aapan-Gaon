package com.dv.apna.feature.labour.presentation.state

import com.dv.apna.core.common.UiText
import com.dv.apna.feature.labour.domain.model.LabourDetails

data class LabourState(
    val isLoading: Boolean = true,
    val error: UiText? = null,
    val selectedCategory: String = "",
    val selectedCategoryTitle: UiText? = null,
    val labourDetails: List<LabourDetails> = emptyList()
)
