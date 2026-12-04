package com.dv.apna.core.catalog.presentation

import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.dv.apna.R
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.catalog.ServiceIconMapper
import com.dv.apna.core.components.LabourSkeleton
import com.dv.apna.core.components.PaginationLoadMoreFooter
import com.dv.apna.core.components.ServiceDetailsScaffold
import com.dv.apna.core.components.StandardServiceCard
import com.dv.apna.core.components.rememberPaginationState
import com.dv.apna.core.components.rememberServiceCategories
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.utils.dial

@Composable
fun DynamicServiceListScreen(
    state: DynamicServiceListState,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onNavigateToAddBusiness: () -> Unit
) {
    val context = LocalContext.current
    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value

    val filteredItems = remember(state.items, query) {
        if (query.isBlank()) {
            state.items
        } else {
            state.items.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                    item.location.contains(query, ignoreCase = true) ||
                    item.details.contains(query, ignoreCase = true) ||
                    item.contact.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredItems)

    val categories = rememberServiceCategories()
    val parentCat = remember(categories, state.categoryId) {
        categories.find { it.id == state.categoryId || it.routeKey == state.categoryId }
    }
    val subCat = remember(parentCat, state.subCategoryId) {
        parentCat?.subCategories?.find { it.id == state.subCategoryId }
    }
    val heroImageUrl = subCat?.iconUrl?.takeIf { it.isNotBlank() } ?: parentCat?.iconUrl
    val fallbackIconRes = remember(subCat, parentCat, state.categoryId) {
        ServiceIconMapper.resolve(
            subCat?.iconKey?.takeIf { it.isNotBlank() }
                ?: parentCat?.iconKey
                ?: state.categoryId
        )
    }

    ServiceDetailsScaffold(
        title = state.title.ifBlank { subCat?.title ?: parentCat?.title.orEmpty() },
        availableCount = filteredItems.size,
        onBackClick = onNavigateBack,
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = state.isLoading,
        isEmpty = filteredItems.isEmpty() && state.error == null,
        emptyMessage = if (query.isNotBlank()) {
            stringResource(id = R.string.no_results_found)
        } else {
            stringResource(id = R.string.no_records_found)
        },
        onEmptyActionClick = onNavigateToAddBusiness,
        errorMessage = state.error,
        onRetry = onRefresh,
        listState = pagination.listState,
        skeletonContent = { LabourSkeleton() },
        bannerContent = { BannerAdView(remoteConfigManager = remoteConfigManager) }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, item -> if (item.id.isNotBlank()) item.id else "${item.name}_$index" }
        ) { _, item ->
            StandardServiceCard(
                name = item.name,
                village = item.location,
                detailsNote = item.details,
                iconPainter = painterResource(id = fallbackIconRes),
                imageUrl = item.image,
                fallbackImageUrl = heroImageUrl,
                showCallButton = item.contact.isNotBlank(),
                onCallClick = { context.dial(item.contact) }
            )
        }
        if (pagination.hasMore) {
            item(key = "pagination_load_more") {
                PaginationLoadMoreFooter(
                    shownCount = pagination.visibleItems.size,
                    totalCount = pagination.totalCount,
                    nextBatchCount = pagination.nextBatchCount,
                    onLoadMore = pagination.loadMore
                )
            }
        }
    }
}
