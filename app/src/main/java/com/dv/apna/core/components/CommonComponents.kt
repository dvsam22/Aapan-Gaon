package com.dv.apna.core.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.SubcomposeAsyncImage
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.dv.apna.R
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import java.net.URLEncoder

private val BrandGreen = Color(0xFF38C792)
private val LightGreenBg = Color(0xFFEFFAF6)
private val TextDark = Color(0xFF1E232C)
private val TextMuted = Color(0xFF8391A1)

@Composable
fun AapanGavButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    containerColor: Color = Color(0xFF38C792),
    contentColor: Color = Color.White,
    disabledContainerColor: Color = Color(0xFF38C792).copy(alpha = 0.4f),
    disabledContentColor: Color = Color.White,
    leadingIcon: (@Composable () -> Unit)? = null
) {
    Button(
        onClick = onClick,
        modifier = modifier
            .fillMaxWidth()
            .height(40.sdp()),
        enabled = enabled,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = disabledContainerColor,
            disabledContentColor = disabledContentColor
        ),
        shape = RoundedCornerShape(27.sdp()),
        contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            if (leadingIcon != null) {
                leadingIcon()
                Spacer(modifier = Modifier.width(6.sdp()))
            }
            Text(
                text = com.dv.apna.core.theme.bilingualText(text),
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 13.ssp()
                )
            )
        }
    }
}

@Composable
fun AapanGavCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.sdp()),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.sdp())
    ) {
        Column(
            modifier = Modifier.padding(16.sdp()),
            content = content
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AapanGavToolbar(
    title: String,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    CenterAlignedTopAppBar(
        title = {
            Text(
                text = com.dv.apna.core.theme.bilingualText(title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.ssp(),
                    fontWeight = FontWeight.Bold
                )
            )
        },
        navigationIcon = {
            if (onBackClick != null) {
                IconButton(onClick = onBackClick) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        modifier = Modifier.size(24.sdp())
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.primary,
            titleContentColor = MaterialTheme.colorScheme.onPrimary,
            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
        )
    )
}

@Composable
fun AapanGavLoading(
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.sdp()),
            color = MaterialTheme.colorScheme.primary
        )
    }
}

val LocalNavigateToAddBusiness = compositionLocalOf<() -> Unit> { {} }

