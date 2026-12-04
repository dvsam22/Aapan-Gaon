package com.dv.apna.core.catalog.domain.model

data class DynamicServiceItem(
    val id: String,
    val name: String,
    val location: String,
    val details: String,
    val contact: String,
    val image: String = ""
)
