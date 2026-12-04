package com.dv.apna.core.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.dv.apna.R
import com.dv.apna.core.catalog.data.DefaultServiceCatalog
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.presentation.ServiceCatalogViewModel
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp

@Composable
fun rememberServiceCategories(): List<ServiceCategoryModel> {
    if (LocalInspectionMode.current) return DefaultServiceCatalog.categories
    val vm: ServiceCatalogViewModel = hiltViewModel()
    return vm.categories.collectAsStateWithLifecycle().value
}

@Composable
fun rememberSubCategoryImageUrl(
    categoryId: String,
    vararg subCategoryIds: String
): String? {
    val categories = rememberServiceCategories()
    return remember(categories, categoryId, *subCategoryIds) {
        val cat = categories.find { it.id == categoryId }
        val subUrl = subCategoryIds
            .asSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { subId ->
                cat?.subCategories
                    ?.find { it.id.equals(subId, ignoreCase = true) }
                    ?.iconUrl
                    ?.takeIf { it.isNotBlank() }
            }
            .firstOrNull()
        subUrl ?: cat?.iconUrl
    }
}

@Composable
fun rememberSubCategoryTitle(
    categoryId: String,
    vararg subCategoryIds: String
): String? {
    val categories = rememberServiceCategories()
    return remember(categories, categoryId, *subCategoryIds) {
        val cat = categories.find { it.id == categoryId }
        subCategoryIds
            .asSequence()
            .filter { it.isNotBlank() }
            .mapNotNull { subId ->
                cat?.subCategories
                    ?.find { it.id.equals(subId, ignoreCase = true) }
                    ?.title
                    ?.takeIf { it.isNotBlank() }
            }
            .firstOrNull()
    }
}

@Composable
fun rememberSubCategoriesFor(
    categoryId: String
): Pair<ServiceCategoryModel?, List<com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel>> {
    val categories = rememberServiceCategories()
    return remember(categories, categoryId) {
        val cat = categories.find { it.id == categoryId }
        val subs = if (cat != null) {
            cat.subCategories
        } else {
            DefaultServiceCatalog.categories.find { it.id == categoryId }?.subCategories.orEmpty()
        }
        cat to subs
    }
}

@DrawableRes
fun resolveCategoryIconRes(
    iconKey: String,
    @DrawableRes fallback: Int = R.drawable.construction
): Int = when (iconKey.trim().lowercase()) {
    "construction" -> R.drawable.construction
    "rajmistri" -> R.drawable.rajmistri
    "bricks", "iv_bricks" -> R.drawable.iv_bricks
    "sand", "materials", "iv_material_shpos" -> R.drawable.iv_material_shpos
    "hardware", "hardware_shops" -> R.drawable.hardware_shops
    "ic_decor" -> R.drawable.ic_decor
    "transport" -> R.drawable.transport
    "ic_linter_machine" -> R.drawable.ic_linter_machine
    "ic_shuttering" -> R.drawable.ic_shuttering
    "electrician" -> R.drawable.electrician
    "plumber" -> R.drawable.plumber
    "painter" -> R.drawable.painter
    "carpenter" -> R.drawable.carpenter
    "labour" -> R.drawable.labour
    "mandi" -> R.drawable.mandi
    "crops" -> R.drawable.crops
    "local_buyer" -> R.drawable.local_buyer
    "doctor" -> R.drawable.doctor
    "hospital" -> R.drawable.hospital
    "medical_store", "pharmecy" -> R.drawable.pharmecy
    "hospital_bed" -> R.drawable.hospital_bed
    "ic_organic_remedy" -> R.drawable.ic_organic_remedy
    "pickup" -> R.drawable.pickup
    "iv_car" -> R.drawable.iv_car
    "ic_loader" -> R.drawable.ic_loader
    "ic_jcb" -> R.drawable.ic_jcb
    "person" -> R.drawable.person
    "ic_tent" -> R.drawable.ic_decor
    "ic_catering" -> R.drawable.ic_catering
    "ic_dj_sound", "ic_music" -> R.drawable.ic_music
    "ic_marriage_hall" -> R.drawable.ic_marriage_hall
    "ic_camera" -> R.drawable.ic_camera
    "ic_family_function" -> R.drawable.ic_family_function
    "receipt" -> R.drawable.receipt
    "tailor" -> R.drawable.tailor
    "ic_coaching" -> R.drawable.ic_coaching
    "ic_school" -> R.drawable.ic_school
    "ic_teacher" -> R.drawable.ic_teacher
    "ic_computer_skill" -> R.drawable.ic_computer_skill
    "ic_education", "education" -> R.drawable.ic_education
    "ic_document_munshi" -> R.drawable.ic_document_munshi
    "ic_shield_alert" -> R.drawable.ic_shield_alert
    "ic_lawyer", "legal_panchayat" -> R.drawable.ic_lawyer
    "wallet" -> R.drawable.wallet
    "ic_panchayat_leader" -> R.drawable.ic_panchayat_leader
    "ic_elders_respected" -> R.drawable.ic_elders_respected
    "ic_lawyer_leader" -> R.drawable.ic_lawyer_leader
    "ic_cooking_pot" -> R.drawable.ic_cooking_pot
    "market" -> R.drawable.market
    "ic_lightbulb" -> R.drawable.ic_lightbulb
    "ic_shopping_checklist" -> R.drawable.ic_shopping_checklist
    "local_news", "news" -> R.drawable.local_news
    else -> fallback
}

