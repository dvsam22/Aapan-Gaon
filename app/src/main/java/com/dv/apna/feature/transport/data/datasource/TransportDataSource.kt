package com.dv.apna.feature.transport.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.transport.data.model.TransportDto
import com.google.firebase.firestore.FirebaseFirestore
import javax.inject.Inject

class TransportDataSource @Inject constructor(
    firestore: FirebaseFirestore
) : FirestoreDataSource(firestore) {

    suspend fun getTransportData(villageId: String, categoryId: String): List<TransportDto> {
        val docs = when (categoryId) {
            "vehicle_repair" -> fetchBlockDocumentsByCategories(
                locationId = villageId,
                subCollection = "transport",
                categoryIds = listOf("vehicle_repair", "two_wheeler_repair", "four_wheeler_repair")
            )
            "loader", "pickup" -> fetchBlockDocumentsByCategories(
                locationId = villageId,
                subCollection = "transport",
                categoryIds = listOf("loader", "pickup")
            )
            "car" -> fetchBlockDocumentsByCategories(
                locationId = villageId,
                subCollection = "transport",
                categoryIds = listOf("car", "taxi")
            )
            else -> fetchBlockDocuments(
                locationId = villageId,
                subCollection = "transport",
                categoryId = categoryId
            )
        }
        return docs.mapNotNull { doc ->
            doc.toObject(TransportDto::class.java)?.copy(id = doc.id)
        }
    }
}
