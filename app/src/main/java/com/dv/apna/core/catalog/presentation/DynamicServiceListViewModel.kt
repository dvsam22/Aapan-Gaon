package com.dv.apna.core.catalog.presentation

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.dv.apna.core.catalog.domain.model.DynamicServiceItem
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import com.dv.apna.core.common.Resource
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.core.navigation.Route
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import javax.inject.Inject

data class DynamicServiceListState(
    val categoryId: String = "",
    val subCategoryId: String = "",
    val title: String = "",
    val isLoading: Boolean = true,
    val items: List<DynamicServiceItem> = emptyList(),
    val error: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class DynamicServiceListViewModel @Inject constructor(
    private val savedStateHandle: SavedStateHandle,
    private val serviceCatalogRepository: ServiceCatalogRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val route: Route.DynamicServiceList = savedStateHandle.toRoute()

    private val _state = MutableStateFlow(
        DynamicServiceListState(
            categoryId = route.categoryId,
            subCategoryId = route.subCategoryId,
            title = route.title
        )
    )
    val state = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        fetchServices()
    }

    fun refresh() {
        fetchServices()
    }

    private fun fetchServices() {
        loadJob?.cancel()
        loadJob = combine(
            preferenceManager.villageId,
            preferenceManager.languageCode
        ) { villageId, _ ->
            villageId ?: ""
        }.flatMapLatest { villageId ->
            serviceCatalogRepository.getDynamicServices(
                villageId = villageId,
                categoryId = route.categoryId,
                subCategoryId = route.subCategoryId,
                collectionName = route.collectionName
            )
        }.onEach { result ->
            when (result) {
                is Resource.Loading -> _state.update { it.copy(isLoading = true, error = null) }
                is Resource.Success -> _state.update {
                    it.copy(
                        isLoading = false,
                        items = result.data ?: emptyList(),
                        error = null
                    )
                }
                is Resource.Error -> _state.update {
                    it.copy(
                        isLoading = false,
                        error = result.message ?: "Unable to load services"
                    )
                }
            }
        }.launchIn(viewModelScope)
    }
}
