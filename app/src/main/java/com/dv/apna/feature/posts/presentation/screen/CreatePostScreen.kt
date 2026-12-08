package com.dv.apna.feature.posts.presentation.screen

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.dv.apna.R
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.home.presentation.component.rememberVoiceSearchLauncher
import com.dv.apna.feature.posts.presentation.effect.PostsEffect
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import com.dv.apna.feature.posts.presentation.state.CreatePostType
import com.dv.apna.feature.posts.presentation.state.PostsState
import com.dv.apna.feature.posts.presentation.viewmodel.PostsViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

private val LightGreenBg = Color(0xFFEFFAF6)

@Composable
fun CreatePostScreen(
    state: PostsState,
    onEvent: (PostsEvent) -> Unit,
    effect: Flow<PostsEffect>,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val fontFamily = if (configuration.locales[0].language == "hi") NotoSansHindi else Poppins

    val launchVoiceInput = rememberVoiceSearchLauncher(
        prompt = stringResource(id = R.string.whats_on_your_mind),
        onTextRecognized = { spoken ->
            val updated = if (state.draftContent.isBlank()) {
                spoken
            } else {
                "${state.draftContent.trimEnd()} $spoken"
            }
            onEvent(PostsEvent.DraftChanged(updated))
        }
    )

    val multiImagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(
            maxItems = PostsViewModel.MAX_IMAGES_PER_POST
        )
    ) { uris ->
        if (uris.isNotEmpty()) {
            onEvent(PostsEvent.DraftImagesSelected(uris.map { it.toString() }))
        }
    }

    LaunchedEffect(Unit) {
        effect.collectLatest { postEffect ->
            when (postEffect) {
                is PostsEffect.ShowMessage -> {
                    val msg = if (postEffect.arg != null) {
                        context.getString(postEffect.messageRes, postEffect.arg)
                    } else {
                        context.getString(postEffect.messageRes)
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }

                PostsEffect.PostPublished -> onNavigateBack()
                PostsEffect.ReportSubmitted,
                is PostsEffect.SharePost -> Unit
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.sdp())
        ) {
            Spacer(modifier = Modifier.height(10.sdp()))

            // Top Header: Mint pill back button + Centered "Create Post पोस्ट लिखें" title
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.sdp()),
                contentAlignment = Alignment.CenterStart
            ) {
                Surface(
                    modifier = Modifier
                        .width(34.sdp())
                        .height(46.sdp())
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onNavigateBack
                        ),
                    shape = RoundedCornerShape(24.sdp()),
                    color = AuthOtpFilledBg,
                    border = BorderStroke(1.dp, Color(0xFFD9D9D9))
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

                Text(
                    text = com.dv.apna.core.theme.bilingualText(
                        stringResource(
                            id = if (state.editingPostId != null) R.string.edit_post else R.string.create_post_title
                        )
                    ),
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.ssp(),
                        color = Color.Black
                    ),
                    maxLines = 1,
                    overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 46.sdp())
                )
            }

            Spacer(modifier = Modifier.height(8.sdp()))

            // Hero Illustration + Headline Section ("अपनी बात शेयर करें")
            CreatePostHeroSection(
                modifier = Modifier.fillMaxWidth()
            )

            // Double-layer Caption Input Card matching AapanGavEmptyData (white outer Card + LightGreenBg inner Box)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .offset(y = -(6.sdp())),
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
                            .heightIn(min = 180.sdp())
                            .padding(14.sdp()),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                if (state.draftContent.isEmpty()) {
                                    Text(
                                        text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.whats_on_your_mind)),
                                        style = TextStyle(
                                            fontFamily = fontFamily,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 13.ssp(),
                                            color = Color.Black.copy(alpha = 0.45f)
                                        ),
                                        modifier = Modifier.padding(end = 36.sdp())
                                    )
                                }
                                BasicTextField(
                                    value = state.draftContent,
                                    onValueChange = { onEvent(PostsEvent.DraftChanged(it)) },
                                    textStyle = TextStyle(
                                        fontFamily = fontFamily,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = 13.ssp(),
                                        lineHeight = 19.ssp(),
                                        color = Color.Black
                                    ),
                                    cursorBrush = SolidColor(AuthGlowGreen),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(end = 36.sdp())
                                        .heightIn(min = 88.sdp())
                                )

                                Surface(
                                    onClick = launchVoiceInput,
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(30.sdp())
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            painter = painterResource(id = R.drawable.ic_mic_voice),
                                            contentDescription = "Voice Input",
                                            tint = Color(0xFF146C2E),
                                            modifier = Modifier.size(16.sdp())
                                        )
                                    }
                                }
                            }

                            if (state.draftImageUris.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.sdp()))
                                DraftImagesRow(
                                    imageUris = state.draftImageUris,
                                    onRemoveImage = { uri ->
                                        onEvent(PostsEvent.RemoveDraftImage(uri))
                                    }
                                )
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 12.sdp()),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val canAddMore = state.draftImageUris.size < PostsViewModel.MAX_IMAGES_PER_POST
                            val limitMsg = stringResource(id = R.string.max_images_limit_msg)
                            Icon(
                                painter = painterResource(id = R.drawable.ic_post_add_image),
                                contentDescription = stringResource(id = R.string.add_image_desc),
                                tint = if (canAddMore) Color(0xFF4B5563) else Color.Black.copy(alpha = 0.25f),
                                modifier = Modifier
                                    .size(22.sdp())
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        if (canAddMore) {
                                            multiImagePicker.launch(
                                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                            )
                                        } else {
                                            Toast.makeText(context, limitMsg, Toast.LENGTH_SHORT).show()
                                        }
                                    }
                            )

                            Text(
                                text = "${state.draftContent.length}/${PostsViewModel.MAX_POST_CHARACTERS}",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.Normal,
                                    fontSize = 11.ssp(),
                                    color = Color(0xFF4B5563)
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.sdp()))

            // Primary Publish Pill Button ("Post भेजें")
            val buttonShape = RoundedCornerShape(27.sdp())
            Button(
                onClick = { onEvent(PostsEvent.PublishPost) },
                enabled = state.canPublishPost && !state.isPublishing,
                shape = buttonShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AuthGlowGreen,
                    contentColor = Color.White,
                    disabledContainerColor = AuthGlowGreen.copy(alpha = 0.45f),
                    disabledContentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(
                    defaultElevation = if (state.canPublishPost && !state.isPublishing) 6.dp else 0.dp,
                    pressedElevation = 2.dp,
                    disabledElevation = 0.dp
                ),
                contentPadding = PaddingValues(horizontal = 12.sdp(), vertical = 0.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.sdp())
                    .then(
                        if (state.canPublishPost && !state.isPublishing) {
                            Modifier.shadow(
                                elevation = 10.dp,
                                shape = buttonShape,
                                ambientColor = Color.Black.copy(alpha = 0.14f),
                                spotColor = Color.Black.copy(alpha = 0.16f)
                            )
                        } else {
                            Modifier
                        }
                    )
            ) {
                if (state.isPublishing) {
                    CircularProgressIndicator(
                        color = Color.White,
                        strokeWidth = 2.sdp(),
                        modifier = Modifier.size(20.sdp())
                    )
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.sdp())
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_post_send),
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.sdp())
                        )
                        Text(
                            text = com.dv.apna.core.theme.bilingualText(
                                stringResource(
                                    id = if (state.editingPostId != null) R.string.update_post else R.string.publish_post
                                )
                            ),
                            style = TextStyle(
                                fontFamily = fontFamily,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 15.ssp(),
                                color = Color.White
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.sdp()))
        }
    }
}

