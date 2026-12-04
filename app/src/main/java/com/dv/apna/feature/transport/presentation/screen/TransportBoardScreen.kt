package com.dv.apna.feature.transport.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.common.UiText
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.transport.domain.model.TransportService
import com.dv.apna.feature.transport.presentation.state.TransportState
import com.dv.apna.feature.transport.presentation.effect.TransportEffect
import com.dv.apna.feature.transport.presentation.event.TransportEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun TransportBoardScreen(
    state: TransportState,
    onEvent: (TransportEvent) -> Unit,
    effect: Flow<TransportEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onNavigateToCategory: (String, String) -> Unit
) {
    val context = LocalContext.current
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                TransportEffect.NavigateBack -> onNavigateBack()
                is TransportEffect.NavigateToCategory -> onNavigateToCategory(
                    effect.categoryId, effect.categoryName
                )

                else -> {}
            }
        }
    }

    val (transportCat, subCategories) = com.dv.apna.core.components.rememberSubCategoriesFor("transport")
    val heroImageUrl = transportCat?.iconUrl
    val searchQueryState = remember { androidx.compose.runtime.mutableStateOf("") }
    val searchQuery = searchQueryState.value
    val filteredServices = remember(subCategories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) subCategories else subCategories.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    com.dv.apna.core.components.ServiceHubScaffold(
        title = transportCat?.title?.takeIf { it.isNotBlank() } ?: stringResource(id = R.string.transport_rentals),
        onBackClick = onNavigateBack,
        heroImageUrl = heroImageUrl,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQueryState.value = it }
    ) {
        if (subCategories.isEmpty() && !state.isLoading) {
            item {
                AapanGavEmptyData(message = stringResource(id = R.string.no_records_found))
            }
        } else {
            items(filteredServices.size) { index ->
                val sub = filteredServices[index]
                val subImg = sub.iconUrl?.takeIf { it.isNotBlank() } ?: heroImageUrl
                com.dv.apna.core.components.ServiceHubOptionCard(
                    title = sub.title,
                    subtitle = sub.subtitle.ifBlank { "Rentals & Transport" },
                    imageUrl = subImg,
                    fallbackIcon = com.dv.apna.core.components.resolveCategoryIconRes(sub.iconKey, R.drawable.transport),
                    onClick = {
                        onEvent(TransportEvent.CategoryClick(sub.id, sub.title))
                    }
                )
            }
            item {
                BannerAdView(remoteConfigManager = remoteConfigManager)
            }
        }
    }
}

@Composable
fun TransportTopBar(onBackClick: () -> Unit) {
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
                    interactionSource = remember { MutableInteractionSource() }, indication = null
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
            text = stringResource(id = R.string.transport_rentals),
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold, fontSize = 16.ssp()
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
fun TransportOptionCard(
    title: String, icon: Painter, onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.sdp())
            .clickable(
                interactionSource = remember { MutableInteractionSource() }, indication = null
            ) { onClick() },
        shape = RoundedCornerShape(12.sdp()),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.sdp())
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.sdp())
                .background(Color(0xFFEFFAF6), RoundedCornerShape(8.sdp())),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 12.sdp()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        modifier = Modifier.size(42.sdp()),
                        shape = RoundedCornerShape(10.sdp()),
                        color = Color.White,
                        border = BorderStroke(1.sdp(), Color(0xFF38C792).copy(alpha = 0.4f))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = icon,
                                contentDescription = null,
                                modifier = Modifier.size(22.sdp())
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.sdp()))

                    Text(
                        text = title, style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium, fontSize = 14.ssp()
                        ), color = Color.Black,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.sdp()))

                Icon(
                    painter = painterResource(id = R.drawable.arrow_circle_right),
                    contentDescription = null,
                    modifier = Modifier.size(20.sdp()),
                    tint = Color(0xFF2CA074)
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransportBoardScreenPreview() {
    AapanGavTheme {
        TransportBoardScreen(
            state = TransportState(
            services = listOf(
                TransportService(
                    UiText.StringResource(R.string.tractor), R.drawable.transport, "tractor"
                ),
                TransportService(UiText.StringResource(R.string.car), R.drawable.iv_car, "car"),
                TransportService(
                    UiText.StringResource(R.string.pickup), R.drawable.pickup, "pickup"
                )
            )
        ),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {},
            onNavigateToCategory = { _, _ -> })
    }
}
