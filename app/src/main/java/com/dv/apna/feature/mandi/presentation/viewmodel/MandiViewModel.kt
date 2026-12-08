package com.dv.apna.feature.mandi.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.core.common.Resource
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.mandi.domain.repository.MandiRepository
import com.dv.apna.feature.mandi.domain.usecase.GetLocalBuyersUseCase
import com.dv.apna.feature.mandi.domain.usecase.GetMarketPricesUseCase
import com.dv.apna.feature.mandi.presentation.effect.MandiEffect
import com.dv.apna.feature.mandi.presentation.event.MandiEvent
import com.dv.apna.feature.mandi.presentation.state.MandiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import com.dv.apna.R
import javax.inject.Inject

@HiltViewModel
class MandiViewModel @Inject constructor(
    private val getMarketPricesUseCase: GetMarketPricesUseCase,
    private val getLocalBuyersUseCase: GetLocalBuyersUseCase,
    private val mandiRepository: MandiRepository,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(MandiState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<MandiEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadAllMandiData()
    }

    private fun loadAllMandiData() {
        viewModelScope.launch {
            combine(
                preferenceManager.villageId,
                preferenceManager.languageCode
            ) { villageId, _ ->
                PreferenceManager.resolveBlockId(villageId)
            }.onEach { villageId ->
                loadMarketPrices(villageId)
                loadLocalBuyers(villageId)
            }.launchIn(viewModelScope)
        }
    }

    fun loadCategory(categoryId: String) {
        _state.update {
            it.copy(
                isCategoryLoading = true,
                activeCategoryId = categoryId,
                categoryBuyers = emptyList(),
                error = null
            )
        }
        viewModelScope.launch {
            val blockId = PreferenceManager.resolveBlockId(preferenceManager.villageId.firstOrNull())
            mandiRepository.getMandiByCategory(blockId, categoryId).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.update { it.copy(isCategoryLoading = true, error = null) }
                    }
                    is Resource.Success -> {
                        _state.update {
                            it.copy(
                                categoryBuyers = result.data ?: emptyList(),
                                isCategoryLoading = false,
                                error = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _state.update {
                            it.copy(
                                categoryBuyers = emptyList(),
                                isCategoryLoading = false,
                                error = UiText.DynamicString(result.message ?: "Unknown error")
                            )
                        }
                    }
                    is Resource.Loading -> {
                        _state.update { it.copy(isCategoryLoading = true, error = null) }
                    }
                }
            }
        }
    }

    private fun loadMarketPrices(villageId: String) {
        getMarketPricesUseCase(villageId).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            marketPrices = result.data ?: emptyList(),
                            isMarketPricesLoading = false,
                            isLoading = it.isLocalBuyersLoading
                        )
                    }
                }
                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            error = UiText.DynamicString(result.message ?: "Unknown error"),
                            isMarketPricesLoading = false,
                            isLoading = it.isLocalBuyersLoading
                        )
                    }
                }
                is Resource.Loading -> {
                    _state.update { it.copy(isMarketPricesLoading = true, isLoading = true) }
                }
            }
        }.launchIn(viewModelScope)
    }

    private fun loadLocalBuyers(villageId: String) {
        getLocalBuyersUseCase(villageId).onEach { result ->
            when (result) {
                is Resource.Success -> {
                    _state.update {
                        it.copy(
                            localBuyers = result.data ?: emptyList(),
                            isLocalBuyersLoading = false,
                            isLoading = it.isMarketPricesLoading
                        )
                    }
                }
                is Resource.Error -> {
                    _state.update {
                        it.copy(
                            error = UiText.DynamicString(result.message ?: "Unknown error"),
                            isLocalBuyersLoading = false,
                            isLoading = it.isMarketPricesLoading
                        )
                    }
                }
                is Resource.Loading -> {
                    _state.update { it.copy(isLocalBuyersLoading = true, isLoading = true) }
                }
            }
        }.launchIn(viewModelScope)
    }

    fun onEvent(event: MandiEvent) {
        when (event) {
            is MandiEvent.BackClick -> {
                viewModelScope.launch {
                    _effect.emit(MandiEffect.NavigateBack)
                }
            }
            is MandiEvent.TodayMarketClick -> {
                viewModelScope.launch {
                    _effect.emit(MandiEffect.NavigateToTodayMarket)
                }
            }
            is MandiEvent.LocalBuyersClick -> {
                viewModelScope.launch {
                    _effect.emit(MandiEffect.NavigateToLocalBuyers)
                }
            }
            is MandiEvent.CategoryClick -> {
                viewModelScope.launch {
                    _effect.emit(MandiEffect.NavigateToCategory(event.categoryId, event.title))
                }
            }
            is MandiEvent.CallClick -> {
                viewModelScope.launch {
                    _effect.emit(MandiEffect.DialPhone(event.phone))
                }
            }
        }
    }
}