/**
 * Shared Hub Screen scaffold matching the hero-header + search pill + thumbnail list design.
 */
@Composable
fun ServiceHubScaffold(
    title: String,
    onBackClick: () -> Unit,
    heroImageUrl: String? = null,
    subtitle: String = "Find trusted local services",
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchPlaceholder: String = "Search or speak a service...",
    listState: LazyListState = rememberLazyListState(),
    bannerContent: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    val launchVoiceSearch = if (onSearchQueryChange != null) {
        com.dv.apna.feature.home.presentation.component.rememberVoiceSearchLauncher(
            prompt = searchPlaceholder,
            onTextRecognized = { recognized -> onSearchQueryChange(recognized) }
        )
    } else null
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFF7FBF9))
    ) {
        // Bottom village landscape illustration
        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter),
            contentScale = ContentScale.FillWidth
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .navigationBarsPadding()
        ) {
            // 2-Layer Hero Header matching ServiceCard (white outer frame + full-bleed photo inside)
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(bottomStart = 22.sdp(), bottomEnd = 22.sdp()),
                color = Color.White,
                shadowElevation = 4.sdp()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.sdp(), end = 4.sdp(), bottom = 4.sdp())
                        .clip(RoundedCornerShape(bottomStart = 18.sdp(), bottomEnd = 18.sdp()))
                        .background(Color(0xFFEFFAF6))
                ) {
                    if (!heroImageUrl.isNullOrBlank()) {
                        AppAsyncImage(
                            model = heroImageUrl,
                            contentDescription = title,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.Crop,
                            alignment = Alignment.TopCenter,
                            loaderSize = 22.dp
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .statusBarsPadding()
                            .padding(start = 16.sdp(), end = 16.sdp(), top = 10.sdp(), bottom = 14.sdp())
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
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

                            Spacer(modifier = Modifier.width(10.sdp()))

                            Box(contentAlignment = Alignment.Center) {
                                Image(
                                    painter = painterResource(id = R.drawable.bg_brush_stroke_green),
                                    contentDescription = null,
                                    modifier = Modifier.matchParentSize(),
                                    contentScale = ContentScale.FillBounds,
                                    colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Color(0xFFE91E63))
                                )
                                Text(
                                    text = com.dv.apna.core.theme.bilingualText(title),
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 13.ssp(),
                                        lineHeight = 17.ssp()
                                    ),
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 18.sdp(), vertical = 7.sdp())
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(34.sdp()))

                        Box(contentAlignment = Alignment.Center) {
                            Image(
                                painter = painterResource(id = R.drawable.bg_brush_stroke_green),
                                contentDescription = null,
                                modifier = Modifier.matchParentSize(),
                                contentScale = ContentScale.FillBounds
                            )
                            Text(
                                text = com.dv.apna.core.theme.bilingualText(subtitle),
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 11.ssp(),
                                    fontWeight = FontWeight.SemiBold
                                ),
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(horizontal = 18.sdp(), vertical = 6.sdp())
                            )
                        }

                    if (onSearchQueryChange != null) {
                        Spacer(modifier = Modifier.height(14.sdp()))
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.sdp()),
                            shape = RoundedCornerShape(22.sdp()),
                            color = Color.White,
                            shadowElevation = 4.sdp(),
                            border = BorderStroke(1.dp, Color(0xFFE3EFE9))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 14.sdp()),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = Color(0xFF138A4B),
                                    modifier = Modifier.size(18.sdp())
                                )
                                Spacer(modifier = Modifier.width(10.sdp()))
                                Box(
                                    modifier = Modifier.weight(1f),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = searchPlaceholder,
                                            style = TextStyle(
                                                fontSize = 13.ssp(),
                                                color = Color(0xFF7A8C84)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    BasicTextField(
                                        value = searchQuery,
                                        onValueChange = onSearchQueryChange,
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = 13.ssp(),
                                            color = Color(0xFF112922)
                                        ),
                                        cursorBrush = SolidColor(Color(0xFF138A4B)),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                                if (searchQuery.isNotEmpty()) {
                                    IconButton(
                                        onClick = { onSearchQueryChange("") },
                                        modifier = Modifier.size(28.sdp())
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = "Clear",
                                            tint = Color(0xFF5E7168),
                                            modifier = Modifier.size(16.sdp())
                                        )
                                    }
                                } else if (launchVoiceSearch != null) {
                                    Surface(
                                        modifier = Modifier
                                            .size(30.sdp())
                                            .clickable(
                                                interactionSource = remember { MutableInteractionSource() },
                                                indication = null
                                            ) { launchVoiceSearch() },
                                        shape = CircleShape,
                                        color = Color(0xFFEFFAF6)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                painter = painterResource(id = R.drawable.ic_mic_voice),
                                                contentDescription = "Voice search",
                                                tint = Color(0xFF2CA074),
                                                modifier = Modifier.size(16.sdp())
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

            LazyColumn(
                state = listState,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentPadding = PaddingValues(
                    start = 16.sdp(),
                    end = 16.sdp(),
                    top = 8.sdp(),
                    bottom = 24.sdp()
                ),
                verticalArrangement = Arrangement.spacedBy(10.sdp()),
                content = content
            )

            if (bannerContent != null) {
                bannerContent()
            }
        }
    }
}

