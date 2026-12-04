package com.dv.apna.feature.labour.data.mapper

import com.dv.apna.core.utils.firstLocalizedNonBlank
import com.dv.apna.core.utils.toLocalizedSafeString
import com.dv.apna.feature.labour.data.model.LabourDto
import com.dv.apna.feature.labour.domain.model.LabourDetails

fun LabourDto.toDomain(languageCode: String): LabourDetails {
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return LabourDetails(
        id = id ?: "",
        name = name.toLocalizedSafeString(languageCode),
        categoryId = categoryId ?: "",
        charges = if (detailsText.isNotBlank()) "" else charges.toLocalizedSafeString(languageCode),
        contact = contact ?: "",
        experience = experience.toLocalizedSafeString(languageCode),
        image = imageUrl.orEmpty(),
        location = firstLocalizedNonBlank(languageCode, location, villageName),
        skills = detailsText.ifBlank { skills.toLocalizedSafeString(languageCode) },
        villageId = villageId ?: ""
    )
}