@Composable
private fun CreatePostHeroSection(
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.height(220.sdp())
    ) {
        // Soft mint-green organic background shapes behind the illustration & bottom-right
        Canvas(modifier = Modifier.fillMaxSize()) {
            val mintBlob = Color(0xFFE7F6EA)
            drawCircle(
                color = mintBlob,
                radius = size.height * 0.44f,
                center = Offset(size.width * 0.36f, size.height * 0.62f)
            )
            drawOval(
                color = mintBlob.copy(alpha = 0.85f),
                topLeft = Offset(size.width * 0.68f, size.height * 0.68f),
                size = androidx.compose.ui.geometry.Size(size.width * 0.42f, size.height * 0.48f)
            )
        }

        // Left: Woman with smartphone illustration
        Image(
            painter = painterResource(id = R.drawable.iv_create_post_hero),
            contentDescription = null,
            contentScale = ContentScale.Fit,
            alignment = Alignment.BottomStart,
            modifier = Modifier
                .fillMaxWidth(0.78f)
                .height(220.sdp())
                .align(Alignment.BottomStart)
        )

        // Right: "अपनी बात शेयर करें" + curved green brush underline
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 8.sdp(), end = 2.sdp()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "अपनी बात\nशेयर करें",
                style = TextStyle(
                    fontFamily = NotoSansHindi,
                    fontWeight = FontWeight.Bold,
                    fontSize = 21.ssp(),
                    lineHeight = 27.ssp(),
                    color = Color(0xFF146C2E),
                    textAlign = TextAlign.Center
                )
            )
            Spacer(modifier = Modifier.height(6.sdp()))
            Canvas(
                modifier = Modifier
                    .width(86.sdp())
                    .height(10.sdp())
            ) {
                val path = Path().apply {
                    moveTo(0f, size.height * 0.72f)
                    quadraticTo(
                        size.width * 0.48f,
                        size.height * 0.05f,
                        size.width,
                        size.height * 0.38f
                    )
                }
                drawPath(
                    path = path,
                    color = Color(0xFF1E8E3E),
                    style = Stroke(width = 2.6.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
private fun DraftImagesRow(
    imageUris: List<String>,
    onRemoveImage: (String) -> Unit
) {
    // Horizontally scrollable square thumbnails (max 5) with floating white shadow remove badge
    LazyRow(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 2.sdp(), bottom = 4.sdp()),
        horizontalArrangement = Arrangement.spacedBy(4.sdp())
    ) {
        items(
            items = imageUris.take(PostsViewModel.MAX_IMAGES_PER_POST),
            key = { it }
        ) { uri ->
            RemovableSquareThumbnail(onRemove = { onRemoveImage(uri) }) { thumbModifier ->
                val imageModel: Any = remember(uri) {
                    if (uri.startsWith("data:image/")) {
                        android.util.Base64.decode(uri.substringAfter("base64,"), android.util.Base64.DEFAULT)
                    } else {
                        uri
                    }
                }
                AsyncImage(
                    model = imageModel,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = thumbModifier
                )
            }
        }
    }
}

@Composable
private fun RemovableSquareThumbnail(
    onRemove: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Modifier) -> Unit
) {
    Box(
        modifier = modifier.size(102.sdp())
    ) {
        content(
            Modifier
                .align(Alignment.BottomStart)
                .size(92.sdp())
                .clip(RoundedCornerShape(12.sdp()))
                .background(Color(0xFFD9D9D9))
        )

        Surface(
            onClick = onRemove,
            shape = CircleShape,
            color = Color.White,
            shadowElevation = 5.dp,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 2.sdp(), end = 2.sdp())
                .size(22.sdp())
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_post_close),
                    contentDescription = stringResource(id = R.string.cancel),
                    tint = Color.Black,
                    modifier = Modifier.size(12.sdp())
                )
            }
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun CreatePostScreenPreview() {
    AapanGavTheme {
        CreatePostScreen(
            state = PostsState(selectedCreateType = CreatePostType.IMAGE),
            onEvent = {},
            effect = emptyFlow(),
            onNavigateBack = {}
        )
    }
}
