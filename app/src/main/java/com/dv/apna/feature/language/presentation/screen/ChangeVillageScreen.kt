package com.dv.apna.feature.language.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.dv.apna.R
import com.dv.apna.core.components.AapanGavButton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.language.domain.model.VillageModel
import com.dv.apna.feature.language.presentation.effect.LanguageEffect
import com.dv.apna.feature.language.presentation.event.LanguageEvent
import com.dv.apna.feature.language.presentation.state.LanguageState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import androidx.compose.ui.graphics.Brush
import com.dv.apna.core.ads.BannerAdView
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.theme.MintGradientEnd
import com.dv.apna.core.theme.MintGradientMiddle
import com.dv.apna.core.theme.MintGradientStart
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun ChangeVillageScreen(
    state: LanguageState,
    onEvent: (LanguageEvent) -> Unit,
    effect: Flow<LanguageEffect>,
    remoteConfigManager: RemoteConfigManager,
    onNavigateBack: () -> Unit,
) {
    LaunchedEffect(Unit) {
        effect.collectLatest { effect ->
            when (effect) {
                LanguageEffect.NavigateToHome -> onNavigateBack()
                LanguageEffect.NavigateBack -> onNavigateBack()
            }
        }
    }

    val btnBottomMargin = 60.sdp()
    val btnHorizontalMargin = 16.sdp()

    ConstraintLayout(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(MintGradientStart, MintGradientMiddle, MintGradientEnd)))
    ) {
        val (bottomImage, mainContent, btnSave) = createRefs()

        // Bottom Decoration Image
        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .constrainAs(bottomImage) {
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                },
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .constrainAs(mainContent) {
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    start.linkTo(parent.start)
                    end.linkTo(parent.end)
                }
        ) {
            ChangeVillageTopBar(onBackClick = onNavigateBack)

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.sdp(), vertical = 20.sdp())
            ) {
                VillageSelector(
                    villages = state.villages,
                    selectedVillage = state.selectedVillage,
                    onVillageSelected = { 
                        onEvent(LanguageEvent.SelectVillage(it))
                    }
                )
                Spacer(modifier = Modifier.height(24.sdp()))
                BannerAdView(remoteConfigManager = remoteConfigManager)
            }
        }

        AapanGavButton(
            text = stringResource(id = R.string.save_changes),
            onClick = { onEvent(LanguageEvent.Continue) },
            enabled = state.selectedVillage != null,
            modifier = Modifier
                .navigationBarsPadding()
                .constrainAs(btnSave) {
                    bottom.linkTo(parent.bottom, margin = btnBottomMargin)
                    start.linkTo(parent.start, margin = btnHorizontalMargin)
                    end.linkTo(parent.end, margin = btnHorizontalMargin)
                    width = Dimension.fillToConstraints
                }
        )
    }
}

@Composable
fun ChangeVillageTopBar(onBackClick: () -> Unit) {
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
            text = stringResource(id = R.string.change_village),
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VillageSelector(
    villages: List<VillageModel>,
    selectedVillage: VillageModel?,
    onVillageSelected: (VillageModel) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = Modifier.fillMaxWidth()
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(42.sdp())
                .menuAnchor(MenuAnchorType.PrimaryEditable, true)
                .background(Color(0xFFEFFAF6), RoundedCornerShape(12.sdp()))
                .padding(horizontal = 16.sdp()),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = selectedVillage?.villageName ?: stringResource(id = R.string.select_here_bilingual),
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = 12.ssp(),
                        color = if (selectedVillage == null) Color(0xFF8391A1) else Color.Black
                    )
                )
                Icon(
                    painter = painterResource(R.drawable.arrow_left),
                    contentDescription = null,
                    tint = Color.Black,
                    modifier = Modifier.size(18.sdp()).rotate(-90f)
                )
            }
        }
        Spacer(modifier = Modifier.height(5.sdp()))
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.border(1.sdp(), Color(0xFF38C792), RoundedCornerShape(12.sdp())),
            containerColor = Color.White,
            shape = RoundedCornerShape(12.sdp())
        ) {
            if (villages.isEmpty()) {
                DropdownMenuItem(
                    text = { Text(stringResource(id = R.string.no_villages_found), color = Color.Gray) },
                    onClick = { expanded = false }
                )
            } else {
                villages.forEachIndexed { index, village ->
                    val isSelected = village.id == selectedVillage?.id
                    DropdownMenuItem(
                        text = {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = village.villageName,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 12.ssp(),
                                            color = Color.Black,
                                            fontWeight = FontWeight.Medium
                                        )
                                    )
                                    Text(
                                        text = "${village.district}, ${village.state}",
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontSize = 10.ssp(),
                                            color = Color.Gray
                                        )
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .size(16.sdp())
                                        .border(1.sdp(), Color(0xFF38C792), CircleShape)
                                        .padding(3.sdp())
                                ) {
                                    if (isSelected) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .background(Color(0xFF38C792), CircleShape)
                                        )
                                    }
                                }
                            }
                        },
                        onClick = {
                            onVillageSelected(village)
                            expanded = false
                        }
                    )
                    if (index < villages.size - 1) {
                        HorizontalDivider(
                            modifier = Modifier.padding(horizontal = 12.sdp()),
                            thickness = 1.sdp(),
                            color = Color(0xFF38C792).copy(alpha = 0.3f)
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun ChangeVillageScreenPreview() {
    AapanGavTheme {
        ChangeVillageScreen(
            state = LanguageState(),
            onEvent = {},
            effect = emptyFlow(),
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = {}
        )
    }
}
