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
import com.dv.apna.core.catalog.domain.model.ServiceCategoryModel
import com.dv.apna.core.catalog.domain.model.ServiceSubCategoryModel
import com.dv.apna.core.catalog.presentation.DynamicHubScreen
import com.dv.apna.core.catalog.presentation.DynamicHubViewModel
import com.dv.apna.core.catalog.presentation.DynamicServiceListScreen
import com.dv.apna.core.catalog.presentation.DynamicServiceListViewModel
import com.dv.apna.core.config.RemoteConfigManager
import com.dv.apna.core.navigation.Route
import com.dv.apna.feature.home.presentation.screen.HomeScreen
import com.dv.apna.feature.home.presentation.viewmodel.HomeViewModel

fun NavGraphBuilder.homeNavGraph(
    navController: NavHostController,
    adManager: AdManager,
    activity: Activity?
) {
    composable<Route.Home> {
        val viewModel: HomeViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()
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
            onNavigateToSubCategory = { category, sub ->
                val target: Route = when (category.routeKey.lowercase()) {
                    "construction" -> when (sub.routeKey?.lowercase() ?: sub.id.lowercase()) {
                        "bricks" -> Route.BricksSuppliers
                        "materials" -> Route.MaterialShops
                        "hardware" -> Route.HardwareShops
                        else -> Route.ConstructionDetail(sub.id, sub.title)
                    }
                    "mandi" -> when (sub.routeKey?.lowercase() ?: sub.id.lowercase()) {
                        "today_market" -> Route.TodayMarket
                        "local_buyers" -> Route.LocalBuyers
                        else -> Route.MandiCategory(sub.id, sub.title)
                    }
                    "health" -> when (sub.routeKey?.lowercase() ?: sub.id.lowercase()) {
                        "pharmacy" -> Route.Pharmacy
                        "ambulance" -> Route.Ambulance
                        "police" -> Route.Police
                        "doctors" -> Route.Doctors
                        "hospitals" -> Route.Hospitals
                        else -> Route.HealthCategory(sub.id, sub.title)
                    }
                    "transport" -> Route.TransportDetails(sub.id, sub.title)
                    "family_function" -> Route.FamilyFunctionDetails(sub.id)
                    "education" -> Route.EducationDetails(sub.id, sub.title)
                    "legal_panchayat" -> Route.LegalPanchayatDetails(sub.id, sub.title)
                    "daily_food" -> Route.DailyFoodCategory(sub.id, sub.title)
                    "electronic" -> Route.ElectronicCategory(sub.id, sub.title)
                    "fashion" -> Route.FashionCategory(sub.id, sub.title)
                    "other_daily_needs" -> Route.OtherDailyNeedsCategory(sub.id, sub.title)
                    else -> Route.DynamicServiceList(category.id, sub.id, sub.title, sub.collectionName)
                }
                navController.navigate(target)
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
