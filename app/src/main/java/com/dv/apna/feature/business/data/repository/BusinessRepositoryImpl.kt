package com.dv.apna.feature.business.data.repository

import android.content.Context
import android.net.Uri
import com.dv.apna.core.catalog.domain.repository.ServiceCatalogRepository
import com.dv.apna.core.common.Resource
import com.dv.apna.feature.business.data.datasource.BusinessDataSource
import com.dv.apna.feature.business.data.model.BusinessRegistrationDto
import com.dv.apna.feature.business.domain.model.BusinessRegistrationModel
import com.dv.apna.feature.business.domain.repository.BusinessRepository
import com.dv.apna.feature.posts.data.MediaCompressor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class BusinessRepositoryImpl @Inject constructor(
    private val dataSource: BusinessDataSource,
    private val serviceCatalogRepository: ServiceCatalogRepository,
    @ApplicationContext private val context: Context
) : BusinessRepository {

    override fun submitBusiness(model: BusinessRegistrationModel): Flow<Resource<String?>> = flow {
        emit(Resource.Loading())
        try {
            val blockId = model.blockId?.takeIf { it.isNotBlank() } ?: "block_paniyara"
            val matchedSub = serviceCatalogRepository.categories.value
                .firstOrNull { it.title.equals(model.mainCategory, ignoreCase = true) }
                ?.subCategories
                ?.firstOrNull { it.title.equals(model.subCategory ?: model.category, ignoreCase = true) }

            val isDuplicate = dataSource.isDuplicateInCategory(
                blockId = blockId,
                phone = model.phoneNumber.trim(),
                categoryTitle = model.category.trim(),
                subCategoryId = matchedSub?.id,
                collectionName = matchedSub?.collectionName
            )
            if (isDuplicate) {
                emit(Resource.Error("यह मोबाइल नंबर इस श्रेणी में पहले से जुड़ा हुआ है।"))
                return@flow
            }
            val rawImage = model.imageUrl?.trim()?.takeIf { it.isNotEmpty() }
            val resolvedImageUrl = when {
                rawImage == null -> null
                rawImage.startsWith("http://") || rawImage.startsWith("https://") -> rawImage
                else -> {
                    val bytes = MediaCompressor.compressImageToJpegBytes(
                        context = context,
                        uri = Uri.parse(rawImage),
                        maxDim = 512,
                        quality = 75
                    ) ?: throw IllegalStateException("Unable to read selected image")
                    dataSource.uploadProviderImage(bytes)
                }
            }
            val dto = BusinessRegistrationDto(
                contactName = model.contactName,
                businessName = model.businessName,
                category = model.category,
                mainCategory = model.mainCategory,
                subCategory = model.subCategory,
                phoneNumber = model.phoneNumber,
                address = model.address,
                description = model.description,
                blockId = model.blockId,
                blockName = model.blockName,
                villageId = model.villageId,
                villageName = model.villageName,
                imageUrl = resolvedImageUrl,
                status = "pending"
            )
            dataSource.submitRegistration(dto)
            emit(Resource.Success(resolvedImageUrl))
        } catch (e: Exception) {
            emit(Resource.Error(e.message ?: "Failed to submit details. Please try again."))
        }
    }
}
