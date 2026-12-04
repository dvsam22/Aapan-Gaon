package com.dv.apna.feature.construction.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.ConstructionSkeleton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.construction.domain.model.ConstructionItemModel
import com.dv.apna.feature.construction.presentation.effect.ConstructionDetailEffect
import com.dv.apna.feature.construction.presentation.event.ConstructionDetailEvent
import com.dv.apna.feature.construction.presentation.state.ConstructionDetailState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.platform.LocalContext
import com.dv.apna.core.utils.dial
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
fun ConstructionDetailScreen(
    title: String,
    categoryId: String = "",
    state: ConstructionDetailState,
    onEvent: (ConstructionDetailEvent) -> Unit,
    effect: Flow<ConstructionDetailEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                is ConstructionDetailEffect.NavigateBack -> onNavigateBack()
                is ConstructionDetailEffect.DialPhone -> {
                    context.dial(effect.phone)
                }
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
                item.address.contains(query, ignoreCase = true) ||
                item.phone.contains(query, ignoreCase = true) ||
                item.products.any { p ->
                    p.name.contains(query, ignoreCase = true) ||
                    p.price.contains(query, ignoreCase = true)
                }
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredItems)

    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl("construction", categoryId)

    com.dv.apna.core.components.ServiceDetailsScaffold(
        title = title,
        availableCount = filteredItems.size,
        onBackClick = { onEvent(ConstructionDetailEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = state.isLoading,
        isEmpty = filteredItems.isEmpty() && state.error == null,
        emptyMessage = if (query.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_records_found),
        errorMessage = state.error?.asString(),
        onRetry = { onEvent(ConstructionDetailEvent.Refresh) },
        listState = pagination.listState,
        skeletonContent = { ConstructionSkeleton() }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, item -> if (item.id.isNotBlank()) item.id else "${item.name}_$index" }
        ) { _, item ->
            ConstructionItemCard(
                item = item,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(ConstructionDetailEvent.CallClick(item.phone)) }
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
fun ConstructionDetailTopBar(title: String, onBackClick: () -> Unit, availableCount: Int) {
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
                    contentDescription = stringResource(id = R.string.back),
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
fun ConstructionItemCard(
    item: ConstructionItemModel,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = item.name,
        village = item.address,
        detailsNote = item.details.ifBlank {
            item.products.joinToString("\n") { "${it.name} - ₹${it.price} / ${it.unit}" }
        },
        iconPainter = painterResource(id = R.drawable.construction),
        imageUrl = item.image,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun ConstructionDetailScreenPreview() {
    AapanGavTheme {
        ConstructionDetailScreen(
            title = "Linter Machine",
            state = ConstructionDetailState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {}
        )
    }
}
