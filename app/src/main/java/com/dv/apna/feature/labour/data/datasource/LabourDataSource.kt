package com.dv.apna.feature.labour.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.labour.data.model.LabourDto
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class LabourDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getLabours(villageId: String, categoryId: String): List<LabourDto> {
        val (subCollection, resolvedCategoryId) = when (categoryId.lowercase()) {
            "tailor", "tailor_gents_ladies" -> "fashion" to "tailor_gents_ladies"
            else -> "construction" to categoryId
        }
        return fetchBlockDocuments(
            locationId = villageId,
            subCollection = subCollection,
            categoryId = resolvedCategoryId
        ).mapNotNull { doc ->
            doc.toObject(LabourDto::class.java)?.copy(id = doc.id)
        }
    }
}
