package com.dv.apna.feature.business.data.datasource

import com.dv.apna.core.firestore.FirestoreDataSource
import com.dv.apna.feature.business.data.model.BusinessRegistrationDto
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.tasks.await
import java.util.UUID
import javax.inject.Inject

class BusinessDataSource @Inject constructor(
    firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage
) : FirestoreDataSource(firestore) {

    suspend fun isDuplicateInCategory(
        blockId: String,
        phone: String,
        categoryTitle: String,
        subCategoryId: String?,
        collectionName: String?
    ): Boolean = coroutineScope {
        val regDeferred = async {
            try {
                !getCollection("business_registrations")
                    .whereEqualTo("phoneNumber", phone)
                    .whereEqualTo("category", categoryTitle)
                    .limit(1)
                    .get()
                    .await()
                    .isEmpty
            } catch (_: Exception) {
                false
            }
        }
        val liveDeferred = async {
            if (collectionName.isNullOrBlank() || subCategoryId.isNullOrBlank()) {
                false
            } else {
                try {
                    !getCollection(BLOCKS_COLLECTION)
                        .document(blockId)
                        .collection(collectionName)
                        .whereEqualTo("contact", phone)
                        .whereEqualTo("categoryId", subCategoryId)
                        .limit(1)
                        .get()
                        .await()
                        .isEmpty
                } catch (_: Exception) {
                    false
                }
            }
        }
        regDeferred.await() || liveDeferred.await()
    }

    suspend fun uploadProviderImage(bytes: ByteArray): String {
        val ref = firebaseStorage.reference
            .child("service_provider_photos/${UUID.randomUUID()}.jpg")
        ref.putBytes(bytes).await()
        return ref.downloadUrl.await().toString()
    }

    suspend fun submitRegistration(dto: BusinessRegistrationDto) {
        getCollection("business_registrations")
            .add(dto.toMap())
            .await()
    }
}
