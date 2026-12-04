package com.dv.apna.feature.health.data.mapper

import com.dv.apna.core.utils.firstLocalizedNonBlank
import com.dv.apna.core.utils.toLocalizedSafeString
import com.dv.apna.feature.health.data.model.HealthDto
import com.dv.apna.feature.health.domain.model.DoctorModel
import com.dv.apna.feature.health.domain.model.HospitalModel
import com.dv.apna.feature.health.domain.model.PharmacyModel

fun HealthDto.toDoctorModel(languageCode: String): DoctorModel {
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return DoctorModel(
        id = id,
        name = name.toLocalizedSafeString(languageCode),
        address = firstLocalizedNonBlank(languageCode, address, villageName),
        specialization = detailsText.ifBlank { specialisation.toLocalizedSafeString(languageCode) },
        availability = if (detailsText.isNotBlank()) "" else availability.toLocalizedSafeString(languageCode),
        phone = contact,
        image = imageUrl.orEmpty()
    )
}

fun HealthDto.toHospitalModel(languageCode: String): HospitalModel {
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return HospitalModel(
        id = id,
        name = name.toLocalizedSafeString(languageCode),
        address = firstLocalizedNonBlank(languageCode, address, villageName),
        type = type.toLocalizedSafeString(languageCode), // Usually internal ID
        facilities = detailsText.ifBlank { facilities.toLocalizedSafeString(languageCode) },
        openStatus = if (detailsText.isNotBlank()) "" else availability.toLocalizedSafeString(languageCode),
        phone = contact,
        image = imageUrl.orEmpty()
    )
}

fun HealthDto.toPharmacyModel(languageCode: String): PharmacyModel {
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return PharmacyModel(
        id = id,
        name = name.toLocalizedSafeString(languageCode),
        address = firstLocalizedNonBlank(languageCode, address, villageName),
        services = detailsText.ifBlank { services.toLocalizedSafeString(languageCode) },
        openStatus = if (detailsText.isNotBlank()) "" else availability.toLocalizedSafeString(languageCode),
        phone = contact,
        image = imageUrl.orEmpty()
    )
}

fun HealthDto.toGenericModel(languageCode: String): DoctorModel { // For ambulance/police if using same model
    val detailsText = details.toLocalizedSafeString(languageCode).trim()
    return DoctorModel(
        id = id,
        name = name.toLocalizedSafeString(languageCode),
        address = firstLocalizedNonBlank(languageCode, address, villageName),
        specialization = detailsText.ifBlank { type.toLocalizedSafeString(languageCode) },
        availability = if (detailsText.isNotBlank()) "" else availability.toLocalizedSafeString(languageCode),
        phone = contact,
        image = imageUrl.orEmpty()
    )
}
