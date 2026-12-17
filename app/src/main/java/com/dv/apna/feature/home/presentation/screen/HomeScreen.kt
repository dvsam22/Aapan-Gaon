package com.dv.apna.feature.home.presentation.screen

import android.Manifest
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.dv.apna.BuildConfig
import com.dv.apna.R
import com.dv.apna.core.catalog.ServiceIconMapper
import com.dv.apna.core.catalog.data.DefaultServiceCatalog
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.AapanGavErrorScreen
import com.dv.apna.core.components.BannerSkeleton
import com.dv.apna.core.components.ServicesGridSkeleton
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.utils.rateApp
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.shareApp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.home.domain.model.BannerModel
import com.dv.apna.feature.home.presentation.component.ExitConfirmationDialog
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.feature.home.presentation.component.HomeMenuButton
import com.dv.apna.feature.home.presentation.component.HomeNotificationBellButton
import com.dv.apna.feature.home.presentation.component.HomeSearchField
import com.dv.apna.feature.home.presentation.component.NotificationPermissionDialog
import com.dv.apna.feature.home.presentation.component.findActivity
import com.dv.apna.feature.home.presentation.component.isNotificationPermissionGranted
import com.dv.apna.feature.home.presentation.component.rememberVoiceSearchLauncher
import com.dv.apna.feature.home.presentation.event.HomeEvent
import com.dv.apna.feature.home.presentation.state.HomeState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
@Composable
fun HomeScreen(
    state: HomeState,
    onEvent: (HomeEvent) -> Unit,
    onNavigateToNotifications: () -> Unit,
    onNavigateToConstruction: () -> Unit,
    onNavigateToTransport: () -> Unit,
    onNavigateToMandi: () -> Unit,
    onNavigateToNews: () -> Unit,
    onNavigateToHealth: () -> Unit,
    onNavigateToFamilyFunction: () -> Unit,
    onNavigateToEducation: () -> Unit = {},
    onNavigateToLegalPanchayat: () -> Unit = {},
    onNavigateToDailyFood: () -> Unit = {},
    onNavigateToElectronic: () -> Unit = {},
    onNavigateToFashion: () -> Unit = {},
    onNavigateToOtherDailyNeeds: () -> Unit = {},
    onNavigateToDynamicCategory: (ServiceCategoryModel) -> Unit = {},
    onNavigateToSubCategory: (ServiceCategoryModel, ServiceSubCategoryModel) -> Unit = { _, _ -> },
    onNavigateToChangeVillage: () -> Unit,
    onNavigateToAddBusiness: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onBannerClick: (BannerModel) -> Unit = {}
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var isPermissionGranted by remember { mutableStateOf(isNotificationPermissionGranted(context)) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var hasDismissedDialog by rememberSaveable { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Intercept back button cleanly for drawer, permission & exit dialogs
    BackHandler(enabled = true) {
        if (drawerState.isOpen) {
            scope.launch { drawerState.close() }
        } else if (showPermissionDialog) {
            showPermissionDialog = false
            hasDismissedDialog = true
        } else {
            showExitDialog = true
        }
    }

    if (showExitDialog) {
        ExitConfirmationDialog(
            onDismiss = {
                showExitDialog = false
            },
            onExit = {
                showExitDialog = false
                context.findActivity()?.finishAffinity()
            },
            onFeedback = {
                showExitDialog = false
                context.rateApp()
            }
        )
    }

    // Show permission dialog with a 2-second delay after opening Home
    LaunchedEffect(Unit) {
        if (!isPermissionGranted && !hasDismissedDialog) {
            delay(2000L)
            if (!isPermissionGranted && !hasDismissedDialog) {
                showPermissionDialog = true
            }
        }
    }

    // Re-check permission whenever activity regains focus (e.g. user toggles in Android settings)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val granted = isNotificationPermissionGranted(context)
                isPermissionGranted = granted
                if (granted) {
                    showPermissionDialog = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    if (showPermissionDialog && !isPermissionGranted) {
        NotificationPermissionDialog(
            onDismiss = {
                showPermissionDialog = false
                hasDismissedDialog = true
            },
            onPermissionResult = { granted ->
                isPermissionGranted = granted
                showPermissionDialog = false
                hasDismissedDialog = true
            }
        )
    }

    val launchVoiceSearch = rememberVoiceSearchLauncher(
        prompt = stringResource(id = R.string.home_voice_search_prompt),
        onTextRecognized = { searchQuery = it }
    )

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            HomeNavigationDrawerSheet(
                villageName = state.selectedVillage,
                onChangeVillageClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToChangeVillage()
                },
                onAboutUsClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToAboutUs()
                },
                onPrivacyPolicyClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToPrivacyPolicy()
                },
                onTermsClick = {
                    scope.launch { drawerState.close() }
                    onNavigateToTerms()
                },
                onShareAppClick = {
                    scope.launch { drawerState.close() }
                    context.shareApp()
                },
                onRateAppClick = {
                    scope.launch { drawerState.close() }
                    context.rateApp()
                }
            )
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
        ) {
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
                    .statusBarsPadding()
                    .navigationBarsPadding()
            ) {
                HomeTopBar(
                    villageName = state.selectedVillage,
                    onDrawerClick = { scope.launch { drawerState.open() } },
                    onNotificationsClick = onNavigateToNotifications,
                    onLocationClick = onNavigateToChangeVillage
                )

                HomeSearchField(
                    query = searchQuery,
                    onQueryChange = { searchQuery = it },
                    onVoiceClick = launchVoiceSearch,
                    modifier = Modifier.padding(horizontal = 16.sdp(), vertical = 6.sdp())
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    if (state.error != null) {
                        AapanGavErrorScreen(
                            message = state.error.asString(),
                            onRetry = { onEvent(HomeEvent.Refresh) }
                        )
                    } else {
                        HomeContent(
                            isLoading = state.isLoading,
                            isCategoriesLoading = state.isCategoriesLoading,
                            banners = state.banners,
                            serviceCategories = state.serviceCategories,
                            searchQuery = searchQuery,
                            onClearSearch = { searchQuery = "" },
                            onConstructionClick = onNavigateToConstruction,
                            onTransportClick = onNavigateToTransport,
                            onMandiClick = onNavigateToMandi,
                            onNewsClick = onNavigateToNews,
                            onHealthClick = onNavigateToHealth,
                            onFamilyFunctionClick = onNavigateToFamilyFunction,
                            onEducationClick = onNavigateToEducation,
                            onLegalPanchayatClick = onNavigateToLegalPanchayat,
                            onDailyFoodClick = onNavigateToDailyFood,
                            onElectronicClick = onNavigateToElectronic,
                            onFashionClick = onNavigateToFashion,
                            onOtherDailyNeedsClick = onNavigateToOtherDailyNeeds,
                            onDynamicCategoryClick = onNavigateToDynamicCategory,
                            onSubCategoryClick = onNavigateToSubCategory,
                            onBannerClick = onBannerClick
                        )
                    }

                    FloatingActionButton(
                        onClick = onNavigateToAddBusiness,
                        shape = CircleShape,
                        containerColor = AuthGlowGreen,
                        contentColor = Color.White,
                        elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.sdp(), bottom = 20.sdp())
                            .size(48.sdp())
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = stringResource(id = R.string.add_service),
                            modifier = Modifier.size(24.sdp())
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeNavigationDrawerSheet(
    villageName: String?,
    onChangeVillageClick: () -> Unit,
    onAboutUsClick: () -> Unit,
    onPrivacyPolicyClick: () -> Unit,
    onTermsClick: () -> Unit,
    onShareAppClick: () -> Unit,
    onRateAppClick: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = Color.White,
        drawerShape = RoundedCornerShape(topEnd = 24.sdp(), bottomEnd = 24.sdp()),
        modifier = Modifier.width(250.sdp())
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 16.sdp()),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                // Modern gradient header card
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.sdp(), vertical = 12.sdp())
                        .clip(RoundedCornerShape(18.sdp()))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(Color(0xFF0F6D3F), AuthGlowGreen)
                            )
                        )
                        .padding(16.sdp())
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.sdp())
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier.size(50.sdp())
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Image(
                                        painter = painterResource(id = R.drawable.trasparent_logo),
                                        contentDescription = null,
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier.size(44.sdp())
                                    )
                                }
                            }

                            Column {
                                Text(
                                    text = stringResource(id = R.string.app_name),
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.ssp()
                                    ),
                                    color = Color.White
                                )
                                Text(
                                    text = "Local Services & Mandi",
                                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.ssp()),
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }

                        if (!villageName.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(10.sdp()))
                            Surface(
                                shape = RoundedCornerShape(20.sdp()),
                                color = Color.White.copy(alpha = 0.22f),
                                onClick = onChangeVillageClick
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.sdp()),
                                    modifier = Modifier.padding(horizontal = 10.sdp(), vertical = 5.sdp())
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(14.sdp())
                                    )
                                    Text(
                                        text = villageName,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 11.ssp()
                                        ),
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }

                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_village,
                    title = stringResource(id = R.string.change_village),
                    onClick = onChangeVillageClick
                )
                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_about,
                    title = stringResource(id = R.string.about_us),
                    onClick = onAboutUsClick
                )
                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_privacy,
                    title = stringResource(id = R.string.privacy_policy),
                    onClick = onPrivacyPolicyClick
                )
                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_terms,
                    title = stringResource(id = R.string.terms_and_conditions),
                    onClick = onTermsClick
                )

                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 18.sdp(), vertical = 4.sdp()),
                    color = Color.Black.copy(alpha = 0.08f)
                )

                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_share,
                    title = stringResource(id = R.string.share_app),
                    onClick = onShareAppClick
                )
                HomeDrawerItem(
                    iconRes = R.drawable.ic_profile_rate,
                    title = stringResource(id = R.string.rate_us),
                    onClick = onRateAppClick
                )
            }

            Text(
                text = "v${BuildConfig.VERSION_NAME}",
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.ssp()),
                color = Color.Black.copy(alpha = 0.40f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun HomeDrawerItem(
    @DrawableRes iconRes: Int,
    title: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.sdp(), vertical = 1.sdp())
            .clip(RoundedCornerShape(12.sdp()))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.sdp(), vertical = 5.sdp()),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.sdp()),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(32.sdp())
                    .clip(RoundedCornerShape(10.sdp()))
                    .background(Color(0xFFEFFAF6)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = iconRes),
                    contentDescription = null,
                    modifier = Modifier.size(17.sdp())
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.ssp()
                ),
                color = Color(0xFF1F2937),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Icon(
            painter = painterResource(id = R.drawable.arrow_circle_right),
            contentDescription = null,
            tint = Color.Black.copy(alpha = 0.25f),
            modifier = Modifier.size(16.sdp())
        )
    }
}

