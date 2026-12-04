package com.dv.apna.core.navigation.graphs

import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.dv.apna.core.navigation.Route
import com.dv.apna.feature.auth.presentation.event.LoginEvent
import com.dv.apna.feature.auth.presentation.screen.LoginScreen
import com.dv.apna.feature.auth.presentation.util.GoogleSignInHelper
import com.dv.apna.feature.auth.presentation.viewmodel.LoginViewModel
import kotlinx.coroutines.launch

fun NavGraphBuilder.authNavGraph(
    navController: NavHostController
) {
    composable<Route.Login> {
        val context = LocalContext.current
        val scope = rememberCoroutineScope()
        val viewModel: LoginViewModel = hiltViewModel()
        val state by viewModel.state.collectAsStateWithLifecycle()

        LoginScreen(
            state = state,
            onEvent = viewModel::onEvent,
            effect = viewModel.effect,
            onNavigateToHome = {
                navController.navigate(Route.Home) {
                    popUpTo(Route.Login) { inclusive = true }
                }
            },
            onLaunchGoogleSignIn = {
                scope.launch {
                    GoogleSignInHelper.getGoogleIdToken(context)
                        .onSuccess { token ->
                            viewModel.onEvent(LoginEvent.GoogleIdTokenReceived(token))
                        }
                        .onFailure { error ->
                            viewModel.onEvent(
                                LoginEvent.GoogleSignInFailed(
                                    error.localizedMessage ?: "Google Sign-In failed"
                                )
                            )
                        }
                }
            },
            onNavigateToTerms = {
                navController.navigate(Route.TermsAndConditions)
            },
            onNavigateToPrivacyPolicy = {
                navController.navigate(Route.PrivacyPolicy)
            }
        )
    }
}
