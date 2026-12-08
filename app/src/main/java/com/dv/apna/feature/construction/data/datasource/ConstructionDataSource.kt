package com.dv.apna.feature.construction.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.construction.data.model.ConstructionDto
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class ConstructionDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getConstructionData(villageId: String, categoryId: String): List<ConstructionDto> {
        val categoryIds = when (categoryId.lowercase()) {
            "materials", "material_shops" -> listOf("materials", "material_shops")
            "hardware", "hardware_shops" -> listOf("hardware", "hardware_shops")
            "rajmistri", "construction_contractor" -> listOf("rajmistri", "construction_contractor")
            "electrician", "construction_electrician" -> listOf("electrician", "construction_electrician")
            "plumber", "construction_plumber" -> listOf("plumber", "construction_plumber")
            "painter", "construction_painter" -> listOf("painter", "construction_painter")
            "carpenter", "construction_carpenter_furniture" -> listOf("carpenter", "construction_carpenter_furniture")
            else -> listOf(categoryId)
        }
        return fetchBlockDocumentsByCategories(
            locationId = villageId,
            subCollection = "construction",
            categoryIds = categoryIds
        ).mapNotNull { doc ->
            doc.toObject(ConstructionDto::class.java)?.copy(id = doc.id)
        }
    }
}
