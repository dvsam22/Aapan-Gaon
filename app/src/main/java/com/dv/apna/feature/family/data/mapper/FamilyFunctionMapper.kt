package com.dv.apna.feature.family.data.mapper

import com.dv.apna.core.utils.firstLocalizedNonBlank
import com.dv.apna.core.utils.toLocalizedSafeString
import com.dv.apna.feature.family.data.model.FamilyFunctionDto
import com.dv.apna.feature.family.domain.model.FamilyFunctionDetails

fun FamilyFunctionDto.toDomain(languageCode: String): FamilyFunctionDetails {
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return FamilyFunctionDetails(
        id = id ?: "",
        name = name.toLocalizedSafeString(languageCode),
        categoryId = categoryId ?: "",
        startingPrice = if (detailsText.isNotBlank()) "" else startingPrice.toLocalizedSafeString(languageCode),
        contact = contact ?: "",
        image = imageUrl.orEmpty(),
        location = firstLocalizedNonBlank(languageCode, address, villageName),
        services = detailsText.ifBlank { services.toLocalizedSafeString(languageCode) },
        villageId = villageId ?: ""
    )
}
