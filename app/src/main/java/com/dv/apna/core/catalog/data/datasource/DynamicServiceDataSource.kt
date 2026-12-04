package com.dv.apna.core.catalog.data.datasource

import com.dv.apna.core.catalog.domain.model.DynamicServiceItem
import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.core.utils.toLocalizedSafeString
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DynamicServiceDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getServices(
        villageId: String,
        subCollection: String,
        subCategoryId: String,
        languageCode: String
    ): List<DynamicServiceItem> {
        return fetchBlockDocuments(
            locationId = villageId,
            subCollection = subCollection,
            categoryId = subCategoryId
        ).mapNotNull { doc ->
            val status = doc.getString("status")?.trim()?.lowercase()
            if (status in INACTIVE_STATUSES) return@mapNotNull null
            doc.toDynamicServiceItem(languageCode)
        }
    }

    private fun DocumentSnapshot.toDynamicServiceItem(languageCode: String): DynamicServiceItem? {
        val name = firstLocalized(languageCode, "shopName", "name", "buyerName", "title")
        if (name.isBlank()) return null

        val location = firstLocalized(languageCode, "address", "location", "villageName", "village")
        val contact = getString("contact")?.takeIf { it.isNotBlank() }
            ?: getString("phone").orEmpty()
        val image = getString("imageUrl").orEmpty()

        val detailsParts = listOfNotNull(
            firstLocalized(languageCode, "details", "description", "skills", "specialisation")
                .takeIf { it.isNotBlank() },
            formatField(languageCode, "services").takeIf { it.isNotBlank() },
            formatField(languageCode, "products").takeIf { it.isNotBlank() },
            firstLocalized(languageCode, "charges", "startingPrice", "price")
                .takeIf { it.isNotBlank() },
            firstLocalized(languageCode, "extraInfo", "availability", "experience")
                .takeIf { it.isNotBlank() }
        ).distinct()

        return DynamicServiceItem(
            id = id,
            name = name,
            location = location,
            details = detailsParts.joinToString(" • "),
            contact = contact,
            image = image
        )
    }

    private fun DocumentSnapshot.firstLocalized(languageCode: String, vararg keys: String): String {
        for (key in keys) {
            val resolved = get(key)?.toLocalizedSafeString(languageCode)?.trim().orEmpty()
            if (resolved.isNotBlank()) return resolved
        }
        return ""
    }

    private fun DocumentSnapshot.formatField(languageCode: String, key: String): String {
        val raw = get(key) ?: return ""
        val list = raw as? List<*> ?: return raw.toLocalizedSafeString(languageCode).trim()
        return list.mapNotNull { item ->
            when (item) {
                is Map<*, *> -> {
                    val productName = item["name"]?.toLocalizedSafeString(languageCode)?.trim().orEmpty()
                    if (productName.isNotBlank()) {
                        val price = item["price"]?.toString()?.trim().orEmpty()
                        val unit = item["unit"]?.toLocalizedSafeString(languageCode)?.trim().orEmpty()
                        when {
                            price.isNotBlank() && unit.isNotBlank() -> "$productName ($price/$unit)"
                            price.isNotBlank() -> "$productName ($price)"
                            else -> productName
                        }
                    } else {
                        item.toLocalizedSafeString(languageCode).trim().takeIf { it.isNotBlank() }
                    }
                }
                else -> item?.toLocalizedSafeString(languageCode)?.trim()?.takeIf { it.isNotBlank() }
            }
        }.joinToString(", ")
    }

    private companion object {
        val INACTIVE_STATUSES = setOf("inactive", "rejected", "disabled", "pending")
    }
}
