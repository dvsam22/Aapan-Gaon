package com.dv.apna.feature.transport.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.R
import com.dv.apna.core.common.Resource
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.transport.domain.model.TransportService
import com.dv.apna.feature.transport.domain.usecase.GetTransportByCategoryUseCase
import com.dv.apna.feature.transport.presentation.effect.TransportEffect
import com.dv.apna.feature.transport.presentation.event.TransportEvent
import com.dv.apna.feature.transport.presentation.state.TransportState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TransportViewModel @Inject constructor(
    private val getTransportByCategoryUseCase: GetTransportByCategoryUseCase,
    private val preferenceManager: PreferenceManager,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(TransportState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<TransportEffect>()
    val effect = _effect.asSharedFlow()

    companion object {
        val ALL_TRANSPORT_SERVICES = listOf(
            TransportService(UiText.StringResource(R.string.transport_two_wheeler), R.drawable.transport, "two_wheeler"),
            TransportService(UiText.StringResource(R.string.transport_three_wheeler), R.drawable.pickup, "three_wheeler"),
            TransportService(UiText.StringResource(R.string.transport_four_wheeler), R.drawable.iv_car, "car"),
            TransportService(UiText.StringResource(R.string.transport_four_plus_wheeler), R.drawable.ic_loader, "loader"),
            TransportService(UiText.StringResource(R.string.transport_daily_service), R.drawable.pickup, "daily_service"),
            TransportService(UiText.StringResource(R.string.transport_jcb_poclain), R.drawable.ic_jcb, "jcb"),
            TransportService(UiText.StringResource(R.string.transport_dumper_truck), R.drawable.ic_loader, "dumper_truck"),
            TransportService(UiText.StringResource(R.string.transport_new_vehicle), R.drawable.iv_car, "new_vehicle"),
            TransportService(UiText.StringResource(R.string.transport_two_wheeler_repair), R.drawable.construction, "two_wheeler_repair"),
            TransportService(UiText.StringResource(R.string.transport_four_wheeler_repair), R.drawable.construction, "four_wheeler_repair"),
            TransportService(UiText.StringResource(R.string.transport_drivers), R.drawable.person, "drivers")
        )
    }

    init {
        getTransportServices()
        checkTransportDetails()
    }

    private fun checkTransportDetails() {
        val categoryId = savedStateHandle.get<String>("categoryId")
        if (categoryId != null) {
            val service = ALL_TRANSPORT_SERVICES.find { it.categoryId == categoryId }
            _state.update { it.copy(
                selectedCategory = categoryId,
                selectedCategoryTitle = service?.title ?: UiText.DynamicString(categoryId)
            ) }
            getTransportDetails(categoryId)
        }
    }

    private fun getTransportServices() {
        _state.update { it.copy(services = ALL_TRANSPORT_SERVICES) }
    }

    fun onEvent(event: TransportEvent) {
        when (event) {
            is TransportEvent.BackClick -> {
                viewModelScope.launch { _effect.emit(TransportEffect.NavigateBack) }
            }

            is TransportEvent.CategoryClick -> {
                viewModelScope.launch { 
                    _effect.emit(TransportEffect.NavigateToCategory(event.categoryId, event.categoryName)) 
                }
            }
            is TransportEvent.CallClick -> {
                viewModelScope.launch { _effect.emit(TransportEffect.DialPhone(event.contact)) }
            }
        }
    }

    private fun getTransportDetails(categoryId: String) {
        viewModelScope.launch {
            val blockId = com.dv.apna.core.datastore.PreferenceManager.resolveBlockId(
                preferenceManager.villageId.firstOrNull()
            )
            getTransportByCategoryUseCase(blockId, categoryId).onEach { result ->
                when (result) {
                    is Resource.Success -> {
                        _state.update { it.copy(transportDetails = result.data ?: emptyList(), isLoading = false, error = null) }
                    }
                    is Resource.Error -> {
                        _state.update { it.copy(error = UiText.DynamicString(result.message ?: "Unknown error"), isLoading = false) }
                    }
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true, error = null) }
                    }
                }
            }.launchIn(viewModelScope)
        }
    }
}
