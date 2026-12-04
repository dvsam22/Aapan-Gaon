package com.dv.apna.core.navigation.graphs

import android.app.Activity
import android.widget.Toast
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.dv.apna.core.ads.AdManager
import com.dv.apna.core.navigation.Route
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import com.dv.apna.feature.posts.presentation.screen.CreatePostScreen
import com.dv.apna.feature.posts.presentation.screen.PostsScreen
import com.dv.apna.feature.posts.presentation.screen.ReportPostScreen
import com.dv.apna.feature.posts.presentation.viewmodel.PostsViewModel

fun NavGraphBuilder.postsNavGraph(
    navController: NavHostController,
    adManager: AdManager,
    activity: Activity?
) {
    composable<Route.Posts> {
        val context = LocalContext.current
        val viewModel: PostsViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        PostsScreen(
            state = state,
            onEvent = viewModel::onEvent,
            effect = viewModel.effect,
            onNavigateToNotifications = {
                if (activity != null) {
                    adManager.showInterstitialAd(activity) {
                        navController.navigate(Route.Notifications)
                    }
                } else {
                    navController.navigate(Route.Notifications)
                }
            },
            onNavigateToHome = {
                if (!navController.popBackStack(Route.Home, inclusive = false)) {
                    navController.navigate(Route.Home) {
                        launchSingleTop = true
                    }
                }
            },
            onNavigateToCreatePost = {
                viewModel.onEvent(PostsEvent.PrepareCreatePost)
                navController.navigate(Route.CreatePost)
            },
            onNavigateToEditPost = { post ->
                viewModel.onEvent(PostsEvent.PrepareEditPost(post))
                navController.navigate(Route.CreatePost)
            },
            onNavigateToReportPost = { post ->
                viewModel.onEvent(PostsEvent.PrepareReportPost(post))
                navController.navigate(Route.ReportPost)
            },
            onNavigateToProfile = {
                Toast.makeText(context, "Profile screen coming next", Toast.LENGTH_SHORT).show()
            }
        )
    }

    composable<Route.CreatePost> { backStackEntry ->
        val parentEntry = remember(backStackEntry) {
            navController.previousBackStackEntry ?: backStackEntry
        }
        val viewModel: PostsViewModel = hiltViewModel(parentEntry)
        val state by viewModel.state.collectAsStateWithLifecycle()

        CreatePostScreen(
            state = state,
            onEvent = viewModel::onEvent,
            effect = viewModel.effect,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    composable<Route.ReportPost> { backStackEntry ->
        val parentEntry = remember(backStackEntry) {
            navController.previousBackStackEntry ?: backStackEntry
        }
        val viewModel: PostsViewModel = hiltViewModel(parentEntry)
        val state by viewModel.state.collectAsStateWithLifecycle()

        ReportPostScreen(
            post = state.reportingPost,
            onEvent = viewModel::onEvent,
            effect = viewModel.effect,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