@Composable
fun HomeTopBar(
    villageName: String?,
    onDrawerClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onLocationClick: (() -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.sdp(), end = 16.sdp(), top = 12.sdp(), bottom = 6.sdp()),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.sdp()),
            modifier = Modifier.weight(1f)
        ) {
            HomeMenuButton(onClick = onDrawerClick)

            if (villageName != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.sdp()),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.sdp()))
                        .clickable(
                            enabled = onLocationClick != null
                        ) {
                            onLocationClick?.invoke()
                        }
                        .padding(vertical = 4.sdp(), horizontal = 2.sdp())
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.location_pin),
                        contentDescription = null,
                        modifier = Modifier.size(18.sdp())
                    )
                    Text(
                        text = villageName,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 12.ssp()
                        ),
                        color = Color.Black.copy(alpha = 0.70f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        HomeNotificationBellButton(onClick = onNotificationsClick)
    }
}

private data class SearchableService(
    val id: String,
    val title: String,
    val subtitle: String? = null,
    @param:DrawableRes val icon: Int,
    val imageUrl: String = "",
    val searchKeywords: String = "",
    val onClick: () -> Unit
)

private val HINGLISH_SEARCH_ALIASES: List<Pair<String, String>> = listOf(
    "tailor" to "darzi darji silai kapda",
    "doctor" to "dawai ilaj chikitsa hospital",
    "pharmacy" to "dawai medicine medical chemist",
    "medical" to "dawai medicine pharmacy chemist",
    "ambulance" to "emergency 108 hospital",
    "police" to "thana 112 100",
    "electrician" to "bijli light wire",
    "plumber" to "nal paani pipe",
    "carpenter" to "badhai lakdi furniture",
    "painter" to "rang putai",
    "rajmistri" to "mistri makan contractor",
    "labour" to "majdoor mazdoor kaam",
    "bricks" to "eent inta bhatta",
    "materials" to "cement balu sariya gitti",
    "hardware" to "lohe loha paint",
    "mandi" to "bhav anaj sabzi rate kisan",
    "buyer" to "galla vyapari anaj kharid",
    "car" to "gaadi gadi bhada bolero",
    "three_wheeler" to "auto e-rickshaw tempo bhada",
    "two_wheeler" to "bike scooty bhada",
    "loader" to "pickup mal dhulai",
    "coaching" to "padhai tuition school college",
    "lawyer" to "vakil kanoon mukhiya pradhan",
    "tent" to "shadi shaadi vivah barat",
    "catering" to "halwai khana shadi shaadi",
    "marriage" to "shadi shaadi hall barat",
    "salon" to "nai baal cutting beauty",
    "repair" to "marammat mechanic service",
    "grocery" to "rashan kirana saman",
    "mobile" to "phone recharge",
    "electronics" to "tv fridge ac fan cooler"
)

