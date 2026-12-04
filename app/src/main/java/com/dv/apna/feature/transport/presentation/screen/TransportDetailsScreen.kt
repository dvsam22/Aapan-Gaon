package com.dv.apna.feature.transport.presentation.screen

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
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.TransportSkeleton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.transport.domain.model.TransportDetails
import com.dv.apna.feature.transport.presentation.effect.TransportEffect
import com.dv.apna.feature.transport.presentation.event.TransportEvent
import com.dv.apna.feature.transport.presentation.state.TransportState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.Brush
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.components.AapanGavSearchBar
import com.dv.apna.core.components.StandardServiceCard
import com.dv.apna.core.components.PaginationLoadMoreFooter
import com.dv.apna.core.components.rememberPaginationState
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun TransportDetailsScreen(
    state: TransportState,
    onEvent: (TransportEvent) -> Unit,
    effect: Flow<TransportEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                TransportEffect.NavigateBack -> onNavigateBack()
                is TransportEffect.DialPhone -> {
                    // Handled in NavGraph
                }
                else -> {}
            }
        }
    }

    var searchQuery by rememberSaveable { mutableStateOf("") }
    val filteredTransportDetails = remember(state.transportDetails, searchQuery) {
        if (searchQuery.isBlank()) {
            state.transportDetails
        } else {
            state.transportDetails.filter { transport ->
                transport.name.contains(searchQuery, ignoreCase = true) ||
                transport.vehicleType.contains(searchQuery, ignoreCase = true) ||
                transport.location.contains(searchQuery, ignoreCase = true) ||
                transport.contact.contains(searchQuery, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredTransportDetails)

    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl("transport", state.selectedCategory)
    val dynamicTitle = com.dv.apna.core.components.rememberSubCategoryTitle("transport", state.selectedCategory)
    val title = dynamicTitle ?: state.selectedCategoryTitle?.asString() ?: state.selectedCategory

    com.dv.apna.core.components.ServiceDetailsScaffold(
        title = stringResource(id = R.string.details_title, title),
        availableCount = filteredTransportDetails.size,
        onBackClick = { onEvent(TransportEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = searchQuery,
        onSearchQueryChange = {
            searchQuery = it
            pagination.reset()
        },
        isLoading = state.isLoading,
        isEmpty = filteredTransportDetails.isEmpty() && state.error == null,
        emptyMessage = if (searchQuery.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_vehicles_found),
        errorMessage = state.error?.asString(),
        onRetry = { /* Refresh handled upstream */ },
        listState = pagination.listState,
        skeletonContent = { TransportSkeleton() }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, transport -> if (transport.id.isNotBlank()) transport.id else "${transport.name}_$index" }
        ) { _, transport ->
            TransportVehicleCard(
                transport = transport,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(TransportEvent.CallClick(transport.contact)) }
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
        item(key = "banner_ad_item") {
            BannerAdView(remoteConfigManager = remoteConfigManager)
        }
    }
}

@Composable
fun TransportDetailsTopBar(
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
fun TransportVehicleCard(
    transport: TransportDetails,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = transport.name,
        village = transport.location,
        detailsNote = transport.vehicleType,
        iconVector = Icons.Default.Person,
        imageUrl = transport.image,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun TransportDetailsScreenPreview() {
    AapanGavTheme {
        TransportDetailsScreen(
            state = TransportState(
                selectedCategory = "Tractor",
                transportDetails = listOf(
                    TransportDetails(
                        name = "Sohan Singh",
                        location = "Rampur Village (Near Middle School)",
                        vehicleType = "Tractor - Mahindra 575",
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
