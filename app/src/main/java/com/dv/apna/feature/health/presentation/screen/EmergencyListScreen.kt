package com.dv.apna.feature.health.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.HealthSkeleton
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.health.domain.model.DoctorModel
import com.dv.apna.feature.health.presentation.effect.HealthEffect
import com.dv.apna.feature.health.presentation.event.HealthEvent
import com.dv.apna.feature.health.presentation.state.HealthState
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
import com.dv.apna.core.common.UiText

@Composable
fun EmergencyListScreen(
    title: String,
    list: List<DoctorModel>,
    isLoading: Boolean,
    error: UiText?,
    onEvent: (HealthEvent) -> Unit,
    effect: Flow<HealthEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onDialPhone: (String) -> Unit
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                HealthEffect.NavigateBack -> onNavigateBack()
                is HealthEffect.DialPhone -> onDialPhone(effect.phone)
                else -> {}
            }
        }
    }

    val searchQueryState = rememberSaveable { mutableStateOf("") }
    val query = searchQueryState.value
    val filteredList = remember(list, query) {
        if (query.isBlank()) {
            list
        } else {
            list.filter { item ->
                item.name.contains(query, ignoreCase = true) ||
                item.specialization.contains(query, ignoreCase = true) ||
                item.address.contains(query, ignoreCase = true) ||
                item.phone.contains(query, ignoreCase = true)
            }
        }
    }
    val pagination = rememberPaginationState(items = filteredList)
    val categories = rememberServiceCategories()
    val heroImageUrl = remember(categories) {
        categories.find { it.id == "health" }?.iconUrl
    }

    ServiceDetailsScaffold(
        title = title,
        availableCount = filteredList.size,
        onBackClick = { onEvent(HealthEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = query,
        onSearchQueryChange = {
            searchQueryState.value = it
            pagination.reset()
        },
        isLoading = isLoading,
        isEmpty = filteredList.isEmpty() && error == null,
        emptyMessage = if (query.isNotEmpty()) stringResource(id = R.string.no_results_found) else stringResource(id = R.string.no_records_found),
        errorMessage = error?.asString(),
        onRetry = { /* TODO: Refresh */ },
        listState = pagination.listState,
        skeletonContent = { HealthSkeleton() },
        bannerContent = { BannerAdView(remoteConfigManager = remoteConfigManager) }
    ) {
        itemsIndexed(
            items = pagination.visibleItems,
            key = { index, item -> if (item.id.isNotBlank()) item.id else "${item.name}_$index" }
        ) { _, item ->
            EmergencyItemCard(
                name = item.name,
                address = item.address,
                type = item.specialization,
                phone = item.phone,
                fallbackImageUrl = heroImageUrl,
                onCallClick = { onEvent(HealthEvent.CallClick(item.phone)) }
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
fun EmergencyTopBar(title: String, onBackClick: () -> Unit) {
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

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.ssp()
            ),
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 46.sdp())
        )
    }
}

@Composable
fun EmergencyItemCard(
    name: String,
    address: String,
    type: String,
    phone: String,
    fallbackImageUrl: String? = null,
    onCallClick: () -> Unit
) {
    StandardServiceCard(
        name = name,
        village = address,
        detailsNote = type,
        iconVector = Icons.Default.Person,
        fallbackImageUrl = fallbackImageUrl,
        onCallClick = onCallClick
    )
}