private fun buildSearchKeywords(vararg parts: String): String {
    val combined = parts.filter { it.isNotBlank() }.joinToString(" ").lowercase()
    val extras = HINGLISH_SEARCH_ALIASES
        .filter { (key, _) -> combined.contains(key) }
        .joinToString(" ") { (_, aliases) -> aliases }
    return if (extras.isBlank()) combined else "$combined $extras"
}

@Composable
fun HomeContent(
    isLoading: Boolean,
    isCategoriesLoading: Boolean = false,
    banners: List<BannerModel>,
    serviceCategories: List<ServiceCategoryModel> = DefaultServiceCatalog.categories,
    searchQuery: String = "",
    onClearSearch: () -> Unit = {},
    onConstructionClick: () -> Unit,
    onTransportClick: () -> Unit,
    onMandiClick: () -> Unit,
    onNewsClick: () -> Unit,
    onHealthClick: () -> Unit,
    onFamilyFunctionClick: () -> Unit,
    onEducationClick: () -> Unit = {},
    onLegalPanchayatClick: () -> Unit = {},
    onDailyFoodClick: () -> Unit = {},
    onElectronicClick: () -> Unit = {},
    onFashionClick: () -> Unit = {},
    onOtherDailyNeedsClick: () -> Unit = {},
    onDynamicCategoryClick: (ServiceCategoryModel) -> Unit = {},
    onSubCategoryClick: (ServiceCategoryModel, ServiceSubCategoryModel) -> Unit = { _, _ -> },
    onBannerClick: (BannerModel) -> Unit = {}
) {
    val trimmedQuery = searchQuery.trim()
    val resolveCategoryClick: (ServiceCategoryModel) -> Unit = { category ->
        when (category.routeKey.lowercase()) {
            "construction" -> onConstructionClick()
            "transport" -> onTransportClick()
            "mandi" -> onMandiClick()
            "news" -> onNewsClick()
            "health" -> onHealthClick()
            "family_function" -> onFamilyFunctionClick()
            "education" -> onEducationClick()
            "legal_panchayat" -> onLegalPanchayatClick()
            "daily_food" -> onDailyFoodClick()
            "electronic" -> onElectronicClick()
            "fashion" -> onFashionClick()
            "other_daily_needs" -> onOtherDailyNeedsClick()
            else -> onDynamicCategoryClick(category)
        }
    }

    val allServices = remember(serviceCategories) {
        buildList {
            serviceCategories.forEach { category ->
                add(
                    SearchableService(
                        id = "cat_${category.id}",
                        title = category.title,
                        subtitle = null,
                        icon = ServiceIconMapper.resolve(category.iconKey),
                        imageUrl = category.iconUrl.orEmpty(),
                        searchKeywords = buildSearchKeywords(category.title, category.id, category.routeKey),
                        onClick = { resolveCategoryClick(category) }
                    )
                )
                category.subCategories.forEach { sub ->
                    add(
                        SearchableService(
                            id = "sub_${category.id}_${sub.id}",
                            title = sub.title,
                            subtitle = category.title,
                            icon = ServiceIconMapper.resolve(sub.iconKey),
                            imageUrl = sub.iconUrl?.takeIf { it.isNotBlank() } ?: category.iconUrl.orEmpty(),
                            searchKeywords = buildSearchKeywords(
                                sub.title,
                                sub.subtitle,
                                sub.id,
                                sub.routeKey.orEmpty(),
                                category.title
                            ),
                            onClick = { onSubCategoryClick(category, sub) }
                        )
                    )
                }
            }
        }
    }

    val filteredServices = remember(trimmedQuery, allServices) {
        if (trimmedQuery.isEmpty()) {
            emptyList()
        } else {
            val q = trimmedQuery.lowercase()
            allServices.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.searchKeywords.contains(q)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 72.sdp(), top = 6.sdp())
    ) {
        if (trimmedQuery.isEmpty()) {
            val isHomeContentLoading = isLoading || isCategoriesLoading
            item {
                if (isHomeContentLoading) {
                    BannerSkeleton()
                } else {
                    BannerCarousel(
                        banners = banners,
                        onBannerClick = onBannerClick
                    )
                }
            }

            item {
                Text(
                    text = stringResource(id = R.string.services),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.ssp()
                    ),
                    color = Color.Black,
                    modifier = Modifier.padding(start = 16.sdp(), top = 14.sdp(), bottom = 8.sdp())
                )
            }

            item {
                if (isHomeContentLoading) {
                    ServicesGridSkeleton()
                } else {
                    ServicesGrid(
                        categories = serviceCategories,
                        onCategoryClick = resolveCategoryClick
                    )
                }
            }
        } else {
            item(key = "search_header") {
                Text(
                    text = "${stringResource(id = R.string.services)} (${filteredServices.size})",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.ssp()
                    ),
                    color = Color.Black,
                    modifier = Modifier.padding(start = 16.sdp(), top = 6.sdp(), bottom = 8.sdp())
                )
            }
            if (filteredServices.isEmpty()) {
                item(key = "search_empty") {
                    AapanGavEmptyData(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.sdp()),
                        message = "No Results",
                        subtitle = "इस खोज से जुड़ी कोई सेवा नहीं मिली। दूसरा शब्द लिखकर देखें या नीचे बटन दबाकर सर्च साफ़ करें।",
                        buttonText = "Clear Search",
                        iconEmoji = "🤝",
                        onActionClick = onClearSearch
                    )
                }
            } else {
                items(
                    items = filteredServices,
                    key = { it.id }
                ) { service ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.sdp(), vertical = 4.sdp())
                    ) {
                        CompactSearchResultRow(
                            service = service,
                            onClick = service.onClick
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CompactSearchResultRow(
    service: SearchableService,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.sdp()),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE5ECE7)),
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.sdp(), vertical = 10.sdp()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.sdp()),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.sdp())
                        .clip(RoundedCornerShape(11.sdp()))
                        .background(Color(0xFFEFFAF6)),
                    contentAlignment = Alignment.Center
                ) {
                    if (service.imageUrl.isNotBlank()) {
                        AsyncImage(
                            model = service.imageUrl,
                            contentDescription = service.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Image(
                            painter = painterResource(id = service.icon),
                            contentDescription = service.title,
                            modifier = Modifier.size(22.sdp())
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(service.title),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.ssp()
                        ),
                        color = Color.Black,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!service.subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.sdp()))
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(service.subtitle),
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.Medium,
                                fontSize = 11.ssp()
                            ),
                            color = AuthGlowGreen,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Icon(
                painter = painterResource(id = R.drawable.arrow_circle_right),
                contentDescription = null,
                tint = AuthGlowGreen.copy(alpha = 0.65f),
                modifier = Modifier.size(18.sdp())
            )
        }
    }
}

