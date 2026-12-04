package com.dv.apna.feature.construction.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.R
import com.dv.apna.core.common.Resource
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.construction.domain.usecase.GetMaterialShopsUseCase
import com.dv.apna.feature.construction.presentation.effect.MaterialShopsEffect
import com.dv.apna.feature.construction.presentation.event.MaterialShopsEvent
import com.dv.apna.feature.construction.presentation.state.MaterialShopsState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import com.dv.apna.feature.construction.domain.model.MaterialShopModel

@HiltViewModel
class MaterialShopsViewModel @Inject constructor(
    private val getMaterialShopsUseCase: GetMaterialShopsUseCase,
    private val preferenceManager: PreferenceManager
) : ViewModel() {

    private val _state = MutableStateFlow(MaterialShopsState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<MaterialShopsEffect>()
    val effect = _effect.asSharedFlow()

    init {
        loadShops()
    }

    private fun loadShops() {
        viewModelScope.launch {
            combine(
                preferenceManager.villageId,
                preferenceManager.languageCode
            ) { villageId, _ ->
                PreferenceManager.resolveBlockId(villageId)
            }.flatMapLatest { villageId ->
                getMaterialShopsUseCase(villageId)
            }.onEach { result ->
                when (result) {
                    is Resource.Success<*> -> {
                        _state.update {
                            it.copy(
                                shops = result.data as? List<MaterialShopModel> ?: emptyList(),
                                isLoading = false
                            )
                        }
                    }
                    is Resource.Error<*> -> {
                        _state.update { it.copy(error = UiText.DynamicString(result.message ?: "Unknown error"), isLoading = false) }
                    }
                    is Resource.Loading<*> -> {
                        _state.update { it.copy(isLoading = true) }
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    fun onEvent(event: MaterialShopsEvent) {
        when (event) {
            MaterialShopsEvent.BackClick -> {
                viewModelScope.launch { _effect.emit(MaterialShopsEffect.NavigateBack) }
            }
            is MaterialShopsEvent.CallClick -> {
                viewModelScope.launch { _effect.emit(MaterialShopsEffect.DialPhone(event.phone)) }
            }
        }
    }
}
