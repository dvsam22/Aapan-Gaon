package com.dv.apna.feature.health.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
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
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.dv.apna.R
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.health.presentation.effect.HealthEffect
import com.dv.apna.feature.health.presentation.event.HealthEvent
import com.dv.apna.feature.health.presentation.state.HealthState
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
fun HealthHubScreen(
    state: HealthState,
    onEvent: (HealthEvent) -> Unit,
    effect: Flow<HealthEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
    onNavigateToDoctors: () -> Unit,
    onNavigateToHospitals: () -> Unit,
    onNavigateToPharmacy: () -> Unit,
    onNavigateToAmbulance: () -> Unit,
    onNavigateToPolice: () -> Unit,
    onDialPhone: (String) -> Unit,
    onNavigateToCategory: (categoryId: String, title: String) -> Unit = { _, _ -> }
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                HealthEffect.NavigateBack -> onNavigateBack()
                is HealthEffect.DialPhone -> onDialPhone(effect.phone)
                HealthEffect.NavigateToDoctors -> onNavigateToDoctors()
                HealthEffect.NavigateToHospitals -> onNavigateToHospitals()
                HealthEffect.NavigateToPharmacy -> onNavigateToPharmacy()
                HealthEffect.NavigateToAmbulance -> onNavigateToAmbulance()
                HealthEffect.NavigateToPolice -> onNavigateToPolice()
                is HealthEffect.NavigateToCategory -> onNavigateToCategory(effect.categoryId, effect.title)
            }
        }
    }

    val (healthCat, subCategories) = com.dv.apna.core.components.rememberSubCategoriesFor("health")
    val heroImageUrl = healthCat?.iconUrl
    val searchQueryState = remember { androidx.compose.runtime.mutableStateOf("") }
    val searchQuery = searchQueryState.value

    val filteredOptions = remember(subCategories, searchQuery) {
        val q = searchQuery.trim()
        if (q.isEmpty()) subCategories else subCategories.filter {
            it.title.contains(q, ignoreCase = true) || it.subtitle.contains(q, ignoreCase = true)
        }
    }

    com.dv.apna.core.components.ServiceHubScaffold(
        title = healthCat?.title?.takeIf { it.isNotBlank() } ?: stringResource(id = R.string.health_emergency),
        onBackClick = { onEvent(HealthEvent.BackClick) },
        heroImageUrl = heroImageUrl,
        searchQuery = searchQuery,
        onSearchQueryChange = { searchQueryState.value = it }
    ) {
        items(filteredOptions.size) { index ->
            val sub = filteredOptions[index]
            val subImg = sub.iconUrl?.takeIf { it.isNotBlank() } ?: heroImageUrl
            com.dv.apna.core.components.ServiceHubOptionCard(
                title = sub.title,
                subtitle = sub.subtitle.ifBlank { "Health & Medical" },
                imageUrl = subImg,
                fallbackIcon = com.dv.apna.core.components.resolveCategoryIconRes(sub.iconKey, R.drawable.doctor),
                onClick = {
                    when (sub.id) {
                        "pharmacy" -> onEvent(HealthEvent.PharmacyClick)
                        "doctor" -> onEvent(HealthEvent.DoctorsClick)
                        "hospital" -> onEvent(HealthEvent.HospitalsClick)
                        else -> onEvent(HealthEvent.CategoryClick(sub.id, sub.title))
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
fun HealthTopBar(onBackClick: () -> Unit) {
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
            text = stringResource(id = R.string.health_emergency),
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
fun HealthOptionCard(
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
fun HealthHubScreenPreview() {
    AapanGavTheme {
        HealthHubScreen(
            state = HealthState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {},
            onNavigateToDoctors = {},
            onNavigateToHospitals = {},
            onNavigateToPharmacy = {},
            onNavigateToAmbulance = {},
            onNavigateToPolice = {},
            onDialPhone = {}
        )
    }
}