/**
 * Shared Details Screen scaffold matching the hero header + green badge + voice search + list/skeleton/empty state.
 */
@Composable
fun ServiceDetailsScaffold(
    title: String,
    availableCount: Int,
    onBackClick: () -> Unit,
    heroImageUrl: String? = null,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit,
    isLoading: Boolean = false,
    isEmpty: Boolean = false,
    emptyMessage: String = stringResource(id = R.string.no_records_found),
    onEmptyActionClick: (() -> Unit)? = null,
    errorMessage: String? = null,
    onRetry: (() -> Unit)? = null,
    listState: LazyListState = rememberLazyListState(),
    skeletonContent: @Composable () -> Unit = { LabourSkeleton() },
    bannerContent: (@Composable () -> Unit)? = null,
    content: LazyListScope.() -> Unit
) {
    ServiceHubScaffold(
        title = title,
        onBackClick = onBackClick,
        heroImageUrl = heroImageUrl,
        subtitle = stringResource(id = R.string.available, availableCount),
        searchQuery = searchQuery,
        onSearchQueryChange = onSearchQueryChange,
        listState = listState,
        bannerContent = bannerContent
    ) {
        when {
            errorMessage != null && onRetry != null -> item {
                AapanGavErrorScreen(message = errorMessage, onRetry = onRetry)
            }
            isLoading -> item { skeletonContent() }
            isEmpty -> item {
                AapanGavEmptyData(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.sdp()),
                    message = emptyMessage,
                    horizontalPadding = 0.dp,
                    onActionClick = onEmptyActionClick
                )
            }
            else -> content()
        }
    }
}

