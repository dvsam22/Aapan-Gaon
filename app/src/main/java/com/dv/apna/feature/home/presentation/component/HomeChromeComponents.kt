package com.dv.apna.feature.home.presentation.component

import android.app.Activity
import android.content.Intent
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathOperation
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.dv.apna.R
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp

enum class HomeBottomTab {
    HOME,
    POSTS,
    PROFILE
}

/**
 * Circular #EFFAF6 notification bell button shared by Home and Posts top bars.
 */
@Composable
fun HomeNotificationBellButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.size(40.sdp()),
        shape = CircleShape,
        color = Color(0xFFEFFAF6),
        border = BorderStroke(1.dp, Color(0xFFD9D9D9)),
        onClick = onClick
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = stringResource(id = R.string.notification),
                modifier = Modifier.size(20.sdp()),
                tint = AuthGlowGreen
            )
        }
    }
}

/**
 * Reusable speech recognizer launcher for Home and Posts search bars.
 */
@Composable
fun rememberVoiceSearchLauncher(
    prompt: String,
    languageTag: String? = null,
    onTextRecognized: (String) -> Unit
): () -> Unit {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spokenText = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
            if (!spokenText.isNullOrBlank()) {
                onTextRecognized(spokenText)
            }
        }
    }

    return {
        val speechLang = languageTag ?: run {
            val isHindi = context.resources.configuration.locales[0]
                .language.equals("hi", ignoreCase = true)
            if (isHindi) "hi-IN" else "en-IN"
        }
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(
                    RecognizerIntent.EXTRA_LANGUAGE_MODEL,
                    RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
                )
                putExtra(RecognizerIntent.EXTRA_LANGUAGE, speechLang)
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, speechLang)
                putExtra(RecognizerIntent.EXTRA_CALLING_PACKAGE, context.packageName)
                putExtra(RecognizerIntent.EXTRA_PROMPT, prompt)
            }
            launcher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(
                context,
                context.getString(R.string.voice_not_supported),
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}

/**
 * Pill-shaped green-outlined Search & Voice bar matching What to Cook Today's search box.
 */
@Composable
fun HomeSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
    placeholder: String = stringResource(id = R.string.search_hint)
) {
    val configuration = LocalConfiguration.current
    val isHindi = configuration.locales[0].language == "hi"
    val fontFamily = if (isHindi) NotoSansHindi else Poppins
    val focusManager = LocalFocusManager.current

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(40.sdp())
            .background(Color.White, CircleShape)
            .border(width = 1.sdp(), color = AuthGlowGreen, shape = CircleShape)
            .padding(horizontal = 11.sdp()),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = placeholder,
                tint = AuthGlowGreen,
                modifier = Modifier.size(18.sdp())
            )

            Spacer(modifier = Modifier.width(8.sdp()))

            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(placeholder),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 11.ssp(),
                            color = Color(0xFF8391A1)
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.ssp(),
                        color = Color(0xFF1E232C)
                    ),
                    cursorBrush = SolidColor(AuthGlowGreen),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = { focusManager.clearFocus() }),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(24.sdp())
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = stringResource(id = R.string.clear_search),
                        tint = Color.Gray,
                        modifier = Modifier.size(15.sdp())
                    )
                }
                Spacer(modifier = Modifier.width(4.sdp()))
            }

            Surface(
                modifier = Modifier
                    .size(28.sdp())
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onVoiceClick
                    ),
                shape = CircleShape,
                color = Color(0xFFEFFAF6)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_mic_voice),
                        contentDescription = "Voice",
                        tint = AuthGlowGreen,
                        modifier = Modifier.size(15.sdp())
                    )
                }
            }
        }
    }
}

/**
 * Right-edge expandable Add Service tab matching Figma Group 211 (<) and Group 210 (+ Add Service).
 */
@Composable
fun HomeRightEdgeTab(
    expanded: Boolean,
    onExpandClick: () -> Unit,
    onAddServiceClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isHindi = configuration.locales[0].language == "hi"
    val fontFamily = if (isHindi) NotoSansHindi else Poppins
    val collapsedShape = RoundedCornerShape(topStart = 10.sdp(), bottomStart = 10.sdp())
    val expandedMergedShape = remember {
        GenericShape { size, _ ->
            val circleRadius = size.height / 2f
            val barHeight = size.height * 0.80f
            val barTop = (size.height - barHeight) / 2f
            val barBottom = barTop + barHeight
            val barRadius = barHeight / 2f

            val circlePath = Path().apply {
                addOval(Rect(0f, 0f, circleRadius * 2f, size.height))
            }
            val barPath = Path().apply {
                addRoundRect(
                    RoundRect(
                        left = circleRadius,
                        top = barTop,
                        right = size.width,
                        bottom = barBottom,
                        topLeftCornerRadius = CornerRadius(barRadius, barRadius),
                        bottomLeftCornerRadius = CornerRadius(barRadius, barRadius),
                        topRightCornerRadius = CornerRadius.Zero,
                        bottomRightCornerRadius = CornerRadius.Zero
                    )
                )
            }
            op(circlePath, barPath, PathOperation.Union)
        }
    }

    AnimatedContent(
        targetState = expanded,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        label = "RightEdgeAddServiceTab",
        modifier = modifier
    ) { isExpanded ->
        if (!isExpanded) {
            Surface(
                onClick = onExpandClick,
                shape = collapsedShape,
                color = AuthGlowGreen,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .width(36.sdp())
                    .height(38.sdp())
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(id = R.string.add_service),
                        tint = Color.White,
                        modifier = Modifier.size(22.sdp())
                    )
                }
            }
        } else {
            val circleSize = 44.sdp()
            Surface(
                onClick = onAddServiceClick,
                shape = expandedMergedShape,
                color = AuthGlowGreen,
                shadowElevation = 6.dp,
                modifier = Modifier.height(circleSize)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(end = 16.sdp())
                ) {
                    Box(
                        modifier = Modifier.size(circleSize),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.size(18.sdp())) {
                            val strokePx = 2.4.dp.toPx()
                            val center = size.width / 2f
                            drawLine(
                                color = Color.White,
                                start = Offset(0f, center),
                                end = Offset(size.width, center),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = Color.White,
                                start = Offset(center, 0f),
                                end = Offset(center, size.height),
                                strokeWidth = strokePx,
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.sdp()))

                    Text(
                        text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.add_service)),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.ssp(),
                            color = Color.White
                        ),
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Floating pill navigation bar matching Figma Group 64 + Group 144 (Home | Posts | Profile).
 */
