package com.dv.apna.core.catalog.presentation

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
import androidx.compose.foundation.layout.navigationBarsPadding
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dv.apna.R
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.catalog.ServiceIconMapper
import com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp

@Composable
fun DynamicHubScreen(
    categoryId: String,
    fallbackTitle: String,
    viewModel: DynamicHubViewModel,
    onNavigateBack: () -> Unit,
    onNavigateToSubCategory: (ServiceSubCategoryModel) -> Unit
) {
    val category by viewModel.observeCategory(categoryId).collectAsStateWithLifecycle(initialValue = null)
    val title = category?.title?.takeIf { it.isNotBlank() } ?: fallbackTitle
    val subCategories = category?.subCategories.orEmpty()
    val parentIconKey = category?.iconKey ?: categoryId
    val parentIconUrl = category?.iconUrl
    val searchQueryState = remember { androidx.compose.runtime.mutableStateOf("") }
    val searchQuery = searchQueryState.value
    val filteredSubs = remember(subCategories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) subCategories else subCategories.filter { it.title.contains(q, ignoreCase = true) }
    }

    com.dv.apna.core.components.ServiceHubScaffold(
        title = title,
        onBackClick = onNavigateBack,
        heroImageUrl = parentIconUrl,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQueryState.value = it }
    ) {
        items(filteredSubs, key = { it.id }) { subCategory ->
            com.dv.apna.core.components.ServiceHubOptionCard(
                title = subCategory.title,
                subtitle = title,
                imageUrl = subCategory.iconUrl?.takeIf { it.isNotBlank() } ?: parentIconUrl,
                fallbackIcon = ServiceIconMapper.resolve(subCategory.iconKey.ifBlank { parentIconKey }),
                onClick = { onNavigateToSubCategory(subCategory) }
            )
        }

        item {
            Spacer(modifier = Modifier.height(10.sdp()))
            BannerAdView(remoteConfigManager = RemoteConfigManager())
        }
    }
}

@Composable
private fun DynamicHubTopBar(
    title: String,
    onBackClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp(), vertical = 10.sdp())
    ) {
        Surface(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .size(width = 34.sdp(), height = 46.sdp())
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onBackClick
                ),
            shape = RoundedCornerShape(17.sdp()),
            color = Color(0xFFEFFAF6),
            border = BorderStroke(1.sdp(), Color(0xFFD6ECE3))
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.arrow_left),
                    contentDescription = stringResource(id = R.string.back),
                    tint = Color.Black,
                    modifier = Modifier.size(16.sdp())
                )
            }
        }

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.ssp()
            ),
            color = Color.Black,
            maxLines = 1,
            overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 46.sdp())
        )
    }
}

@Composable
private fun DynamicSubCategoryCard(
    subCategory: ServiceSubCategoryModel,
    parentIconKey: String,
    parentIconUrl: String?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = 6.sdp(),
                shape = RoundedCornerShape(12.sdp()),
                ambientColor = Color.Black.copy(alpha = 0.08f),
                spotColor = Color.Black.copy(alpha = 0.08f)
            )
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.sdp()),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.sdp(), Color(0xFF38C792).copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(62.sdp())
                .padding(horizontal = 12.sdp()),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.sdp())
                    .background(Color(0xFFEFFAF6), RoundedCornerShape(8.sdp())),
                contentAlignment = Alignment.Center
            ) {
                if (!parentIconUrl.isNullOrBlank()) {
                    com.dv.apna.core.components.AppAsyncImage(
                        model = parentIconUrl,
                        contentDescription = subCategory.title,
                        modifier = Modifier
                            .size(34.sdp())
                            .clip(RoundedCornerShape(6.sdp())),
                        contentScale = ContentScale.Crop,
                        loaderSize = 16.dp
                    )
                } else {
                    Icon(
                        painter = painterResource(id = ServiceIconMapper.resolve(parentIconKey)),
                        contentDescription = subCategory.title,
                        modifier = Modifier.size(22.sdp()),
                        tint = Color(0xFF2CA074)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.sdp()))

            val formattedTitle = remember(subCategory.title) {
                com.dv.apna.core.theme.bilingualText(subCategory.title)
            }
            Text(
                text = formattedTitle,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.ssp(),
                    color = Color.Black
                ),
                maxLines = 1,
                overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Spacer(modifier = Modifier.width(8.sdp()))

            Icon(
                painter = painterResource(id = R.drawable.arrow_circle_right),
                contentDescription = null,
                tint = Color(0xFF38C792),
                modifier = Modifier.size(20.sdp())
            )
        }
    }
}
