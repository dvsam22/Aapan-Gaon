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
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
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
import com.dv.apna.feature.home.presentation.component.HomeBottomTab
import com.dv.apna.feature.home.presentation.component.HomeFloatingBottomBar
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.feature.home.presentation.component.HomeNotificationBellButton
import com.dv.apna.feature.home.presentation.component.HomeSearchField
import com.dv.apna.feature.home.presentation.component.NotificationPermissionDialog
import com.dv.apna.feature.home.presentation.component.ProfileTabContent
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
    onNavigateToChangeVillage: () -> Unit,
    onNavigateToAddBusiness: () -> Unit,
    onNavigateToAboutUs: () -> Unit,
    onNavigateToPrivacyPolicy: () -> Unit,
    onNavigateToTerms: () -> Unit,
    onNavigateToEditProfile: () -> Unit = {},
    onLogout: () -> Unit = {},
    postsTabContent: @Composable (Modifier) -> Unit = {},
    onBannerClick: (BannerModel) -> Unit = {}
) {
    val context = LocalContext.current

    var isPermissionGranted by remember { mutableStateOf(isNotificationPermissionGranted(context)) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedBottomTab by rememberSaveable { mutableStateOf(HomeBottomTab.HOME) }
    var showPermissionDialog by rememberSaveable { mutableStateOf(false) }
    var hasDismissedDialog by rememberSaveable { mutableStateOf(false) }
    var showExitDialog by remember { mutableStateOf(false) }

    // Intercept back button cleanly across tabs and exit dialog
    BackHandler(enabled = true) {
        if (selectedBottomTab != HomeBottomTab.HOME) {
            selectedBottomTab = HomeBottomTab.HOME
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

    Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.White)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            AnimatedContent(
                targetState = selectedBottomTab,
                transitionSpec = {
                    val forward = targetState.ordinal > initialState.ordinal
                    val duration = 260
                    val enter = slideInHorizontally(
                        animationSpec = tween(duration, easing = FastOutSlowInEasing)
                    ) { fullWidth ->
                        if (forward) fullWidth / 4 else -fullWidth / 4
                    } + fadeIn(animationSpec = tween(duration))
                    val exit = slideOutHorizontally(
                        animationSpec = tween(duration, easing = FastOutSlowInEasing)
                    ) { fullWidth ->
                        if (forward) -fullWidth / 4 else fullWidth / 4
                    } + fadeOut(animationSpec = tween(duration - 40))
                    enter togetherWith exit
                },
                label = "BottomNavTabSmoothSlide",
                modifier = Modifier.fillMaxSize()
            ) { currentTab ->
                when (currentTab) {
                    HomeBottomTab.HOME -> {
                        Column(modifier = Modifier.fillMaxSize()) {
                            HomeTopBar(
                                villageName = state.selectedVillage,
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
                                Image(
                                    painter = painterResource(id = R.drawable.iv_bottomview),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .align(Alignment.BottomCenter)
                                        .padding(bottom = 16.sdp()),
                                    contentScale = ContentScale.FillWidth
                                )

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
                                        .padding(end = 16.sdp(), bottom = 68.sdp())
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

                    HomeBottomTab.POSTS -> {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.iv_bottomview),
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .align(Alignment.BottomCenter)
                                    .padding(bottom = 16.sdp()),
                                contentScale = ContentScale.FillWidth
                            )
                            postsTabContent(
                                Modifier
                                    .fillMaxSize()
                                    .padding(bottom = 56.sdp())
                            )
                        }
                    }

                    HomeBottomTab.PROFILE -> {
                        val context = LocalContext.current
                        ProfileTabContent(
                            selectedVillage = state.selectedVillage,
                            storedProfile = state.userProfile,
                            onAvatarSelected = { onEvent(HomeEvent.UpdateProfileAvatar(it)) },
                            onNavigateToEditProfile = onNavigateToEditProfile,
                            onNavigateToChangeVillage = onNavigateToChangeVillage,
                            onNavigateToAboutUs = onNavigateToAboutUs,
                            onNavigateToPrivacyPolicy = onNavigateToPrivacyPolicy,
                            onNavigateToTerms = onNavigateToTerms,
                            onLogout = {
                                onEvent(HomeEvent.ClearProfileOnLogout)
                                onLogout()
                            },
                            isDeletingAccount = state.isDeletingAccount,
                            onDeleteAccount = {
                                onEvent(
                                    HomeEvent.DeleteAccount(
                                        onSuccess = {
                                            android.widget.Toast.makeText(
                                                context,
                                                context.getString(R.string.delete_account_success_msg),
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                            onLogout()
                                        },
                                        onRequiresReauth = {
                                            android.widget.Toast.makeText(
                                                context,
                                                context.getString(R.string.delete_account_reauth_msg),
                                                android.widget.Toast.LENGTH_LONG
                                            ).show()
                                        },
                                        onError = {
                                            android.widget.Toast.makeText(
                                                context,
                                                context.getString(R.string.delete_account_failed_msg),
                                                android.widget.Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    )
                                )
                            },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            }

            HomeFloatingBottomBar(
                selectedTab = selectedBottomTab,
                onTabSelected = { tab ->
                    when (tab) {
                        HomeBottomTab.HOME -> selectedBottomTab = HomeBottomTab.HOME
                        HomeBottomTab.POSTS -> selectedBottomTab = HomeBottomTab.POSTS
                        HomeBottomTab.PROFILE -> selectedBottomTab = HomeBottomTab.PROFILE
                    }
                },
                modifier = Modifier.align(Alignment.BottomCenter)
            )
    }
}

@Composable
fun HomeTopBar(
    villageName: String?,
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
        if (villageName != null) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.sdp()),
                modifier = Modifier
                    .weight(1f, fill = false)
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
        } else {
            Spacer(modifier = Modifier.width(1.dp))
        }

        HomeNotificationBellButton(onClick = onNotificationsClick)
    }
}

private data class SearchableService(
    val title: String,
    @param:DrawableRes val icon: Int,
    val onClick: () -> Unit
)

@Composable
fun HomeContent(
    isLoading: Boolean,
    isCategoriesLoading: Boolean = false,
    banners: List<BannerModel>,
    serviceCategories: List<ServiceCategoryModel> = DefaultServiceCatalog.categories,
    searchQuery: String = "",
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
                        title = category.title,
                        icon = ServiceIconMapper.resolve(category.iconKey),
                        onClick = { resolveCategoryClick(category) }
                    )
                )
                category.subCategories.forEach { sub ->
                    add(
                        SearchableService(
                            title = "${sub.title} (${category.title})",
                            icon = ServiceIconMapper.resolve(sub.iconKey),
                            onClick = { resolveCategoryClick(category) }
                        )
                    )
                }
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
            val filtered = allServices.filter {
                it.title.contains(trimmedQuery, ignoreCase = true)
            }
            item {
                Text(
                    text = stringResource(id = R.string.services),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 17.ssp()
                    ),
                    color = Color.Black,
                    modifier = Modifier.padding(start = 16.sdp(), top = 6.sdp(), bottom = 8.sdp())
                )
            }
            if (filtered.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 36.sdp(), horizontal = 16.sdp()),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.no_services_found)),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 13.ssp(),
                                color = Color.Black.copy(alpha = 0.50f)
                            )
                        )
                    }
                }
            } else {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.sdp()),
                        verticalArrangement = Arrangement.spacedBy(8.sdp())
                    ) {
                        filtered.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.sdp())
                            ) {
                                pair.forEach { service ->
                                    ServiceCard(
                                        title = service.title,
                                        icon = service.icon,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(145.sdp()),
                                        onClick = service.onClick
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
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

    // Auto-scroll banners smoothly every 4 seconds
    if (realSize > 1) {
        LaunchedEffect(pagerState) {
            while (true) {
                kotlinx.coroutines.delay(4000)
                try {
                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                } catch (e: Exception) {
                    break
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

            // Compact green circle icon badge at top-left without covering the photo
            Surface(
                modifier = Modifier
                    .align(Alignment.TopStart)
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

            // Bottom title with hand-painted green brush-stroke background
            Row(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .padding(horizontal = 6.sdp(), vertical = 6.sdp()),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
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
