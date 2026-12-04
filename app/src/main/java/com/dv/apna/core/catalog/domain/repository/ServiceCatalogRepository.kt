package com.dv.apna.core.catalog.domain.repository

import com.dv.apna.core.catalog.domain.model.DynamicServiceItem
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.common.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

interface ServiceCatalogRepository {
    val categories: StateFlow<List<ServiceCategoryModel>>
    val hasLoadedCategories: Boolean
    fun observeCategories(): Flow<List<ServiceCategoryModel>>
    fun observeCategory(categoryId: String): Flow<ServiceCategoryModel?>
    fun getDynamicServices(
        villageId: String,
        categoryId: String,
        subCategoryId: String,
        collectionName: String?
    ): Flow<Resource<List<DynamicServiceItem>>>
}
