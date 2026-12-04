package com.dv.apna.core.catalog.presentation

import androidx.lifecycle.ViewModel
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class DynamicHubViewModel @Inject constructor(
    private val serviceCatalogRepository: ServiceCatalogRepository
) : ViewModel() {

    val categories: StateFlow<List<ServiceCategoryModel>> = serviceCatalogRepository.categories

    fun observeCategory(categoryId: String): Flow<ServiceCategoryModel?> {
        return serviceCatalogRepository.observeCategory(categoryId)
    }
}