@Composable
fun BannerCarousel(
    banners: List<BannerModel>,
    onBannerClick: (BannerModel) -> Unit = {}
) {
    if (banners.isEmpty()) return

    val realSize = banners.size
    val pageCountValue = if (realSize > 1) 10000 else 1
    val initialPage = if (realSize > 1) (5000 / realSize) * realSize else 0

    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pageCountValue }
    )

    // Auto-scroll banners smoothly every 7 seconds (skip if user is currently swiping)
    if (realSize > 1) {
        LaunchedEffect(pagerState) {
            while (true) {
                kotlinx.coroutines.delay(7000)
                if (!pagerState.isScrollInProgress) {
                    try {
                        pagerState.animateScrollToPage(pagerState.currentPage + 1)
                    } catch (e: Exception) {
                        break
                    }
                }
            }
        }
    }

    Column {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxWidth()
                .height(144.sdp()),
            contentPadding = PaddingValues(horizontal = 16.sdp()),
            pageSpacing = 10.sdp()
        ) { page ->
            val banner = banners[page % realSize]
            val bannerIcon = when (banner.link.lowercase().trim()) {
                "today_market", "mandi" -> ServiceIconMapper.resolve("mandi")
                "add_business", "register_shop", "business" -> ServiceIconMapper.resolve("market")
                else -> ServiceIconMapper.resolve("news")
            }
            ServiceCard(
                title = banner.title,
                icon = bannerIcon,
                iconUrl = banner.imageUrl.takeIf { it.isNotBlank() },
                fallbackImageRes = banner.drawableRes,
                isFullWidth = true,
                badgeOnTopRight = banner.title.isBlank() || banner.id == "banner_property_dealer",
                modifier = Modifier.fillMaxSize(),
                onClick = { onBannerClick(banner) }
            )
        }

        // Page indicator dots
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.sdp()),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(realSize) { iteration ->
                val color = if (pagerState.currentPage % realSize == iteration) Color(0xFF38C792) else Color(0xFFD8D8D8)
                val size = if (pagerState.currentPage % realSize == iteration) 8.sdp() else 6.sdp()
                Box(
                    modifier = Modifier
                        .padding(horizontal = 4.sdp())
                        .size(size)
                        .background(color, CircleShape)
                )
            }
        }
    }
}

