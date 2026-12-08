package com.dv.apna.feature.home.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import com.dv.apna.core.common.Resource
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.home.domain.model.BannerModel
import com.dv.apna.feature.home.domain.usecase.GetBannersUseCase
import com.dv.apna.feature.home.presentation.effect.HomeEffect
import com.dv.apna.feature.home.presentation.event.HomeEvent
import com.dv.apna.feature.home.presentation.state.HomeState
import com.dv.apna.feature.language.domain.usecase.GetVillagesUseCase
import com.dv.apna.feature.profile.data.UserProfileRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.dv.apna.R
import javax.inject.Inject
import com.dv.apna.feature.language.domain.model.VillageModel
import kotlinx.coroutines.flow.flowOf

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getBannersUseCase: GetBannersUseCase,
    private val getVillagesUseCase: GetVillagesUseCase,
    private val serviceCatalogRepository: ServiceCatalogRepository,
    private val userProfileRepository: UserProfileRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(
        HomeState(
            isCategoriesLoading = !serviceCatalogRepository.hasLoadedCategories,
            serviceCategories = serviceCatalogRepository.categories.value
        )
    )
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<HomeEffect>()
    val effect = _effect.asSharedFlow()

    private var bannerJob: Job? = null

    init {
        observeVillage()
        observeUserProfile()
        observeServiceCatalog()
        fetchBanners()
    }

    private fun observeServiceCatalog() {
        viewModelScope.launch {
            serviceCatalogRepository.observeCategories().collectLatest { categories ->
                _state.update {
                    it.copy(
                        serviceCategories = categories,
                        isCategoriesLoading = false
                    )
                }
            }
        }
    }

    private fun observeUserProfile() {
        viewModelScope.launch {
            userProfileRepository.syncProfileFromCloud()
        }
        viewModelScope.launch {
            preferenceManager.userProfile.collectLatest { profile ->
                _state.update { it.copy(userProfile = profile) }
            }
        }
    }

    private fun observeVillage() {
        viewModelScope.launch {
            combine(
                preferenceManager.villageId,
                preferenceManager.villageName,
                preferenceManager.languageCode,
                getVillagesUseCase()
            ) { savedId, savedName, langCode, villagesResource ->
                val blockId = PreferenceManager.resolveBlockId(savedId)
                val villages = (villagesResource as? Resource.Success<*>)?.data as? List<VillageModel>
                val block = villages?.find { it.id == blockId } ?: villages?.firstOrNull()

                if (block != null) {
                    Triple(block.villageName, block.lat, block.lng)
                } else {
                    val fallbackName = if (savedId != null && savedId == blockId && !savedName.isNullOrBlank()) {
                        savedName
                    } else {
                        PreferenceManager.defaultBlockName(langCode)
                    }
                    Triple(fallbackName, 27.00, 83.42)
                }
            }.collectLatest { (name, lat, lng) ->
                if (name.isNotEmpty()) {
                    _state.update {
                        it.copy(
                            selectedVillage = name,
                            selectedVillageLat = lat,
                            selectedVillageLng = lng
                        )
                    }
                }
            }
        }
    }

    private fun fetchBanners() {
        bannerJob?.cancel()
        bannerJob = viewModelScope.launch {
            combine(
                preferenceManager.villageId,
                preferenceManager.languageCode
            ) { villageId, languageCode ->
                villageId to languageCode
            }.flatMapLatest { (villageId, _) ->
                val blockId = PreferenceManager.resolveBlockId(villageId)
                getBannersUseCase(blockId)
            }.collectLatest { result ->
                when (result) {
                    is Resource.Success<*> -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                error = null,
                                banners = result.data as? List<BannerModel> ?: emptyList()
                            )
                        }
                    }
                    is Resource.Error<*> -> {
                        val errorMessage = if (result.message == "Village not selected") {
                            UiText.StringResource(R.string.error_village_not_selected)
                        } else {
                            UiText.DynamicString(result.message ?: "An error occurred")
                        }
                        _state.update { it.copy(isLoading = false, error = errorMessage) }
                    }
                    is Resource.Loading<*> -> {
                        _state.update { it.copy(isLoading = true, error = null) }
                    }
                }
            }
        }
    }

    fun onEvent(event: HomeEvent) {
        when (event) {
            is HomeEvent.Refresh -> fetchBanners()
            is HomeEvent.UpdateProfileAvatar -> {
                viewModelScope.launch {
                    userProfileRepository.uploadAndSaveAvatar(event.uri)
                }
            }
            HomeEvent.ClearProfileOnLogout -> {
                viewModelScope.launch {
                    userProfileRepository.clearLocalProfile()
                }
            }
            is HomeEvent.DeleteAccount -> {
                if (_state.value.isDeletingAccount) return
                viewModelScope.launch {
                    _state.update { it.copy(isDeletingAccount = true) }
                    when (userProfileRepository.deleteAccount()) {
                        UserProfileRepository.DeleteAccountResult.Success -> {
                            _state.update { it.copy(isDeletingAccount = false) }
                            event.onSuccess()
                        }
                        UserProfileRepository.DeleteAccountResult.RequiresRecentLogin -> {
                            _state.update { it.copy(isDeletingAccount = false) }
                            event.onRequiresReauth()
                        }
                        is UserProfileRepository.DeleteAccountResult.Error -> {
                            _state.update { it.copy(isDeletingAccount = false) }
                            event.onError()
                        }
                    }
                }
            }
        }
    }
}
