package com.dv.apna.feature.labour.presentation.screen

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
import com.dv.apna.feature.labour.domain.model.LabourDetails
import com.dv.apna.feature.labour.presentation.effect.LabourEffect
import com.dv.apna.feature.labour.presentation.event.LabourEvent
import com.dv.apna.feature.labour.presentation.state.LabourState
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
fun LabourDetailsScreen(
    state: LabourState,
    onEvent: (LabourEvent) -> Unit,
    effect: Flow<LabourEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                LabourEffect.NavigateBack -> onNavigateBack()
                else -> {}
            }
        }
    }

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value
    val filteredLabourDetails = remember(state.labourDetails, query) {
        if (query.isBlank()) {
            state.labourDetails
        } else {
            state.labourDetails.filter { labour ->
                labour.name.contains(query, ignoreCase = true) ||
                labour.skills.contains(query, ignoreCase = true) ||
                labour.location.contains(query, ignoreCase = true) ||
                labour.charges.contains(query, ignoreCase = true) ||
                labour.contact.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredLabourDetails)

    val (parentCatId, subLookupIds) = when (state.selectedCategory.lowercase()) {
        "tailor", "tailor_gents_ladies" -> "fashion" to arrayOf("tailor_gents_ladies", "tailor")
        "rajmistri" -> "construction" to arrayOf("construction_contractor", "rajmistri")
        "electrician" -> "construction" to arrayOf("construction_electrician", "electrician")
        "plumber" -> "construction" to arrayOf("construction_plumber", "plumber")
        "painter" -> "construction" to arrayOf("construction_painter", "painter")
        "carpenter" -> "construction" to arrayOf("construction_carpenter_furniture", "carpenter")
        else -> "construction" to arrayOf(state.selectedCategory)
    }
    val heroImageUrl = com.dv.apna.core.components.rememberSubCategoryImageUrl(parentCatId, *subLookupIds)
    val dynamicTitle = com.dv.apna.core.components.rememberSubCategoryTitle(parentCatId, *subLookupIds)
    val title = dynamicTitle ?: state.selectedCategoryTitle?.asString() ?: state.selectedCategory

    com.dv.apna.core.components.ServiceDetailsScaffold(
        title = stringResource(id = R.string.details_title, title),
        availableCount = filteredLabourDetails.size,
        onBackClick = { onEvent(LabourEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = state.isLoading,
        isEmpty = filteredLabourDetails.isEmpty() && state.error == null,
        emptyMessage = if (query.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_workers),
        errorMessage = state.error?.asString(),
        onRetry = { onEvent(LabourEvent.Refresh) },
        listState = pagination.listState,
        skeletonContent = { LabourSkeleton() }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, labour -> if (labour.id.isNotBlank()) labour.id else "${labour.name}_$index" }
        ) { _, labour ->
            LabourWorkerCard(
                labour = labour,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { context.dial(labour.contact) }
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
fun LabourDetailsTopBar(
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
fun LabourWorkerCard(
    labour: LabourDetails,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = labour.name,
        village = labour.location,
        detailsNote = listOfNotNull(
            labour.skills.takeIf { it.isNotBlank() },
            labour.charges.takeIf { it.isNotBlank() }
        ).joinToString(" • "),
        iconPainter = painterResource(id = R.drawable.person),
        imageUrl = labour.image,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}

@Preview(showBackground = true)
@Composable
fun LabourDetailsScreenPreview() {
    AapanGavTheme {
        LabourDetailsScreen(
            state = LabourState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {}
        )
    }
}
