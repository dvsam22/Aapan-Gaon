package com.dv.apna.feature.legal_panchayat.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.AapanGavSearchBar
import com.dv.apna.core.components.ServiceDetailsScaffold
import com.dv.apna.core.components.StandardServiceCard
import com.dv.apna.core.components.LabourSkeleton
import com.dv.apna.core.components.PaginationLoadMoreFooter
import com.dv.apna.core.components.rememberPaginationState
import com.dv.apna.core.components.rememberServiceCategories
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.legal_panchayat.domain.model.LegalPanchayatDetails
import com.dv.apna.feature.legal_panchayat.presentation.effect.LegalPanchayatEffect
import com.dv.apna.feature.legal_panchayat.presentation.event.LegalPanchayatEvent
import com.dv.apna.feature.legal_panchayat.presentation.state.LegalPanchayatState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun LegalPanchayatDetailsScreen(
    state: LegalPanchayatState,
    onEvent: (LegalPanchayatEvent) -> Unit,
    effect: Flow<LegalPanchayatEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onNavigateToAddBusiness: (() -> Unit)? = null
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { eff ->
            when (eff) {
                is LegalPanchayatEffect.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value
    val filteredItems = remember(state.items, query) {
        if (query.isBlank()) {
            state.items
        } else {
            state.items.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                item.details.contains(query, ignoreCase = true) ||
                item.location.contains(query, ignoreCase = true) ||
                item.extraInfo.contains(query, ignoreCase = true) ||
                item.contact.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredItems)
    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl("legal_panchayat", state.selectedCategory)
    val dynamicTitle = com.dv.apna.core.components.rememberSubCategoryTitle("legal_panchayat", state.selectedCategory)
    val title = dynamicTitle ?: state.selectedCategoryTitle?.asString() ?: state.selectedCategory

    ServiceDetailsScaffold(
        title = stringResource(id = R.string.details_title, title),
        availableCount = filteredItems.size,
        onBackClick = { onEvent(LegalPanchayatEvent.BackClick) },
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
        errorMessage = state.error?.asString(),
        onRetry = { onEvent(LegalPanchayatEvent.Refresh) },
        listState = pagination.listState,
        skeletonContent = { LabourSkeleton() },
        bannerContent = { BannerAdView(remoteConfigManager = remoteConfigManager) }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, item -> if (item.id.isNotBlank()) item.id else "${item.name}_$index" }
        ) { _, item ->
            LegalPanchayatItemCard(
                item = item,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(LegalPanchayatEvent.CallClick(item.contact)) }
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

@Composable
fun LegalPanchayatDetailsTopBar(
    title: String,
    availableCount: Int,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp(), vertical = 16.sdp()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .width(34.sdp())
                .height(46.sdp())
                .align(Alignment.CenterStart)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) { onBackClick() },
            shape = RoundedCornerShape(24.sdp()),
            color = Color(0xFFEFFAF6),
            border = BorderStroke(1.sdp(), Color(0xFFD9D9D9))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_left),
                    contentDescription = stringResource(id = R.string.back),
                    modifier = Modifier.size(20.sdp()),
                    tint = Color.Black
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(horizontal = 48.sdp())
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.ssp()
                ),
                color = Color.Black,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.sdp()))
            Text(
                text = stringResource(id = R.string.available, availableCount),
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = 12.ssp(),
                    color = Color.Black.copy(alpha = 0.6f)
                )
            )
        }
    }
}

@Composable
fun LegalPanchayatItemCard(
    item: LegalPanchayatDetails,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = item.name,
        village = item.location,
        detailsNote = listOfNotNull(
            item.details.takeIf { it.isNotBlank() },
            item.extraInfo.takeIf { it.isNotBlank() }
        ).joinToString(" • "),
        iconPainter = painterResource(id = R.drawable.person),
        imageUrl = item.image,
        fallbackImageUrl = fallbackImageUrl,
        showCallButton = item.contact.isNotBlank(),
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun LegalPanchayatDetailsScreenPreview() {
    AapanGavTheme {
        LegalPanchayatDetailsScreen(
            state = LegalPanchayatState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {}
        )
    }
}
