package com.dv.apna.feature.mandi.presentation.screen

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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Person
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.components.LocalBuyerSkeleton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.mandi.domain.model.LocalBuyerModel
import com.dv.apna.feature.mandi.presentation.effect.MandiEffect
import com.dv.apna.feature.mandi.presentation.event.MandiEvent
import com.dv.apna.feature.mandi.presentation.state.MandiState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.platform.LocalContext
import com.dv.apna.core.utils.dial

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.dv.apna.core.components.AapanGavEmptyData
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
fun LocalBuyersScreen(
    state: MandiState,
    onEvent: (MandiEvent) -> Unit,
    effect: Flow<MandiEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    customTitle: String? = null,
    categoryId: String = "local_buyers"
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                MandiEffect.NavigateBack -> onNavigateBack()
                is MandiEffect.DialPhone -> {
                    context.dial(effect.phone)
                }
                else -> {}
            }
        }
    }

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value
    val filteredBuyers = remember(state.localBuyers, query) {
        if (query.isBlank()) {
            state.localBuyers
        } else {
            state.localBuyers.filter { b ->
                b.name.contains(query, ignoreCase = true) ||
                b.category.contains(query, ignoreCase = true) ||
                b.address.contains(query, ignoreCase = true) ||
                b.contact.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredBuyers)
    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl("mandi", categoryId)

    ServiceDetailsScaffold(
        title = customTitle ?: stringResource(id = R.string.local_buyers),
        availableCount = filteredBuyers.size,
        onBackClick = { onEvent(MandiEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = state.isLocalBuyersLoading,
        isEmpty = filteredBuyers.isEmpty() && state.error == null,
        emptyMessage = if (query.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_records_found),
        errorMessage = state.error?.asString(),
        onRetry = { /* TODO: Refresh */ },
        listState = pagination.listState,
        skeletonContent = { LocalBuyerSkeleton() },
        bannerContent = { BannerAdView(remoteConfigManager = remoteConfigManager) }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, buyer -> if (buyer.id.isNotBlank()) buyer.id else "${buyer.name}_$index" }
        ) { index, buyer ->
            LocalBuyerCard(
                buyer = buyer,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(MandiEvent.CallClick(buyer.contact)) }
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
fun LocalBuyersTopBar(
    title: String,
    availableCount: Int,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp(), vertical = 16.sdp()),
        contentAlignment = Alignment.CenterStart
    ) {
        Surface(
            modifier = Modifier
                .width(34.sdp())
                .height(46.sdp())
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
                    contentDescription = "Back",
                    modifier = Modifier.size(20.sdp()),
                    tint = Color.Black
                )
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 46.sdp()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 16.ssp()
                ),
                color = Color.Black,
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
            )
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
fun LocalBuyerCard(
    buyer: LocalBuyerModel,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = buyer.name,
        village = buyer.address,
        detailsNote = buyer.category,
        iconVector = Icons.Default.Person,
        imageUrl = buyer.image,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun LocalBuyersScreenPreview() {
    AapanGavTheme {
        LocalBuyersScreen(
            state = MandiState(
                localBuyers = listOf(
                    LocalBuyerModel(
                        name = "Ramchand",
                        address = "Rampur Village (Near Middle School)",
                        category = "Vegetables",
                        contact = "1234567890"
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
