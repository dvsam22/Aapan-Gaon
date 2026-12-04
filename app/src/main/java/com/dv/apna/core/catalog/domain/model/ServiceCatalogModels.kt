package com.dv.apna.core.catalog.domain.model

data class ServiceCategoryModel(
    val id: String,
    val title: String,
    val iconKey: String,
    val iconUrl: String? = null,
    val order: Int = 0,
    val layoutType: String = "staggered",
    val routeKey: String = "dynamic_hub",
    val isActive: Boolean = true,
    val subCategories: List<ServiceSubCategoryModel> = emptyList()
)

data class ServiceSubCategoryModel(
    val id: String,
    val title: String,
    val iconKey: String,
    val iconUrl: String? = null,
    val order: Int = 0,
    val routeKey: String? = null,
    val collectionName: String? = null,
    val isActive: Boolean = true,
    val subtitle: String = ""
)
