package com.dv.apna.core.navigation.graphs

import android.app.Activity
import android.content.Intent
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.dv.apna.core.ads.AdManager
import com.dv.apna.core.catalog.presentation.DynamicHubScreen
import com.dv.apna.core.catalog.presentation.DynamicHubViewModel
import com.dv.apna.core.catalog.presentation.DynamicServiceListScreen
import com.dv.apna.core.catalog.presentation.DynamicServiceListViewModel
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.navigation.Route
import com.dv.apna.feature.home.presentation.screen.HomeScreen
import com.dv.apna.feature.home.presentation.viewmodel.HomeViewModel
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import com.dv.apna.feature.posts.presentation.screen.PostsTabContent
import com.dv.apna.feature.posts.presentation.viewmodel.PostsViewModel
import com.dv.apna.feature.profile.presentation.screen.EditProfileScreen
import com.dv.apna.feature.profile.presentation.viewmodel.EditProfileViewModel

fun NavGraphBuilder.homeNavGraph(
    navController: NavHostController,
    adManager: AdManager,
    activity: Activity?
) {
    composable<Route.Home> {
        val viewModel: HomeViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        val postsViewModel: PostsViewModel = hiltViewModel()
        val postsState by postsViewModel.state.collectAsStateWithLifecycle()
        val context = LocalContext.current
        val navigateToNotifications = {
            if (activity != null) {
                adManager.showInterstitialAd(activity) {
                    navController.navigate(Route.Notifications)
                }
            } else {
                navController.navigate(Route.Notifications)
            }
        }

        HomeScreen(
            state = state,
            onEvent = viewModel::onEvent,
            onNavigateToNotifications = navigateToNotifications,
            onNavigateToConstruction = { navController.navigate(Route.Construction) },
            onNavigateToTransport = { navController.navigate(Route.Transport) },
            onNavigateToMandi = { navController.navigate(Route.Mandi) },
            onNavigateToNews = { navController.navigate(Route.News) },
            onNavigateToHealth = { navController.navigate(Route.Health) },
            onNavigateToFamilyFunction = { navController.navigate(Route.FamilyFunction) },
            onNavigateToEducation = {
                if (activity != null) {
                    adManager.showInterstitialAd(activity) { navController.navigate(Route.Education) }
                } else {
                    navController.navigate(Route.Education)
                }
            },
            onNavigateToLegalPanchayat = {
                if (activity != null) {
                    adManager.showInterstitialAd(activity) { navController.navigate(Route.LegalPanchayat) }
                } else {
                    navController.navigate(Route.LegalPanchayat)
                }
            },
            onNavigateToDailyFood = { navController.navigate(Route.DailyFood) },
            onNavigateToElectronic = { navController.navigate(Route.Electronic) },
            onNavigateToFashion = { navController.navigate(Route.Fashion) },
            onNavigateToOtherDailyNeeds = { navController.navigate(Route.OtherDailyNeeds) },
            onNavigateToDynamicCategory = { category ->
                if (activity != null) {
                    adManager.showInterstitialAd(activity) {
                        navController.navigate(Route.DynamicHub(category.id, category.title))
                    }
                } else {
                    navController.navigate(Route.DynamicHub(category.id, category.title))
                }
            },
            onNavigateToChangeVillage = {
                if (activity != null) {
                    adManager.showInterstitialAd(activity) {
                        navController.navigate(Route.ChangeVillage)
                    }
                } else {
                    navController.navigate(Route.ChangeVillage)
                }
            },
            onNavigateToAboutUs = { navController.navigate(Route.AboutUs) },
            onNavigateToAddBusiness = {
                if (activity != null) {
                    adManager.showInterstitialAd(activity) {
                        navController.navigate(Route.AddBusiness)
                    }
                } else {
                    navController.navigate(Route.AddBusiness)
                }
            },
            onNavigateToPrivacyPolicy = { navController.navigate(Route.PrivacyPolicy) },
            onNavigateToTerms = { navController.navigate(Route.TermsAndConditions) },
            onNavigateToEditProfile = { navController.navigate(Route.EditProfile) },
            onLogout = {
                navController.navigate(Route.Login) {
                    popUpTo(0) { inclusive = true }
                    launchSingleTop = true
                }
            },
            postsTabContent = { modifier ->
                PostsTabContent(
                    state = postsState,
                    onEvent = postsViewModel::onEvent,
                    effect = postsViewModel.effect,
                    onNavigateToNotifications = navigateToNotifications,
                    onNavigateToCreatePost = {
                        postsViewModel.onEvent(PostsEvent.PrepareCreatePost)
                        navController.navigate(Route.CreatePost)
                    },
                    onNavigateToEditPost = { post ->
                        postsViewModel.onEvent(PostsEvent.PrepareEditPost(post))
                        navController.navigate(Route.CreatePost)
                    },
                    onNavigateToReportPost = { post ->
                        postsViewModel.onEvent(PostsEvent.PrepareReportPost(post))
                        navController.navigate(Route.ReportPost)
                    },
                    modifier = modifier
                )
            },
            onBannerClick = { banner ->
                when (banner.link.lowercase().trim()) {
                    "today_market", "mandi", "market" -> {
                        navController.navigate(Route.TodayMarket)
                    }
                    "news", "samachar" -> {
                        navController.navigate(Route.News)
                    }
                    "add_business", "register_shop", "business" -> {
                        navController.navigate(Route.AddBusiness)
                    }
                    "local_buyers", "buyers", "kisan_market" -> {
                        navController.navigate(Route.LocalBuyers)
                    }
                    "health", "emergency", "ambulance", "police" -> {
                        navController.navigate(Route.Health)
                    }
                    else -> {
                        if (banner.link.startsWith("http://") || banner.link.startsWith("https://")) {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(banner.link)).apply {
                                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                }
                                context.startActivity(intent)
                            } catch (_: Exception) {
                            }
                        }
                    }
                }
            }
        )
    }

    composable<Route.EditProfile> {
        val viewModel: EditProfileViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        EditProfileScreen(
            state = state,
            onEvent = viewModel::onEvent,
            effect = viewModel.effect,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable<Route.DailyFood> {
        val viewModel: DynamicHubViewModel = hiltViewModel()
        DynamicHubScreen(
            categoryId = "daily_food",
            fallbackTitle = "Daily Food & Grocery",
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToSubCategory = { sub ->
                val target = Route.DynamicServiceList("daily_food", sub.id, sub.title, sub.collectionName)
                if (activity != null) adManager.showInterstitialAd(activity) { navController.navigate(target) }
                else navController.navigate(target)
            }
        )
    }

    composable<Route.Electronic> {
        val viewModel: DynamicHubViewModel = hiltViewModel()
        DynamicHubScreen(
            categoryId = "electronic",
            fallbackTitle = "Electronic Appliances",
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToSubCategory = { sub ->
                val target = Route.DynamicServiceList("electronic", sub.id, sub.title, sub.collectionName)
                if (activity != null) adManager.showInterstitialAd(activity) { navController.navigate(target) }
                else navController.navigate(target)
            }
        )
    }

    composable<Route.Fashion> {
        val viewModel: DynamicHubViewModel = hiltViewModel()
        DynamicHubScreen(
            categoryId = "fashion",
            fallbackTitle = "Fashion & Lifestyle",
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToSubCategory = { sub ->
                val target: Route = if (sub.id.equals("tailor_gents_ladies", ignoreCase = true) || sub.id.equals("tailor", ignoreCase = true)) {
                    Route.LabourDetails("tailor")
                } else {
                    Route.DynamicServiceList("fashion", sub.id, sub.title, sub.collectionName)
                }
                if (activity != null) adManager.showInterstitialAd(activity) { navController.navigate(target) }
                else navController.navigate(target)
            }
        )
    }

    composable<Route.OtherDailyNeeds> {
        val viewModel: DynamicHubViewModel = hiltViewModel()
        DynamicHubScreen(
            categoryId = "other_daily_needs",
            fallbackTitle = "Other Daily Needs",
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToSubCategory = { sub ->
                val target = Route.DynamicServiceList("other_daily_needs", sub.id, sub.title, sub.collectionName)
                if (activity != null) adManager.showInterstitialAd(activity) { navController.navigate(target) }
                else navController.navigate(target)
            }
        )
    }

    composable<Route.DynamicHub> { backStackEntry ->
        val route: Route.DynamicHub = backStackEntry.toRoute()
        val viewModel: DynamicHubViewModel = hiltViewModel()
        DynamicHubScreen(
            categoryId = route.categoryId,
            fallbackTitle = route.title,
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToSubCategory = { sub ->
                val target: Route = if (sub.id.equals("tailor_gents_ladies", ignoreCase = true) || sub.id.equals("tailor", ignoreCase = true)) {
                    Route.LabourDetails("tailor")
                } else {
                    Route.DynamicServiceList(route.categoryId, sub.id, sub.title, sub.collectionName)
                }
                if (activity != null) adManager.showInterstitialAd(activity) { navController.navigate(target) }
                else navController.navigate(target)
            }
        )
    }

    composable<Route.DynamicServiceList> {
        val viewModel: DynamicServiceListViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
        DynamicServiceListScreen(
            state = state,
            remoteConfigManager = RemoteConfigManager(),
            onNavigateBack = { navController.popBackStack() },
            onRefresh = viewModel::refresh,
            onNavigateToAddBusiness = { navController.navigate(Route.AddBusiness) }
        )
    }
}
