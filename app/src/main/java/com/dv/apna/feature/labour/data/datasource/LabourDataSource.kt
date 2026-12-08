package com.dv.apna.feature.labour.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.labour.data.model.LabourDto
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class LabourDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getLabours(villageId: String, categoryId: String): List<LabourDto> {
        val (subCollection, categoryIds) = when (categoryId.lowercase()) {
            "tailor", "tailor_gents_ladies" -> "fashion" to listOf("tailor", "tailor_gents_ladies")
            "rajmistri", "construction_contractor" -> "construction" to listOf("rajmistri", "construction_contractor")
            "electrician", "construction_electrician" -> "construction" to listOf("electrician", "construction_electrician")
            "plumber", "construction_plumber" -> "construction" to listOf("plumber", "construction_plumber")
            "painter", "construction_painter" -> "construction" to listOf("painter", "construction_painter")
            "carpenter", "construction_carpenter_furniture" -> "construction" to listOf("carpenter", "construction_carpenter_furniture")
            else -> "construction" to listOf(categoryId)
        }
        return fetchBlockDocumentsByCategories(
            locationId = villageId,
            subCollection = subCollection,
            categoryIds = categoryIds
        ).mapNotNull { doc ->
            doc.toObject(LabourDto::class.java)?.copy(id = doc.id)
        }
    }
}
