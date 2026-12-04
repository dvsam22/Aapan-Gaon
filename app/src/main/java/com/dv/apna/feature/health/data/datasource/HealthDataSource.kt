package com.dv.apna.feature.health.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.health.data.model.HealthDto
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class HealthDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getHealthData(villageId: String, categoryId: String): List<HealthDto> {
        val categoryIds = when (categoryId) {
            "general_physician" -> listOf("general_physician", "doctors")
            "doctor", "doctors" -> listOf(
                "doctor",
                "doctors",
                "general_physician",
                "eye_specialist",
                "dentist",
                "gynecologist",
                "child_specialist",
                "animal_doctor"
            )
            "hospital", "hospitals" -> listOf("hospital", "hospitals")
            else -> listOf(categoryId)
        }
        return fetchBlockDocumentsByCategories(
            locationId = villageId,
            subCollection = "health",
            categoryIds = categoryIds
        ).mapNotNull { doc ->
            doc.toObject(HealthDto::class.java)?.copy(id = doc.id)
        }
    }
}
