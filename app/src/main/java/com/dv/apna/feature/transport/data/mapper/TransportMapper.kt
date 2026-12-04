package com.dv.apna.feature.transport.data.mapper

import com.dv.apna.core.utils.firstLocalizedNonBlank
import com.dv.apna.core.utils.toLocalizedSafeString
import com.dv.apna.feature.transport.data.model.TransportDto
import com.dv.apna.feature.transport.domain.model.TransportDetails

fun TransportDto.toDomain(languageCode: String): TransportDetails {
    return TransportDetails(
        id = id,
        name = name.toLocalizedSafeString(languageCode),
        location = firstLocalizedNonBlank(languageCode, location, villageName),
        vehicleType = firstLocalizedNonBlank(languageCode, details, vehicleType),
        contact = contact,
        image = imageUrl.orEmpty()
    )
}