@Composable
fun AapanGavEmptyData(
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .padding(top = 24.sdp()),
    message: String = stringResource(id = R.string.no_data_found_title),
    subtitle: String? = stringResource(id = R.string.no_data_found_subtitle),
    buttonText: String = stringResource(id = R.string.add_information),
    iconEmoji: String = "🤝",
    showActionButton: Boolean = true,
    horizontalPadding: Dp = 16.sdp(),
    onActionClick: (() -> Unit)? = null
) {
    val defaultNavigateToAddBusiness = LocalNavigateToAddBusiness.current

    Box(
        modifier = modifier.padding(horizontal = horizontalPadding),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.sdp()),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            elevation = CardDefaults.cardElevation(defaultElevation = 3.sdp())
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.sdp())
                    .background(LightGreenBg, RoundedCornerShape(8.sdp()))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.sdp()),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Top Friendly Icon Badge
                    Box(
                        modifier = Modifier
                            .size(56.sdp())
                            .clip(CircleShape)
                            .background(Color.White),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = iconEmoji,
                            fontSize = 28.ssp()
                        )
                    }

                    Spacer(modifier = Modifier.height(14.sdp()))

                    // Title Header ("No Data Found" or custom title/message)
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(message),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.ssp()
                        ),
                        color = TextDark,
                        textAlign = TextAlign.Center
                    )

                    // Support Message
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(8.sdp()))
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(subtitle),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontSize = 12.ssp(),
                                color = TextMuted,
                                lineHeight = 18.ssp()
                            ),
                            textAlign = TextAlign.Center
                        )
                    }

                    // Action Button (shown only if showActionButton is true)
                    if (showActionButton) {
                        Spacer(modifier = Modifier.height(20.sdp()))

                        AapanGavButton(
                            text = buttonText,
                            onClick = {
                                if (onActionClick != null) {
                                    onActionClick()
                                } else {
                                    defaultNavigateToAddBusiness()
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AapanGavErrorScreen(
    message: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier.fillMaxSize()
) {
    Column(
        modifier = modifier.padding(24.sdp()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyLarge.copy(fontSize = 16.ssp()),
            color = MaterialTheme.colorScheme.error,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(16.sdp()))
        AapanGavButton(
            text = "Retry",
            onClick = onRetry,
            modifier = Modifier.fillMaxWidth(0.5f)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun AapanGavEmptyDataPreview() {
    AapanGavEmptyData()
}

/**
 * Standardized 4-field service card used across all service listing screens:
 * 1. Name, 2. Village, 3. Details/Note (with R.drawable.receipt + hardcoded "Details/Note"), 4. Phone (Call Now).
 */
@Composable
fun AppAsyncImage(
    model: Any?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop,
    alignment: Alignment = Alignment.Center,
    loaderSize: androidx.compose.ui.unit.Dp = 18.dp
) {
    SubcomposeAsyncImage(
        model = model,
        contentDescription = contentDescription,
        modifier = modifier,
        contentScale = contentScale,
        alignment = alignment,
        loading = {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                SegmentedSpinner(
                    modifier = Modifier.size(loaderSize),
                    color = Color(0xFF139E2A)
                )
            }
        }
    )
}

@Composable
fun SegmentedSpinner(
    modifier: Modifier = Modifier,
    color: Color = Color(0xFF139E2A),
    spokeCount: Int = 8
) {
    val transition = rememberInfiniteTransition(label = "segmented_spinner")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = spokeCount.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "spoke_progress"
    )
    val activeIndex = progress.toInt() % spokeCount

    Canvas(modifier = modifier) {
        val diameter = size.minDimension
        val center = Offset(size.width / 2f, size.height / 2f)
        val innerRadius = diameter * 0.24f
        val outerRadius = diameter * 0.44f
        val strokeWidth = diameter * 0.13f

        for (i in 0 until spokeCount) {
            val angleRad = Math.toRadians((i * (360.0 / spokeCount)) - 90.0)
            val cos = kotlin.math.cos(angleRad).toFloat()
            val sin = kotlin.math.sin(angleRad).toFloat()

            val stepsBehind = (activeIndex - i + spokeCount) % spokeCount
            val alpha = (1f - stepsBehind * 0.12f).coerceAtLeast(0.16f)

            drawLine(
                color = color.copy(alpha = alpha),
                start = Offset(center.x + innerRadius * cos, center.y + innerRadius * sin),
                end = Offset(center.x + outerRadius * cos, center.y + outerRadius * sin),
                strokeWidth = strokeWidth,
                cap = StrokeCap.Round
            )
        }
    }
}

@Composable
fun StandardServiceCard(
    name: String,
    village: String,
    detailsNote: String,
    onCallClick: () -> Unit,
    modifier: Modifier = Modifier,
    iconPainter: Painter? = null,
    iconVector: ImageVector? = null,
    imageUrl: String? = null,
    fallbackImageUrl: String? = null,
    showCallButton: Boolean = true
) {
    val resolvedImageUrl = imageUrl?.takeIf { it.isNotBlank() } ?: fallbackImageUrl?.takeIf { it.isNotBlank() }
    var isExpanded by remember(detailsNote) { mutableStateOf(false) }
    var hasOverflow by remember(detailsNote) { mutableStateOf(false) }
    var showFullProfileImage by remember(resolvedImageUrl) { mutableStateOf(false) }

    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 5.sdp(),
                shape = RoundedCornerShape(16.sdp()),
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.14f),
                spotColor = Color.Black.copy(alpha = 0.14f)
            ),
        shape = RoundedCornerShape(16.sdp()),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5F2EB))
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.sdp())
                .clip(RoundedCornerShape(12.sdp()))
                .background(Color(0xFFEFFAF6))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.sdp())
                    .animateContentSize()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(58.sdp())
                            .clip(RoundedCornerShape(10.sdp()))
                            .background(Color.White)
                            .then(
                                if (resolvedImageUrl != null) {
                                    Modifier.clickable { showFullProfileImage = true }
                                } else {
                                    Modifier
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        when {
                            resolvedImageUrl != null -> AppAsyncImage(
                                model = resolvedImageUrl,
                                contentDescription = name,
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                loaderSize = 18.dp
                            )
                            iconPainter != null -> Icon(
                                painter = iconPainter,
                                contentDescription = name,
                                modifier = Modifier.size(26.sdp()),
                                tint = Color(0xFF138A4B)
                            )
                            iconVector != null -> Icon(
                                imageVector = iconVector,
                                contentDescription = name,
                                modifier = Modifier.size(26.sdp()),
                                tint = Color(0xFF138A4B)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.sdp()))

                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.sdp())
                    ) {
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(name),
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.ssp()
                            ),
                            color = Color(0xFF112922),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (village.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.iv_location),
                                    contentDescription = null,
                                    modifier = Modifier.size(12.sdp()),
                                    tint = Color(0xFF138A4B)
                                )
                                Spacer(modifier = Modifier.width(4.sdp()))
                                Text(
                                    text = com.dv.apna.core.theme.bilingualText(village),
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontSize = 11.ssp(),
                                        color = Color(0xFF3E5A4D)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        if (detailsNote.isNotBlank()) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    painter = painterResource(id = R.drawable.receipt),
                                    contentDescription = null,
                                    modifier = Modifier.size(12.sdp()),
                                    tint = Color(0xFF138A4B)
                                )
                                Spacer(modifier = Modifier.width(4.sdp()))
                                Text(
                                    text = "Details/Note",
                                    style = MaterialTheme.typography.bodySmall.copy(
                                        fontWeight = FontWeight.SemiBold,
                                        fontSize = 11.ssp()
                                    ),
                                    color = Color(0xFF138A4B)
                                )
                            }
                        }
                    }
                }

                if (detailsNote.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.sdp()))

                    Text(
                        text = com.dv.apna.core.theme.bilingualText(detailsNote.trim()),
                        style = MaterialTheme.typography.bodySmall.copy(
                            fontSize = 12.ssp(),
                            lineHeight = 16.ssp(),
                            color = Color(0xFF5E7168)
                        ),
                        maxLines = if (isExpanded) Int.MAX_VALUE else 3,
                        overflow = TextOverflow.Ellipsis,
                        onTextLayout = { result ->
                            if (!isExpanded) {
                                hasOverflow = result.hasVisualOverflow
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (hasOverflow || isExpanded) {
                        Text(
                            text = if (isExpanded) "Read less" else "Read more",
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 11.ssp()
                            ),
                            color = Color(0xFF139C5A),
                            modifier = Modifier
                                .padding(top = 3.sdp())
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null
                                ) {
                                    isExpanded = !isExpanded
                                }
                        )
                    }
                }

                if (showCallButton) {
                    Spacer(modifier = Modifier.height(10.sdp()))

                    AapanGavButton(
                        text = stringResource(id = R.string.call_now),
                        onClick = onCallClick,
                        leadingIcon = {
                            Icon(
                                painter = painterResource(R.drawable.iv_call),
                                contentDescription = null,
                                modifier = Modifier.size(16.sdp()),
                                tint = Color.White
                            )
                        }
                    )
                }
            }
        }
    }

    if (showFullProfileImage && resolvedImageUrl != null) {
        FullScreenProfileImageDialog(
            imageUrl = resolvedImageUrl,
            title = name,
            onDismiss = { showFullProfileImage = false }
        )
    }
}

@Composable
fun FullScreenProfileImageDialog(
    imageUrl: String,
    title: String,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        var scale by remember(imageUrl) { mutableFloatStateOf(1f) }
        var offset by remember(imageUrl) { mutableStateOf(Offset.Zero) }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.94f))
                .statusBarsPadding()
                .navigationBarsPadding()
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { onDismiss() },
                        onDoubleTap = {
                            if (scale > 1.05f) {
                                scale = 1f
                                offset = Offset.Zero
                            } else {
                                scale = 2.5f
                            }
                        }
                    )
                }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(Unit) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 4f)
                            scale = newScale
                            offset = if (newScale > 1f) {
                                offset + pan
                            } else {
                                Offset.Zero
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                AppAsyncImage(
                    model = imageUrl,
                    contentDescription = title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.sdp())
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(horizontal = 16.sdp(), vertical = 14.sdp()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = com.dv.apna.core.theme.bilingualText(title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 15.ssp()
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(36.sdp())
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.16f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(20.sdp())
                    )
                }
            }
        }
    }
}