@Composable
fun ServicesGrid(
    categories: List<ServiceCategoryModel> = DefaultServiceCatalog.categories,
    onCategoryClick: (ServiceCategoryModel) -> Unit = {}
) {
    val fullWidthItems = categories.filter { it.layoutType.equals("full_width", ignoreCase = true) }
    val gridItems = categories.filterNot { it.layoutType.equals("full_width", ignoreCase = true) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.sdp()),
        verticalArrangement = Arrangement.spacedBy(8.sdp())
    ) {
        fullWidthItems.forEach { category ->
            ServiceCard(
                title = category.title,
                icon = ServiceIconMapper.resolve(category.iconKey),
                iconUrl = category.iconUrl,
                isFullWidth = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(144.sdp()),
                onClick = { onCategoryClick(category) }
            )
        }

        gridItems.chunked(4).forEach { chunk ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.sdp())
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.sdp())
                ) {
                    chunk.getOrNull(0)?.let { item ->
                        ServiceCard(
                            title = item.title,
                            icon = ServiceIconMapper.resolve(item.iconKey),
                            iconUrl = item.iconUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.sdp()),
                            onClick = { onCategoryClick(item) }
                        )
                    }
                    chunk.getOrNull(2)?.let { item ->
                        ServiceCard(
                            title = item.title,
                            icon = ServiceIconMapper.resolve(item.iconKey),
                            iconUrl = item.iconUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.sdp()),
                            onClick = { onCategoryClick(item) }
                        )
                    }
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.sdp())
                ) {
                    chunk.getOrNull(1)?.let { item ->
                        ServiceCard(
                            title = item.title,
                            icon = ServiceIconMapper.resolve(item.iconKey),
                            iconUrl = item.iconUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.sdp()),
                            onClick = { onCategoryClick(item) }
                        )
                    }
                    chunk.getOrNull(3)?.let { item ->
                        ServiceCard(
                            title = item.title,
                            icon = ServiceIconMapper.resolve(item.iconKey),
                            iconUrl = item.iconUrl,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.sdp()),
                            onClick = { onCategoryClick(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ServiceCard(
    title: String,
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    iconUrl: String? = null,
    @DrawableRes fallbackImageRes: Int? = null,
    isFullWidth: Boolean = false,
    badgeOnTopRight: Boolean = false,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.sdp()),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(2.sdp(), Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.sdp()),
        onClick = onClick
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFFEFFAF6))
        ) {
            if (!iconUrl.isNullOrBlank() || fallbackImageRes != null) {
                com.dv.apna.core.components.AppAsyncImage(
                    model = iconUrl ?: fallbackImageRes,
                    contentDescription = title,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                    alignment = Alignment.TopCenter,
                    loaderSize = 22.dp
                )
            }

            // Compact green circle icon badge at top-right when requested (e.g. Property Dealer banner), else top-left
            Surface(
                modifier = Modifier
                    .align(if (badgeOnTopRight) Alignment.TopEnd else Alignment.TopStart)
                    .padding(8.sdp())
                    .size(if (isFullWidth) 32.sdp() else 28.sdp()),
                shape = CircleShape,
                color = Color(0xFF138A4B),
                border = BorderStroke(1.5.dp, Color.White),
                shadowElevation = 3.sdp()
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = icon),
                        contentDescription = null,
                        modifier = Modifier.size(if (isFullWidth) 16.sdp() else 14.sdp()),
                        tint = Color.White
                    )
                }
            }

            // Bottom title with hand-painted green brush-stroke background (hidden when title is blank)
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 6.sdp(), vertical = 6.sdp()),
                horizontalArrangement = if (title.isNotBlank()) Arrangement.SpaceBetween else Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (title.isNotBlank()) {
                    Box(
                        modifier = if (isFullWidth) {
                            Modifier.weight(1f, fill = false)
                        } else {
                            Modifier.fillMaxWidth()
                        },
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.bg_brush_stroke_green),
                            contentDescription = null,
                            modifier = Modifier.matchParentSize(),
                            contentScale = ContentScale.FillBounds
                        )
                        val formattedTitle = remember(title) {
                            com.dv.apna.core.theme.bilingualText(title)
                        }
                        Text(
                            text = formattedTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = if (isFullWidth) 13.ssp() else 11.ssp(),
                                lineHeight = if (isFullWidth) 16.ssp() else 14.ssp()
                            ),
                            color = Color.White,
                            textAlign = if (isFullWidth) TextAlign.Start else TextAlign.Center,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(
                                horizontal = if (isFullWidth) 16.sdp() else 10.sdp(),
                                vertical = if (isFullWidth) 6.sdp() else 5.sdp()
                            )
                        )
                    }
                }

                if (isFullWidth) {
                    Spacer(modifier = Modifier.width(6.sdp()))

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
}

@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {
    AapanGavTheme {
        HomeScreen(
            state = HomeState(selectedVillage = "Maharajganj"),
            onEvent = {},
            onNavigateToNotifications = {},
            onNavigateToConstruction = {},
            onNavigateToTransport = {},
            onNavigateToMandi = {},
            onNavigateToNews = {},
            onNavigateToHealth = {},
            onNavigateToFamilyFunction = {},
            onNavigateToChangeVillage = {},
            onNavigateToAboutUs = {},
            onNavigateToAddBusiness = {},
            onNavigateToPrivacyPolicy = {},
            onNavigateToTerms = {}
        )
    }
}
