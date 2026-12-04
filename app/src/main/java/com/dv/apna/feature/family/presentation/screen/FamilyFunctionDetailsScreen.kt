package com.dv.apna.feature.family.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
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
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.LabourSkeleton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.family.domain.model.FamilyFunctionDetails
import com.dv.apna.feature.family.presentation.effect.FamilyFunctionEffect
import com.dv.apna.feature.family.presentation.event.FamilyFunctionEvent
import com.dv.apna.feature.family.presentation.state.FamilyFunctionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Brush
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.components.AapanGavSearchBar
import com.dv.apna.core.components.ServiceDetailsScaffold
import com.dv.apna.core.components.StandardServiceCard
import com.dv.apna.core.components.PaginationLoadMoreFooter
import com.dv.apna.core.components.rememberPaginationState
import com.dv.apna.core.components.rememberServiceCategories
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun FamilyFunctionDetailsScreen(
    state: FamilyFunctionState,
    onEvent: (FamilyFunctionEvent) -> Unit,
    effect: Flow<FamilyFunctionEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onNavigateToAddBusiness: (() -> Unit)? = null
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                FamilyFunctionEffect.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value
    val filteredFamilyFunctionDetails = remember(state.familyFunctionDetails, query) {
        if (query.isBlank()) {
            state.familyFunctionDetails
        } else {
            state.familyFunctionDetails.filter { provider ->
                provider.name.contains(query, ignoreCase = true) ||
                provider.services.contains(query, ignoreCase = true) ||
                provider.location.contains(query, ignoreCase = true) ||
                provider.startingPrice.contains(query, ignoreCase = true) ||
                provider.contact.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredFamilyFunctionDetails)
    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl("family_function", state.selectedCategory)
    val dynamicTitle = com.dv.apna.core.components.rememberSubCategoryTitle("family_function", state.selectedCategory)
    val title = dynamicTitle ?: state.selectedCategoryTitle?.asString() ?: state.selectedCategory

    ServiceDetailsScaffold(
        title = stringResource(id = R.string.details_title, title),
        availableCount = filteredFamilyFunctionDetails.size,
        onBackClick = { onEvent(FamilyFunctionEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = state.isLoading,
        isEmpty = filteredFamilyFunctionDetails.isEmpty() && state.error == null,
        emptyMessage = if (query.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_service_providers),
        onEmptyActionClick = onNavigateToAddBusiness,
        errorMessage = state.error?.asString(),
        onRetry = { onEvent(FamilyFunctionEvent.Refresh) },
        listState = pagination.listState,
        skeletonContent = { LabourSkeleton() },
        bannerContent = { BannerAdView(remoteConfigManager = remoteConfigManager) }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, provider -> if (provider.id.isNotBlank()) provider.id else "${provider.name}_$index" }
        ) { index, provider ->
            ServiceProviderCard(
                provider = provider,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(FamilyFunctionEvent.CallClick(provider.contact)) }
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
fun FamilyFunctionDetailsTopBar(
    title: String,
    availableCount: Int,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp(), vertical = 22.sdp()),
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
fun ServiceProviderCard(
    provider: FamilyFunctionDetails,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = provider.name,
        village = provider.location,
        detailsNote = listOfNotNull(
            provider.services.takeIf { it.isNotBlank() },
            provider.startingPrice.takeIf { it.isNotBlank() }
        ).joinToString(" • "),
        iconPainter = painterResource(id = R.drawable.person),
        imageUrl = provider.image,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun FamilyFunctionDetailsScreenPreview() {
    AapanGavTheme {
        FamilyFunctionDetailsScreen(
            state = FamilyFunctionState(
                familyFunctionDetails = listOf(
                    FamilyFunctionDetails(
                        name = "Baba Amarnath Tent House",
                        location = "Kalyanpur (Near Block Office)",
                        services = "Waterproof Pandal, Light & Seating",
                        startingPrice = "₹15,000"
                    )
                )
            ),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {}
        )
    }
}
