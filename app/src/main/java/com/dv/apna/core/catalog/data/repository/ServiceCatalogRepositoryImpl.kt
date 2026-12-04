package com.dv.apna.core.catalog.data.repository

import com.dv.apna.core.catalog.data.DefaultServiceCatalog
import com.dv.apna.core.catalog.data.datasource.DynamicServiceDataSource
import com.dv.apna.core.catalog.data.model.ServiceCategoryDto
import com.dv.apna.core.catalog.domain.model.DynamicServiceItem
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import com.dv.apna.core.common.Resource
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.core.firestore.FirestoreDataSource
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Singleton

@OptIn(ExperimentalCoroutinesApi::class)
@Singleton
class ServiceCatalogRepositoryImpl @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val dynamicServiceDataSource: DynamicServiceDataSource,
    private val preferenceManager: PreferenceManager
) : ServiceCatalogRepository {

    companion object {
        const val COLLECTION_SERVICE_CATEGORIES = "service_categories"
    }

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    override var hasLoadedCategories: Boolean = false
        private set

    override val categories: StateFlow<List<ServiceCategoryModel>> = preferenceManager.villageId
        .map { PreferenceManager.resolveBlockId(it) }
        .distinctUntilChanged()
        .flatMapLatest { blockId ->
            observeBlockCategories(blockId)
        }
        .stateIn(
            scope = scope,
            started = SharingStarted.Eagerly,
            initialValue = DefaultServiceCatalog.categories
        )

    private fun observeBlockCategories(blockId: String): Flow<List<ServiceCategoryModel>> = callbackFlow {
        val registration = firestore.collection(FirestoreDataSource.BLOCKS_COLLECTION)
            .document(blockId)
            .collection(COLLECTION_SERVICE_CATEGORIES)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    if (!hasLoadedCategories) {
                        hasLoadedCategories = true
                        trySend(DefaultServiceCatalog.categories)
                    }
                    return@addSnapshotListener
                }

                val remoteCategories = snapshot.documents.mapNotNull { doc ->
                    doc.toObject(ServiceCategoryDto::class.java)?.toDomain(doc.id)
                }.filter { it.isActive && it.title.isNotBlank() }
                    .sortedBy { it.order }

                hasLoadedCategories = true
                trySend(
                    if (remoteCategories.isNotEmpty()) {
                        remoteCategories
                    } else {
                        DefaultServiceCatalog.categories
                    }
                )
            }

        awaitClose { registration.remove() }
    }

    override fun observeCategories(): Flow<List<ServiceCategoryModel>> = categories

    override fun observeCategory(categoryId: String): Flow<ServiceCategoryModel?> {
        return categories.map { list ->
            list.find { it.id == categoryId || it.routeKey == categoryId }
        }
    }

    override fun getDynamicServices(
        villageId: String,
        categoryId: String,
        subCategoryId: String,
        collectionName: String?
    ): Flow<Resource<List<DynamicServiceItem>>> = flow {
        emit(Resource.Loading())
        try {
            val languageCode = preferenceManager.languageCode.firstOrNull() ?: "en"
            val subCollection = collectionName
                ?.takeIf { it.isNotBlank() && !it.equals("services", ignoreCase = true) }
                ?: categoryId
            val items = dynamicServiceDataSource.getServices(
                villageId = villageId,
                subCollection = subCollection,
                subCategoryId = subCategoryId,
                languageCode = languageCode
            )
            emit(Resource.Success(items))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Unknown error"))
        }
    }
}
