package com.dv.apna.feature.auth.presentation.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import com.dv.apna.R
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.auth.presentation.components.AuthGoogleButton
import com.dv.apna.feature.auth.presentation.effect.LoginEffect
import com.dv.apna.feature.auth.presentation.event.LoginEvent
import com.dv.apna.feature.auth.presentation.state.LoginState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun LoginScreen(
    state: LoginState,
    onEvent: (LoginEvent) -> Unit,
    effect: Flow<LoginEffect>,
    onNavigateToHome: () -> Unit,
    onLaunchGoogleSignIn: () -> Unit,
    onNavigateToTerms: () -> Unit = {},
    onNavigateToPrivacyPolicy: () -> Unit = {}
) {
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        effect.collectLatest { loginEffect ->
            when (loginEffect) {
                LoginEffect.NavigateToHome -> onNavigateToHome()
                LoginEffect.LaunchGoogleSignIn -> onLaunchGoogleSignIn()
                is LoginEffect.ShowMessage -> snackbarHostState.showSnackbar(loginEffect.message)
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFF1FAF5),
                        0.32f to Color(0xFFFBFEFC),
                        0.72f to Color(0xFFF3FBF0),
                        1.0f to Color(0xFFF4FAF5)
                    )
                )
            )
    ) {
        // Full-bleed scenic village greenery backdrop matching hero illustration
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Top soft emerald halo behind logo
            drawCircle(
                brush = Brush.radialGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF38C792).copy(alpha = 0.20f),
                        0.55f to Color(0xFF38C792).copy(alpha = 0.06f),
                        1.0f to Color.Transparent
                    ),
                    center = Offset(w * 0.5f, h * 0.06f),
                    radius = w * 0.7f
                ),
                radius = w * 0.7f,
                center = Offset(w * 0.5f, h * 0.06f)
            )

            // Distant misty sage-green hill silhouette
            val farHill = Path().apply {
                moveTo(0f, h * 0.52f)
                cubicTo(w * 0.24f, h * 0.43f, w * 0.48f, h * 0.50f, w * 0.72f, h * 0.45f)
                cubicTo(w * 0.86f, h * 0.42f, w * 0.95f, h * 0.46f, w, h * 0.48f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = farHill,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFFD9F0DC).copy(alpha = 0.65f),
                        Color(0xFFEBF7E4).copy(alpha = 0.20f)
                    ),
                    startY = h * 0.43f,
                    endY = h * 0.78f
                )
            )

            // Sunlit rolling green meadow wave emerging behind illustration
            val midMeadow = Path().apply {
                moveTo(0f, h * 0.60f)
                cubicTo(w * 0.28f, h * 0.55f, w * 0.56f, h * 0.64f, w, h * 0.57f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = midMeadow,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFFA6E06E).copy(alpha = 0.55f),
                        0.28f to Color(0xFF8CD457).copy(alpha = 0.58f),
                        0.68f to Color(0xFFD4F0BE).copy(alpha = 0.68f),
                        1.0f to Color(0xFFF3FAF1)
                    ),
                    startY = h * 0.55f,
                    endY = h
                )
            )

            // Foreground gentle green meadow curve melting into clean bottom silhouette area
            val frontMeadow = Path().apply {
                moveTo(0f, h * 0.68f)
                cubicTo(w * 0.34f, h * 0.63f, w * 0.70f, h * 0.72f, w, h * 0.66f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                path = frontMeadow,
                brush = Brush.verticalGradient(
                    colorStops = arrayOf(
                        0.0f to Color(0xFF93D95E).copy(alpha = 0.60f),
                        0.34f to Color(0xFFC4EC9F).copy(alpha = 0.72f),
                        0.72f to Color(0xFFECF8E4),
                        1.0f to Color(0xFFF5FBF3)
                    ),
                    startY = h * 0.64f,
                    endY = h
                )
            )
        }

        // Standard app-wide bottom village tree + sun silhouette
        Image(
            painter = painterResource(id = R.drawable.iv_bottomview),
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .alpha(0.75f),
            contentScale = ContentScale.FillWidth
        )

        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(14.sdp()))

                Box(
                    modifier = Modifier
                        .size(70.sdp())
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color(0xFF2CB578).copy(alpha = 0.18f),
                                    Color.Transparent
                                )
                            ),
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        modifier = Modifier.size(54.sdp()),
                        shape = RoundedCornerShape(16.sdp()),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFFD6EFE2)),
                        shadowElevation = 4.dp
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.trasparent_logo),
                                contentDescription = stringResource(id = R.string.app_name),
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.requiredSize(66.sdp())
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.sdp()))

                Text(
                    text = stringResource(id = R.string.login_title),
                    style = TextStyle(
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Bold,
                        fontSize = 25.ssp(),
                        letterSpacing = (-0.02).em,
                        color = Color(0xFF102A1E)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.sdp())
                )

                Spacer(modifier = Modifier.height(4.sdp()))

                Text(
                    text = stringResource(id = R.string.login_subtitle),
                    style = TextStyle(
                        fontFamily = Poppins,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.ssp(),
                        lineHeight = 18.ssp(),
                        color = Color(0xFF4B6256)
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 28.sdp())
                )

                Spacer(modifier = Modifier.height(10.sdp()))

                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.90f),
                    border = BorderStroke(1.dp, Color(0xFFCBE9D6)),
                    shadowElevation = 1.dp
                ) {
                    Text(
                        text = "Local Services  •  Mandi Rates  •  Village News",
                        style = TextStyle(
                            fontFamily = Poppins,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.ssp(),
                            color = Color(0xFF197B4C)
                        ),
                        modifier = Modifier.padding(horizontal = 14.sdp(), vertical = 5.sdp())
                    )
                }

                // Hero Illustration rising directly from the green meadow
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.BottomCenter
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.login_image),
                        contentDescription = stringResource(id = R.string.app_name),
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 6.sdp())
                            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                            .drawWithContent {
                                drawContent()
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Black,
                                            0.84f to Color.Black,
                                            1.0f to Color.Transparent
                                        )
                                    ),
                                    blendMode = BlendMode.DstIn
                                )
                            }
                    )
                }

                // 2-Layer Action Card matching StandardServiceCard (white outer frame + #EFFAF6 inner mint layer)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.sdp())
                        .shadow(
                            elevation = 8.dp,
                            shape = RoundedCornerShape(24.sdp()),
                            ambientColor = Color(0xFF102A1E).copy(alpha = 0.12f),
                            spotColor = Color(0xFF102A1E).copy(alpha = 0.14f)
                        ),
                    shape = RoundedCornerShape(24.sdp()),
                    color = Color.White,
                    border = BorderStroke(1.dp, Color(0xFFE5F2EB))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(5.sdp())
                            .clip(RoundedCornerShape(19.sdp()))
                            .background(Color(0xFFEFFAF6))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.sdp(), vertical = 14.sdp()),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                        AuthGoogleButton(
                            text = stringResource(id = R.string.continue_with_google),
                            onClick = {
                                if (!state.isGoogleLoading) {
                                    onEvent(LoginEvent.GoogleSignInClicked)
                                }
                            },
                            isLoading = state.isGoogleLoading,
                            shape = RoundedCornerShape(28.sdp()),
                            heightDp = 46
                        )

                        Spacer(modifier = Modifier.height(12.sdp()))

                        Text(
                            text = stringResource(id = R.string.login_terms_prefix),
                            style = TextStyle(
                                fontFamily = Poppins,
                                fontWeight = FontWeight.Normal,
                                fontSize = 11.ssp(),
                                color = Color(0xFF63766C)
                            ),
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(2.sdp()))

                        Row(
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(id = R.string.login_terms_link),
                                style = TextStyle(
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.ssp(),
                                    color = Color(0xFF197B4C),
                                    textDecoration = TextDecoration.Underline
                                ),
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onNavigateToTerms
                                )
                            )
                            Text(
                                text = "  &  ",
                                style = TextStyle(
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.ssp(),
                                    color = Color(0xFF63766C)
                                )
                            )
                            Text(
                                text = stringResource(id = R.string.login_privacy_link),
                                style = TextStyle(
                                    fontFamily = Poppins,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.ssp(),
                                    color = Color(0xFF197B4C),
                                    textDecoration = TextDecoration.Underline
                                ),
                                modifier = Modifier.clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = onNavigateToPrivacyPolicy
                                )
                            )
                        }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.sdp()))
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun LoginScreenPreview() {
    AapanGavTheme {
        LoginScreen(
            state = LoginState(),
            onEvent = {},
            effect = emptyFlow(),
            onNavigateToHome = {},
            onLaunchGoogleSignIn = {}
        )
    }
}
