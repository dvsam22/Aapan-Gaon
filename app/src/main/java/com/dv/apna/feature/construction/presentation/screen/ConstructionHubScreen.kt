package com.dv.apna.feature.construction.presentation.screen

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowCircleRight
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.theme.AapanGavTheme
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.construction.presentation.effect.ConstructionEffect
import com.dv.apna.feature.construction.presentation.event.ConstructionEvent
import com.dv.apna.feature.construction.presentation.state.ConstructionState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.Painter
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun ConstructionHubScreen(
    state: ConstructionState,
    onEvent: (ConstructionEvent) -> Unit,
    effect: Flow<ConstructionEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onNavigateToBricks: () -> Unit,
    onNavigateToMaterialShops: () -> Unit,
    onNavigateToHardwareShops: () -> Unit,
    onNavigateToLinterMachine: () -> Unit,
    onNavigateToShuttering: () -> Unit,
    onNavigateToCategory: (categoryId: String, title: String) -> Unit = { _, _ -> },
    onNavigateToWorkerCategory: (labourCategoryId: String) -> Unit = {}
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                ConstructionEffect.NavigateBack -> onNavigateBack()
                ConstructionEffect.NavigateToBricks -> onNavigateToBricks()
                ConstructionEffect.NavigateToMaterialShops -> onNavigateToMaterialShops()
                ConstructionEffect.NavigateToHardwareShops -> onNavigateToHardwareShops()
                ConstructionEffect.NavigateToLinterMachine -> onNavigateToLinterMachine()
                ConstructionEffect.NavigateToShuttering -> onNavigateToShuttering()
                is ConstructionEffect.NavigateToCategory -> onNavigateToCategory(effect.categoryId, effect.title)
                is ConstructionEffect.NavigateToWorkerCategory -> onNavigateToWorkerCategory(effect.labourCategoryId)
            }
        }
    }

    val (constructionCat, subCategories) = com.dv.apna.core.components.rememberSubCategoriesFor("construction")
    val heroImageUrl = constructionCat?.iconUrl
    val searchQueryState = remember { mutableStateOf("") }
    val searchQuery = searchQueryState.value

    val filteredOptions = remember(subCategories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) subCategories else subCategories.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    com.dv.apna.core.components.ServiceHubScaffold(
        title = constructionCat?.title?.takeIf { it.isNotBlank() } ?: stringResource(id = R.string.construction_hub),
        onBackClick = onNavigateBack,
        heroImageUrl = heroImageUrl,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQueryState.value = it }
    ) {
        items(filteredOptions.size) { index ->
            val sub = filteredOptions[index]
            val subImg = sub.iconUrl?.takeIf { it.isNotBlank() } ?: heroImageUrl
            com.dv.apna.core.components.ServiceHubOptionCard(
                title = sub.title,
                subtitle = sub.subtitle.ifBlank { "Construction Services" },
                imageUrl = subImg,
                fallbackIcon = com.dv.apna.core.components.resolveCategoryIconRes(sub.iconKey, R.drawable.construction),
                onClick = {
                    when (sub.id) {
                        "bricks" -> onEvent(ConstructionEvent.BricksClick)
                        "materials" -> onEvent(ConstructionEvent.MaterialShopsClick)
                        "hardware" -> onEvent(ConstructionEvent.HardwareShopsClick)
                        "linter_machine" -> onEvent(ConstructionEvent.LinterMachineClick)
                        "shuttering" -> onEvent(ConstructionEvent.ShutteringClick)
                        "construction_contractor" -> onEvent(ConstructionEvent.WorkerCategoryClick("rajmistri"))
                        "construction_electrician" -> onEvent(ConstructionEvent.WorkerCategoryClick("electrician"))
                        "construction_plumber" -> onEvent(ConstructionEvent.WorkerCategoryClick("plumber"))
                        "construction_painter" -> onEvent(ConstructionEvent.WorkerCategoryClick("painter"))
                        "construction_carpenter_furniture" -> onEvent(ConstructionEvent.WorkerCategoryClick("carpenter"))
                        "labour" -> onEvent(ConstructionEvent.WorkerCategoryClick("labour"))
                        else -> onEvent(ConstructionEvent.CategoryClick(sub.id, sub.title))
                    }
                }
            )
        }
        item {
            BannerAdView(remoteConfigManager = remoteConfigManager)
        }
    }
}

@Composable
fun ConstructionTopBar(onBackClick: () -> Unit) {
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
            text = stringResource(id = R.string.construction_hub),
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
fun ConstructionOptionCard(
    title: String,
    icon: Painter,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(62.sdp())
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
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
                        text = title,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.ssp()
                        ),
                        color = Color.Black,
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
fun ConstructionHubScreenPreview() {
    AapanGavTheme {
        ConstructionHubScreen(
            state = ConstructionState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {},
            onNavigateToBricks = {},
            onNavigateToMaterialShops = {},
            onNavigateToHardwareShops = {},
            onNavigateToLinterMachine = {},
            onNavigateToShuttering = {}
        )
    }
}