private fun Modifier.drawWithBehindBrushStroke(color: Color): Modifier =
    this.then(
        Modifier.drawBehind {
            val w = size.width
            val h = size.height
            val r = androidx.compose.ui.geometry.CornerRadius(h * 0.42f, h * 0.42f)
            rotate(degrees = -1.2f) {
                drawRoundRect(
                    color = color.copy(alpha = 0.30f),
                    topLeft = androidx.compose.ui.geometry.Offset(-w * 0.02f, h * 0.08f),
                    size = androidx.compose.ui.geometry.Size(w * 1.04f, h * 0.88f),
                    cornerRadius = r
                )
                // Main crisp brush swipe
                drawRoundRect(
                    color = color,
                    topLeft = androidx.compose.ui.geometry.Offset(0f, h * 0.04f),
                    size = androidx.compose.ui.geometry.Size(w, h * 0.92f),
                    cornerRadius = r
                )
            }
        }
    )

/**
 * Shared sub-category list card with 68x64 rounded photo thumbnail, title + subtitle, and mint arrow circle.
 */
@Composable
fun ServiceHubOptionCard(
    title: String,
    onClick: () -> Unit,
    subtitle: String? = null,
    imageUrl: String? = null,
    @DrawableRes fallbackIcon: Int = R.drawable.ic_shopping_checklist
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.sdp()),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.sdp())
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.sdp())
                .clip(RoundedCornerShape(10.sdp()))
                .background(Color(0xFFEFFAF6))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.sdp(), end = 10.sdp(), top = 4.sdp(), bottom = 4.sdp()),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .width(68.sdp())
                        .height(64.sdp())
                        .clip(RoundedCornerShape(8.sdp()))
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    if (!imageUrl.isNullOrBlank()) {
                        AppAsyncImage(
                            model = imageUrl,
                            contentDescription = title,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop,
                            loaderSize = 18.dp
                        )
                    } else {
                        Icon(
                            painter = painterResource(id = fallbackIcon),
                            contentDescription = title,
                            modifier = Modifier.size(26.sdp()),
                            tint = Color(0xFF138A4B)
                        )
                    }
                }

                Spacer(modifier = Modifier.width(10.sdp()))

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 4.sdp()),
                    verticalArrangement = Arrangement.Center
                ) {
                    val formattedTitle = remember(title) {
                        com.dv.apna.core.theme.bilingualText(title)
                    }
                    Text(
                        text = formattedTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Medium,
                            fontSize = 13.ssp(),
                            lineHeight = 16.ssp()
                        ),
                        color = Color(0xFF112922),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.sdp()))
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontSize = 11.ssp(),
                                fontWeight = FontWeight.Normal
                            ),
                            color = Color(0xFF5E7168),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Spacer(modifier = Modifier.width(8.sdp()))

                Box(
                    modifier = Modifier
                        .size(28.sdp())
                        .clip(CircleShape)
                        .background(Color(0xFFD6F4E1)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.arrow_left),
                        contentDescription = null,
                        modifier = Modifier
                            .size(14.sdp())
                            .graphicsLayer(rotationZ = 180f),
                        tint = Color(0xFF114B2F)
                    )
                }
            }
        }
    }
}
