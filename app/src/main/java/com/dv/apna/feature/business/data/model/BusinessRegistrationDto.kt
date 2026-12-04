package com.dv.apna.feature.business.data.model

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

@IgnoreExtraProperties
data class BusinessRegistrationDto(
    val contactName: String = "",
    val businessName: String = "",
    val category: String = "",
    val mainCategory: String? = null,
    val subCategory: String? = null,
    val phoneNumber: String = "",
    val address: String = "",
    val description: String = "",
    val blockId: String? = null,
    val blockName: String? = null,
    val villageId: String? = null,
    val villageName: String? = null,
    val imageUrl: String? = null,
    val status: String = "pending"
) {
    fun toMap(): Map<String, Any?> = buildMap {
        put("businessName", businessName)
        put("category", category)
        if (!mainCategory.isNullOrBlank()) put("mainCategory", mainCategory)
        put("phoneNumber", phoneNumber)
        if (!villageName.isNullOrBlank()) put("villageName", villageName)
        put("description", description)
        if (!blockId.isNullOrBlank()) put("blockId", blockId)
        if (!blockName.isNullOrBlank()) put("blockName", blockName)
        if (!imageUrl.isNullOrBlank()) put("imageUrl", imageUrl)
        put("status", status)
        put("createdAt", FieldValue.serverTimestamp())
    }
}
