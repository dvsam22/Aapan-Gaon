package com.dv.apna.feature.home.presentation.state

import com.dv.apna.core.catalog.data.DefaultServiceCatalog
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.StoredUserProfile
import com.dv.apna.feature.home.domain.model.BannerModel
import com.dv.apna.feature.home.domain.model.HomeModel

data class HomeState(
    val isLoading: Boolean = true,
    val isCategoriesLoading: Boolean = true,
    val banners: List<BannerModel> = emptyList(),
    val serviceCategories: List<ServiceCategoryModel> = DefaultServiceCatalog.categories,
    val data: List<HomeModel> = emptyList(),
    val selectedVillage: String? = null,
    val selectedVillageLat: Double = 0.0,
    val selectedVillageLng: Double = 0.0,
    val userProfile: StoredUserProfile = StoredUserProfile(),
    val isDeletingAccount: Boolean = false,
    val error: UiText? = null
)
