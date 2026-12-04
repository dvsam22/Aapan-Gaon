package com.dv.apna.core.catalog.data.model

import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class ServiceCategoryDto(
    val id: String = "",
    val title: String = "",
    val iconKey: String = "",
    val iconUrl: String? = null,
    val order: Int = 0,
    val layoutType: String = "staggered",
    val routeKey: String = "dynamic_hub",
    val isActive: Boolean = true,
    val subCategories: List<ServiceSubCategoryDto> = emptyList()
) {
    fun toDomain(docId: String): ServiceCategoryModel {
        val resolvedId = id.ifBlank { docId }
        return ServiceCategoryModel(
            id = resolvedId,
            title = title,
            iconKey = iconKey.ifBlank { resolvedId },
            iconUrl = iconUrl?.takeIf { it.isNotBlank() },
            order = order,
            layoutType = layoutType.ifBlank { "staggered" },
            routeKey = routeKey.ifBlank { "dynamic_hub" },
            isActive = isActive,
            subCategories = subCategories
                .filter { it.isActive && it.title.isNotBlank() }
                .sortedBy { it.order }
                .map { it.toDomain() }
        )
    }
}

@IgnoreExtraProperties
data class ServiceSubCategoryDto(
    val id: String = "",
    val title: String = "",
    val subtitle: String = "",
    val iconKey: String = "",
    val iconUrl: String? = null,
    val order: Int = 0,
    val routeKey: String? = null,
    val collectionName: String? = null,
    val isActive: Boolean = true
) {
    fun toDomain(): ServiceSubCategoryModel {
        return ServiceSubCategoryModel(
            id = id,
            title = title,
            subtitle = subtitle,
            iconKey = iconKey.ifBlank { id },
            iconUrl = iconUrl?.takeIf { it.isNotBlank() },
            order = order,
            routeKey = routeKey?.takeIf { it.isNotBlank() },
            collectionName = collectionName?.takeIf { it.isNotBlank() },
            isActive = isActive
        )
    }
}
