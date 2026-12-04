package com.dv.apna.feature.construction.data.model

data class ConstructionDto(
    val id: String? = null,
    val name: Any? = null,
    val shopName: Any? = null,
    val villageName: Any? = null,
    val address: Any? = null,
    val details: Any? = null,
    val contact: String? = null,
    val imageUrl: String? = null,
    val categoryId: String? = null,
    val villageId: String? = null,
    val products: List<ProductDto>? = null
)

data class ProductDto(
    val name: Any? = null,
    val price: String? = null,
    val unit: Any? = null
)