@Composable
fun HomeFloatingBottomBar(
    selectedTab: HomeBottomTab,
    onTabSelected: (HomeBottomTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val configuration = LocalConfiguration.current
    val isHindi = configuration.locales[0].language == "hi"
    val fontFamily = if (isHindi) NotoSansHindi else Poppins
    val capsuleShape = RoundedCornerShape(60.sdp())

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    0.0f to Color.Transparent,
                    0.55f to Color.White.copy(alpha = 0.85f),
                    1.0f to Color.White
                )
            )
            .padding(start = 16.sdp(), end = 16.sdp(), top = 4.sdp(), bottom = 4.sdp()),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = capsuleShape,
            color = Color.White,
            border = BorderStroke(1.sdp(), AuthGlowGreen.copy(alpha = 0.30f)),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.sdp())
                .shadow(
                    elevation = 6.dp,
                    shape = capsuleShape,
                    ambientColor = Color(0x40091E42),
                    spotColor = Color(0x40091E42)
                )
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val indicatorWidth = 48.sdp()
                val slotWidth = maxWidth / 3f
                val targetIndicatorX = (slotWidth * selectedTab.ordinal) +
                    ((slotWidth - indicatorWidth) / 2f)
                val indicatorOffsetX by animateDpAsState(
                    targetValue = targetIndicatorX,
                    animationSpec = spring(
                        dampingRatio = 0.82f,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "BottomNavIndicatorSlide"
                )

                Row(
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HomeNavTabItem(
                        label = stringResource(id = R.string.nav_home),
                        iconRes = if (selectedTab == HomeBottomTab.HOME) {
                            R.drawable.ic_nav_home_selected
                        } else {
                            R.drawable.ic_nav_home_unselected
                        },
                        selected = selectedTab == HomeBottomTab.HOME,
                        fontFamily = fontFamily,
                        onClick = { onTabSelected(HomeBottomTab.HOME) },
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.sdp())
                            .background(Color.Black.copy(alpha = 0.15f))
                    )

                    HomeNavTabItem(
                        label = stringResource(id = R.string.nav_posts),
                        iconRes = if (selectedTab == HomeBottomTab.POSTS) {
                            R.drawable.ic_nav_posts_selected
                        } else {
                            R.drawable.ic_nav_posts_unselected
                        },
                        selected = selectedTab == HomeBottomTab.POSTS,
                        fontFamily = fontFamily,
                        onClick = { onTabSelected(HomeBottomTab.POSTS) },
                        modifier = Modifier.weight(1f)
                    )

                    Box(
                        modifier = Modifier
                            .width(1.dp)
                            .height(28.sdp())
                            .background(Color.Black.copy(alpha = 0.15f))
                    )

                    HomeNavTabItem(
                        label = stringResource(id = R.string.nav_profile),
                        iconRes = if (selectedTab == HomeBottomTab.PROFILE) {
                            R.drawable.ic_nav_profile_selected
                        } else {
                            R.drawable.ic_nav_profile_unselected
                        },
                        selected = selectedTab == HomeBottomTab.PROFILE,
                        fontFamily = fontFamily,
                        onClick = { onTabSelected(HomeBottomTab.PROFILE) },
                        modifier = Modifier.weight(1f)
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .offset(x = indicatorOffsetX)
                        .width(indicatorWidth)
                        .height(3.sdp())
                        .clip(RoundedCornerShape(topStart = 4.sdp(), topEnd = 4.sdp()))
                        .background(AuthLinkGreen)
                )
            }
        }
    }
}

@Composable
private fun HomeNavTabItem(
    label: String,
    @DrawableRes iconRes: Int,
    selected: Boolean,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val contentColor by animateColorAsState(
        targetValue = if (selected) AuthLinkGreen else Color(0xFF808080),
        animationSpec = tween(durationMillis = 200),
        label = "BottomNavLabelColor"
    )
    val iconScale by animateFloatAsState(
        targetValue = if (selected) 1.06f else 1f,
        animationSpec = spring(
            dampingRatio = 0.75f,
            stiffness = Spring.StiffnessMedium
        ),
        label = "BottomNavIconScale"
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = iconRes),
                contentDescription = label,
                modifier = Modifier
                    .size(19.sdp())
                    .scale(iconScale),
                contentScale = ContentScale.Fit
            )
            Spacer(modifier = Modifier.height(1.sdp()))
            Text(
                text = label,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Medium,
                    fontSize = 10.ssp(),
                    color = contentColor
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
