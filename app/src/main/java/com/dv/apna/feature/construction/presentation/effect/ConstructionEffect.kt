package com.dv.apna.feature.construction.presentation.effect

sealed interface ConstructionEffect {
    data object NavigateBack : ConstructionEffect
    data object NavigateToBricks : ConstructionEffect
    data object NavigateToMaterialShops : ConstructionEffect
    data object NavigateToHardwareShops : ConstructionEffect
    data object NavigateToLinterMachine : ConstructionEffect
    data object NavigateToShuttering : ConstructionEffect
    data class NavigateToCategory(val categoryId: String, val title: String) : ConstructionEffect
    data class NavigateToWorkerCategory(val labourCategoryId: String) : ConstructionEffect
}
