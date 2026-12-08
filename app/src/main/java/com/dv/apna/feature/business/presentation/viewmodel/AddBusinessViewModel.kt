package com.dv.apna.feature.business.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.R
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import com.dv.apna.core.common.Resource
import com.dv.apna.core.common.UiText
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.business.domain.model.BusinessRegistrationModel
import com.dv.apna.feature.business.domain.usecase.SubmitBusinessUseCase
import com.dv.apna.feature.business.presentation.effect.AddBusinessEffect
import com.dv.apna.feature.business.presentation.event.AddBusinessEvent
import com.dv.apna.feature.business.presentation.state.AddBusinessState
import com.dv.apna.feature.business.presentation.util.BusinessCategoryHierarchy
import com.dv.apna.feature.language.domain.model.VillageModel
import com.dv.apna.feature.language.domain.repository.LanguageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddBusinessViewModel @Inject constructor(
    private val submitBusinessUseCase: SubmitBusinessUseCase,
    private val preferenceManager: PreferenceManager,
    private val languageRepository: LanguageRepository,
    private val serviceCatalogRepository: ServiceCatalogRepository
) : ViewModel() {

    private val _state = MutableStateFlow(AddBusinessState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<AddBusinessEffect>()
    val effect = _effect.asSharedFlow()

    private var allVillages: List<VillageModel> = emptyList()
    private var defaultBlockId: String = PreferenceManager.DEFAULT_BLOCK_ID
    private var defaultBlockName: String = "Paniyara Block"

    init {
        loadCurrentVillage()
        observeDynamicCategories()
    }

    private fun observeDynamicCategories() {
        viewModelScope.launch {
            serviceCatalogRepository.observeCategories().collectLatest { categories ->
                val map = linkedMapOf<String, List<String>>()
                categories
                    .filter { it.isActive && it.id != "news" }
                    .sortedBy { it.order }
                    .forEach { cat ->
                        val title = cat.title.trim()
                        if (title.isNotEmpty()) {
                            val subs = cat.subCategories
                                .filter { it.isActive }
                                .sortedBy { it.order }
                                .map { it.title.trim() }
                                .filter { it.isNotEmpty() }
                            map[title] = subs
                        }
                    }
                map[BusinessCategoryHierarchy.OTHER_CATEGORY] = emptyList()
                _state.update {
                    it.copy(
                        mainCategories = map.keys.toList(),
                        subcategoriesByMain = map
                    )
                }
            }
        }
    }

    private fun loadCurrentVillage() {
        viewModelScope.launch {
            val savedId = preferenceManager.villageId.firstOrNull()
            val langCode = preferenceManager.languageCode.firstOrNull()
            defaultBlockId = PreferenceManager.resolveBlockId(savedId)
            defaultBlockName = PreferenceManager.defaultBlockName(langCode)
            _state.update {
                it.copy(
                    villageId = defaultBlockId,
                    villageName = defaultBlockName
                )
            }
            languageRepository.getVillageDirectory().collectLatest { result ->
                if (result is Resource.Success) {
                    allVillages = result.data ?: emptyList()
                }
            }
        }
    }

    fun onEvent(event: AddBusinessEvent) {
        when (event) {
            is AddBusinessEvent.ContactNameChanged -> {
                _state.update { it.copy(contactName = event.name, errorMessage = null) }
            }
            is AddBusinessEvent.BusinessNameChanged -> {
                _state.update { it.copy(businessName = event.businessName, errorMessage = null) }
            }
            is AddBusinessEvent.CategorySelected -> {
                _state.update { it.copy(selectedCategory = event.category, errorMessage = null) }
            }
            is AddBusinessEvent.MainCategorySelected -> {
                val hasSub = _state.value.subcategoriesByMain[event.mainCategory].orEmpty().isNotEmpty()
                _state.update {
                    it.copy(
                        selectedMainCategory = event.mainCategory,
                        selectedSubCategory = "",
                        selectedCategory = if (!hasSub) event.mainCategory else "",
                        errorMessage = null
                    )
                }
            }
            is AddBusinessEvent.SubCategorySelected -> {
                _state.update {
                    it.copy(
                        selectedSubCategory = event.subCategory,
                        selectedCategory = event.subCategory,
                        errorMessage = null
                    )
                }
            }
            is AddBusinessEvent.PhoneNumberChanged -> {
                val filtered = event.phone.filter { it.isDigit() }.take(10)
                _state.update { it.copy(phoneNumber = filtered, errorMessage = null) }
            }
            is AddBusinessEvent.AddressChanged -> {
                _state.update { it.copy(address = event.address, errorMessage = null) }
            }
            is AddBusinessEvent.DescriptionChanged -> {
                _state.update { it.copy(description = event.description.take(500)) }
            }
            is AddBusinessEvent.ImageSelected -> {
                _state.update { it.copy(selectedImageUri = event.uri, errorMessage = null) }
            }
            AddBusinessEvent.ResetForm -> {
                val current = _state.value
                _state.update {
                    AddBusinessState(
                        villageId = defaultBlockId,
                        villageName = defaultBlockName,
                        mainCategories = current.mainCategories,
                        subcategoriesByMain = current.subcategoriesByMain,
                        address = ""
                    )
                }
            }
            AddBusinessEvent.Submit -> {
                validateAndSubmit()
            }
        }
    }

    private fun validateAndSubmit() {
        val s = _state.value
        val resolvedName = s.businessName.trim().ifEmpty { s.contactName.trim() }
        if (resolvedName.isEmpty()) {
            _state.update { it.copy(errorMessage = UiText.StringResource(R.string.error_name_empty)) }
            return
        }
        if (s.selectedMainCategory.trim().isEmpty()) {
            _state.update { it.copy(errorMessage = UiText.StringResource(R.string.error_category_empty)) }
            return
        }
        val hasSubcategories = s.subcategoriesByMain[s.selectedMainCategory].orEmpty().isNotEmpty()
        if (hasSubcategories && s.selectedSubCategory.trim().isEmpty()) {
            _state.update { it.copy(errorMessage = UiText.StringResource(R.string.error_subcategory_empty)) }
            return
        }
        if (s.phoneNumber.trim().length != 10) {
            _state.update { it.copy(errorMessage = UiText.StringResource(R.string.error_mobile_invalid)) }
            return
        }
        if (s.address.trim().isEmpty()) {
            _state.update { it.copy(errorMessage = UiText.StringResource(R.string.error_address_empty)) }
            return
        }

        viewModelScope.launch {
            val enteredAddress = s.address.trim()
            val (resolvedVillageId, resolvedVillageName) = resolveVillage(enteredAddress)

            val effectiveCategory = if (hasSubcategories) {
                s.selectedSubCategory.trim()
            } else {
                s.selectedMainCategory.trim()
            }

            val resolvedName = s.businessName.trim().ifEmpty { s.contactName.trim() }
            val model = BusinessRegistrationModel(
                contactName = resolvedName,
                businessName = resolvedName,
                category = effectiveCategory,
                mainCategory = s.selectedMainCategory.trim(),
                subCategory = s.selectedSubCategory.trim().ifEmpty { null },
                phoneNumber = s.phoneNumber.trim(),
                address = enteredAddress,
                description = s.description.trim(),
                blockId = defaultBlockId,
                blockName = defaultBlockName,
                villageId = resolvedVillageId,
                villageName = resolvedVillageName,
                imageUrl = s.selectedImageUri
            )

            submitBusinessUseCase(model).collect { result ->
                when (result) {
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true, errorMessage = null) }
                    }
                    is Resource.Success -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                isSubmittedSuccess = true,
                                uploadedImageUrl = result.data,
                                errorMessage = null
                            )
                        }
                    }
                    is Resource.Error -> {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                errorMessage = UiText.DynamicString(result.message ?: "Failed to submit. Please try again.")
                            )
                        }
                    }
                }
            }
        }
    }

    private fun resolveVillage(enteredAddress: String): Pair<String?, String> {
        val trimmed = enteredAddress.trim()
        if (trimmed.isBlank()) {
            return Pair(defaultBlockId, defaultBlockName)
        }

        // 1. If matches the block name directly
        if (trimmed.equals(defaultBlockName, ignoreCase = true)) {
            return Pair(defaultBlockId, defaultBlockName)
        }

        // 2. If exactly matches any active village from the database
        val exactMatch = allVillages.find { v ->
            v.villageName.equals(trimmed, ignoreCase = true)
        }
        if (exactMatch != null) {
            return Pair(exactMatch.id, exactMatch.villageName)
        }

        // 3. If entered text contains a known village name
        val partialMatch = allVillages.find { v ->
            trimmed.contains(v.villageName, ignoreCase = true)
        }
        if (partialMatch != null) {
            return Pair(partialMatch.id, trimmed)
        }

        // 4. Custom village entered by the user
        val slug = trimmed
            .lowercase()
            .replace("\\s+".toRegex(), "_")
            .filter { it.isLetterOrDigit() || it == '_' }
            .take(30)
        val customVillageId = if (slug.isNotBlank()) "v_$slug" else "v_custom"

        return Pair(customVillageId, trimmed)
    }
}
