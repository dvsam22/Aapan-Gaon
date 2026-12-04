package com.dv.apna.feature.posts.presentation.screen

import android.content.Intent
import androidx.compose.animation.core.animateFloat
import android.os.Build
import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.snapshotFlow
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.dv.apna.R
import com.dv.apna.core.components.AapanGavEmptyData
import com.dv.apna.core.components.AppAsyncImage
import com.dv.apna.core.components.FullScreenProfileImageDialog
import com.dv.apna.core.components.SegmentedSpinner
import com.dv.apna.core.theme.AapanGavTheme
import com.dv.apna.core.theme.AuthGlowGreen
import com.dv.apna.core.theme.AuthLinkGreen
import com.dv.apna.core.theme.AuthOtpFilledBg
import com.dv.apna.core.theme.NotoSansHindi
import com.dv.apna.core.theme.Poppins
import com.dv.apna.core.utils.sdp
import com.dv.apna.core.utils.ssp
import com.dv.apna.feature.home.presentation.component.DeletePostConfirmationDialog
import com.dv.apna.feature.home.presentation.component.HomeBottomTab
import com.dv.apna.feature.home.presentation.component.HomeFloatingBottomBar
import com.dv.apna.feature.home.presentation.component.HomeNotificationBellButton
import com.dv.apna.feature.home.presentation.component.HomeSearchField
import com.dv.apna.feature.home.presentation.component.rememberVoiceSearchLauncher
import com.dv.apna.feature.posts.domain.model.PostCommentModel
import com.dv.apna.feature.posts.domain.model.PostModel
import com.dv.apna.feature.posts.presentation.effect.PostsEffect
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import com.dv.apna.feature.posts.presentation.state.PostFilter
import com.dv.apna.feature.posts.presentation.state.PostsState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.emptyFlow

@Composable
fun PostsScreen(
    state: PostsState,
    onEvent: (PostsEvent) -> Unit,
    effect: Flow<PostsEffect>,
    onNavigateToNotifications: () -> Unit,
    onNavigateToHome: () -> Unit,
    onNavigateToCreatePost: () -> Unit,
    onNavigateToEditPost: (PostModel) -> Unit = {},
    onNavigateToReportPost: (PostModel) -> Unit = {},
    onNavigateToProfile: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        PostsTabContent(
            state = state,
            onEvent = onEvent,
            effect = effect,
            onNavigateToNotifications = onNavigateToNotifications,
            onNavigateToCreatePost = onNavigateToCreatePost,
            onNavigateToEditPost = onNavigateToEditPost,
            onNavigateToReportPost = onNavigateToReportPost,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        )

        HomeFloatingBottomBar(
            selectedTab = HomeBottomTab.POSTS,
            onTabSelected = { tab ->
                when (tab) {
                    HomeBottomTab.HOME -> onNavigateToHome()
                    HomeBottomTab.POSTS -> Unit
                    HomeBottomTab.PROFILE -> onNavigateToProfile()
                }
            }
        )
    }
}

@Composable
fun PostsTabContent(
    state: PostsState,
    onEvent: (PostsEvent) -> Unit,
    effect: Flow<PostsEffect>,
    onNavigateToNotifications: () -> Unit,
    onNavigateToCreatePost: () -> Unit,
    onNavigateToEditPost: (PostModel) -> Unit = {},
    onNavigateToReportPost: (PostModel) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val fontFamily = if (configuration.locales[0].language == "hi") NotoSansHindi else Poppins
    var previewImagesState by remember { mutableStateOf<Pair<List<String>, Int>?>(null) }
    var pendingDeletePostId by remember { mutableStateOf<String?>(null) }
    val launchVoiceSearch = rememberVoiceSearchLauncher(
        prompt = stringResource(id = R.string.posts_search_hint),
        onTextRecognized = { onEvent(PostsEvent.SearchQueryChanged(it)) }
    )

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

                is PostsEffect.SharePost -> {
                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "${postEffect.authorName}: ${postEffect.content}")
                    }
                    context.startActivity(Intent.createChooser(shareIntent, null))
                }

                PostsEffect.PostPublished,
                PostsEffect.ReportSubmitted -> Unit
            }
        }
    }

    val activePostId = state.activeCommentsPostId

    previewImagesState?.let { (images, initialPage) ->
        FullScreenImageDialog(
            images = images,
            initialPage = initialPage,
            onDismiss = { previewImagesState = null }
        )
    }

    pendingDeletePostId?.let { postId ->
        DeletePostConfirmationDialog(
            onDismiss = { pendingDeletePostId = null },
            onConfirmDelete = {
                pendingDeletePostId = null
                onEvent(PostsEvent.DeletePost(postId))
            }
        )
    }

    if (activePostId != null) {
        CommentsBottomSheet(
            comments = state.activeComments,
            draft = state.commentDraft,
            isLoadingMore = state.isLoadingMoreComments,
            hasMore = state.hasMoreComments,
            fontFamily = fontFamily,
            onDraftChange = { onEvent(PostsEvent.CommentDraftChanged(it)) },
            onSubmitComment = { onEvent(PostsEvent.SubmitComment) },
            onToggleCommentLike = { commentId ->
                onEvent(PostsEvent.ToggleCommentLike(activePostId, commentId))
            },
            onLoadMore = { onEvent(PostsEvent.LoadMoreComments) },
            onDismiss = { onEvent(PostsEvent.DismissCommentsSheet) }
        )
    }

    val sheetBackdropBlur = if (activePostId != null && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        Modifier.blur(3.dp)
    } else {
        Modifier
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .then(sheetBackdropBlur)
    ) {
        // Same Pill Search + Notification Bell Header as HomeScreen
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.sdp(), end = 16.sdp(), top = 12.sdp(), bottom = 8.sdp()),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.sdp())
        ) {
            HomeSearchField(
                query = state.searchQuery,
                onQueryChange = { onEvent(PostsEvent.SearchQueryChanged(it)) },
                onVoiceClick = launchVoiceSearch,
                placeholder = stringResource(id = R.string.posts_search_hint),
                modifier = Modifier.weight(1f)
            )

            HomeNotificationBellButton(onClick = onNavigateToNotifications)
        }

        // Filter Chips Row (Latest | Popular | My Posts | Saved)
        PostsFilterRow(
            selectedFilter = state.selectedFilter,
            fontFamily = fontFamily,
            onFilterSelected = { onEvent(PostsEvent.FilterSelected(it)) }
        )

        Spacer(modifier = Modifier.height(6.sdp()))

        // Posts Feed + Floating New Post Pill
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            val visiblePosts = state.visiblePosts
            if (visiblePosts.isEmpty()) {
                val isSearching = state.searchQuery.isNotBlank()
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    AapanGavEmptyData(
                        modifier = Modifier.fillMaxWidth(),
                        message = if (isSearching) {
                            stringResource(id = R.string.no_results_found)
                        } else {
                            stringResource(id = R.string.no_posts_found)
                        },
                        subtitle = if (isSearching) {
                            "इस खोज से जुड़ी कोई पोस्ट नहीं मिली। दूसरा शब्द लिखकर देखें या सर्च साफ़ करें।"
                        } else {
                            "गाँव की कोई खबर, फोटो या ज़रूरी जानकारी सबके साथ शेयर करने के लिए नीचे बटन दबाकर अपनी पहली पोस्ट लिखें!"
                        },
                        buttonText = if (isSearching) {
                            "Clear Search"
                        } else {
                            "Create Post"
                        },
                        onActionClick = if (isSearching) {
                            { onEvent(PostsEvent.SearchQueryChanged("")) }
                        } else {
                            onNavigateToCreatePost
                        }
                    )
                }
            } else {
                val listState = rememberLazyListState()

                LaunchedEffect(listState, state.hasMorePosts, state.isLoadingMore, visiblePosts.size) {
                    snapshotFlow {
                        listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    }.collectLatest { lastVisible ->
                        if (lastVisible != null &&
                            lastVisible >= (visiblePosts.lastIndex - 2).coerceAtLeast(0) &&
                            state.hasMorePosts &&
                            !state.isLoadingMore
                        ) {
                            onEvent(PostsEvent.LoadMorePosts)
                        }
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 66.sdp())
                ) {
                    itemsIndexed(
                        items = visiblePosts,
                        key = { _, item -> item.id }
                    ) { index, post ->
                        PostFeedCard(
                            post = post,
                            fontFamily = fontFamily,
                            onLikeClick = { onEvent(PostsEvent.ToggleLike(post.id)) },
                            onCommentClick = { onEvent(PostsEvent.CommentClicked(post)) },
                            onShareClick = { onEvent(PostsEvent.ShareClicked(post)) },
                            onSaveClick = { onEvent(PostsEvent.ToggleSave(post.id)) },
                            onEditClick = { onNavigateToEditPost(post) },
                            onDeleteClick = { pendingDeletePostId = post.id },
                            onReportClick = { onNavigateToReportPost(post) },
                            onImageClick = { images, idx -> previewImagesState = images to idx }
                        )

                        if (index < visiblePosts.lastIndex) {
                            HorizontalDivider(
                                thickness = 5.sdp(),
                                color = Color(0xFFEBEBEB)
                            )
                        }
                    }

                    if (state.isLoadingMore) {
                        item(key = "posts_pagination_loader") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.sdp()),
                                contentAlignment = Alignment.Center
                            ) {
                                SegmentedSpinner(
                                    modifier = Modifier.size(24.sdp()),
                                    color = Color(0xFF139E2A)
                                )
                            }
                        }
                    }
                }
            }

            // Floating "New Post" Pill Button matching Figma Group 148
            Surface(
                onClick = onNavigateToCreatePost,
                shape = RoundedCornerShape(27.sdp()),
                color = AuthLinkGreen,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 12.sdp())
                    .height(35.sdp())
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.sdp()),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.sdp())
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_post_new_edit),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(18.sdp())
                    )
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.new_post)),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.ssp(),
                            color = Color.White
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun PostsFilterRow(
    selectedFilter: PostFilter,
    fontFamily: FontFamily,
    onFilterSelected: (PostFilter) -> Unit
) {
    val filters = listOf(
        PostFilter.LATEST to stringResource(id = R.string.posts_filter_latest),
        PostFilter.POPULAR to stringResource(id = R.string.posts_filter_popular),
        PostFilter.MY_POSTS to stringResource(id = R.string.posts_filter_my_posts),
        PostFilter.SAVED to stringResource(id = R.string.posts_filter_saved)
    )

    LazyRow(
        contentPadding = PaddingValues(horizontal = 16.sdp()),
        horizontalArrangement = Arrangement.spacedBy(6.sdp())
    ) {
        items(filters) { (filter, label) ->
            val selected = selectedFilter == filter
            Surface(
                onClick = { onFilterSelected(filter) },
                shape = RoundedCornerShape(27.sdp()),
                color = if (selected) AuthGlowGreen else Color(0xFFF6F6F8),
                border = if (selected) null else BorderStroke(1.dp, Color(0xFFE3E3E3)),
                modifier = Modifier.height(27.sdp())
            ) {
                Box(
                    modifier = Modifier.padding(horizontal = 12.sdp()),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(label),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 10.ssp(),
                            color = if (selected) Color.White else Color.Black
                        ),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun PostFeedCard(
    post: PostModel,
    fontFamily: FontFamily,
    onLikeClick: () -> Unit,
    onCommentClick: () -> Unit,
    onShareClick: () -> Unit,
    onSaveClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onReportClick: () -> Unit,
    onImageClick: (List<String>, Int) -> Unit = { _, _ -> }
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showAuthorAvatar by remember(post.authorAvatarUrl) { mutableStateOf(false) }
    val mutedActionColor = Color.Black.copy(alpha = 0.60f)

    if (showAuthorAvatar && !post.authorAvatarUrl.isNullOrBlank()) {
        FullScreenProfileImageDialog(
            imageUrl = post.authorAvatarUrl,
            title = post.authorName,
            onDismiss = { showAuthorAvatar = false }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .padding(horizontal = 16.sdp(), vertical = 12.sdp())
    ) {
        // Author Header + 3-dot Menu
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.sdp())
            ) {
                Surface(
                    shape = CircleShape,
                    color = AuthOtpFilledBg,
                    border = BorderStroke(1.dp, AuthGlowGreen.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .size(32.sdp())
                        .then(
                            if (!post.authorAvatarUrl.isNullOrBlank()) {
                                Modifier.clickable { showAuthorAvatar = true }
                            } else {
                                Modifier
                            }
                        )
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (!post.authorAvatarUrl.isNullOrBlank()) {
                            AppAsyncImage(
                                model = post.authorAvatarUrl,
                                contentDescription = post.authorName,
                                contentScale = ContentScale.Crop,
                                loaderSize = 14.sdp(),
                                modifier = Modifier.fillMaxSize()
                            )
                        } else {
                            Text(
                                text = post.authorName.firstOrNull()?.uppercase() ?: "A",
                                style = TextStyle(
                                    fontFamily = fontFamily,
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.ssp(),
                                    color = AuthLinkGreen
                                )
                            )
                        }
                    }
                }

                Column {
                    Text(
                        text = post.authorName,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 12.ssp(),
                            color = Color.Black
                        )
                    )
                    Text(
                        text = post.timeAgo,
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Normal,
                            fontSize = 9.ssp(),
                            color = Color.Black.copy(alpha = 0.50f)
                        )
                    )
                }
            }

            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(28.sdp())
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = null,
                        tint = mutedActionColor,
                        modifier = Modifier.size(18.sdp())
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                    containerColor = Color.White
                ) {
                    if (post.isOwnPost) {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Edit,
                                    contentDescription = null,
                                    tint = Color.Black,
                                    modifier = Modifier.size(18.sdp())
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(id = R.string.edit_post),
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 12.ssp(),
                                        color = Color.Black
                                    )
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEditClick()
                            }
                        )
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.DeleteOutline,
                                    contentDescription = null,
                                    tint = Color(0xFFFF1414),
                                    modifier = Modifier.size(18.sdp())
                                )
                            },
                            text = {
                                Text(
                                    text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.delete_post)),
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 12.ssp(),
                                        color = Color(0xFFFF1414)
                                    )
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onDeleteClick()
                            }
                        )
                    } else {
                        DropdownMenuItem(
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Flag,
                                    contentDescription = null,
                                    tint = Color(0xFFFF1414),
                                    modifier = Modifier.size(18.sdp())
                                )
                            },
                            text = {
                                Text(
                                    text = stringResource(id = R.string.report_post),
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 12.ssp(),
                                        color = Color(0xFFFF1414)
                                    )
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onReportClick()
                            }
                        )
                    }
                }
            }
        }

        // Post Body Copy
        if (post.content.isNotBlank()) {
            Spacer(modifier = Modifier.height(10.sdp()))
            Text(
                text = post.content,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 12.ssp(),
                    lineHeight = 18.ssp(),
                    color = Color.Black
                )
            )
        }

        // Optional Photo / Multi-Image Attachment (rounded 15px, #D9D9D9 placeholder)
        val galleryUrls = post.imageUrls.ifEmpty {
            listOfNotNull(post.imageUrl)
        }
        if (post.imageRes != null || galleryUrls.size == 1) {
            Spacer(modifier = Modifier.height(10.sdp()))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.sdp())
                    .clip(RoundedCornerShape(10.sdp()))
                    .background(Color(0xFFD9D9D9))
            ) {
                if (post.imageRes != null) {
                    Image(
                        painter = painterResource(id = post.imageRes),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    val firstUrl = galleryUrls.first()
                    val imageModel: Any = remember(firstUrl) {
                        if (firstUrl.startsWith("data:image/")) {
                            android.util.Base64.decode(firstUrl.substringAfter("base64,"), android.util.Base64.DEFAULT)
                        } else {
                            firstUrl
                        }
                    }
                    PostImageWithLoader(
                        model = imageModel,
                        contentScale = ContentScale.Crop,
                        loaderColor = Color(0xFF3C3C43),
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable { onImageClick(listOf(firstUrl), 0) }
                    )
                }
            }
        } else if (galleryUrls.size > 1) {
            Spacer(modifier = Modifier.height(10.sdp()))
            val images = galleryUrls.take(5)
            val pagerState = rememberPagerState(pageCount = { images.size })

            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.sdp())
                    .clip(RoundedCornerShape(10.sdp()))
                    .background(Color(0xFFD9D9D9))
            ) { page ->
                val pageUrl = images[page]
                val imageModel: Any = remember(pageUrl) {
                    if (pageUrl.startsWith("data:image/")) {
                        android.util.Base64.decode(pageUrl.substringAfter("base64,"), android.util.Base64.DEFAULT)
                    } else {
                        pageUrl
                    }
                }
                PostImageWithLoader(
                    model = imageModel,
                    contentScale = ContentScale.Crop,
                    loaderColor = Color(0xFF3C3C43),
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable { onImageClick(images, page) }
                )
            }

            Spacer(modifier = Modifier.height(8.sdp()))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(5.sdp(), Alignment.CenterHorizontally),
                verticalAlignment = Alignment.CenterVertically
            ) {
                repeat(images.size) { index ->
                    val isSelected = pagerState.currentPage == index
                    val dotWidth by animateDpAsState(
                        targetValue = if (isSelected) 16.sdp() else 6.sdp(),
                        label = "postCarouselDotWidth"
                    )
                    Box(
                        modifier = Modifier
                            .height(6.sdp())
                            .width(dotWidth)
                            .clip(CircleShape)
                            .background(if (isSelected) AuthGlowGreen else Color(0xFFD9D9D9))
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.sdp()))

        // Action Bar (Like, Comment, Share | Save Bookmark)
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.sdp())
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.sdp()),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onLikeClick
                    )
                ) {
                    Icon(
                        imageVector = if (post.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = null,
                        tint = if (post.isLiked) Color(0xFFFF1414) else mutedActionColor,
                        modifier = Modifier.size(18.sdp())
                    )
                    Text(
                        text = formatCompactLikesCount(post.likesCount),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.ssp(),
                            color = mutedActionColor
                        )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.sdp()),
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onCommentClick
                    )
                ) {
                    Icon(
                        imageVector = Icons.Outlined.ChatBubbleOutline,
                        contentDescription = null,
                        tint = mutedActionColor,
                        modifier = Modifier.size(17.sdp())
                    )
                    Text(
                        text = post.commentsCount.toString(),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontWeight = FontWeight.Medium,
                            fontSize = 11.ssp(),
                            color = mutedActionColor
                        )
                    )
                }

                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(id = R.string.share_post),
                    tint = mutedActionColor,
                    modifier = Modifier
                        .size(17.sdp())
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onShareClick
                        )
                )
            }

            Icon(
                imageVector = if (post.isSaved) Icons.Filled.Bookmark else Icons.Outlined.BookmarkBorder,
                contentDescription = null,
                tint = if (post.isSaved) AuthGlowGreen else mutedActionColor,
                modifier = Modifier
                    .size(19.sdp())
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onSaveClick
                    )
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CommentsBottomSheet(
    comments: List<PostCommentModel>,
    draft: String,
    isLoadingMore: Boolean = false,
    hasMore: Boolean = false,
    fontFamily: FontFamily,
    onDraftChange: (String) -> Unit,
    onSubmitComment: () -> Unit,
    onToggleCommentLike: (String) -> Unit,
    onLoadMore: () -> Unit = {},
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 30.sdp(), topEnd = 30.sdp()),
        containerColor = Color.White,
        scrimColor = Color.Black.copy(alpha = 0.22f),
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .imePadding()
                .navigationBarsPadding()
        ) {
            // Custom 40x3 black drag handle + "Comments" title matching Figma
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.sdp(), bottom = 10.sdp()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(40.sdp())
                        .height(3.sdp())
                        .clip(RoundedCornerShape(2.sdp()))
                        .background(Color.Black)
                )

                Spacer(modifier = Modifier.height(10.sdp()))

                Text(
                    text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.comments_title)),
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.ssp(),
                        lineHeight = 21.ssp(),
                        color = Color.Black
                    )
                )
            }

            if (comments.isEmpty()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.no_comments_yet)),
                        style = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 11.ssp(),
                            color = Color.Black.copy(alpha = 0.45f)
                        )
                    )
                }
            } else {
                val commentsListState = rememberLazyListState()

                LaunchedEffect(commentsListState, hasMore, isLoadingMore, comments.size) {
                    snapshotFlow {
                        commentsListState.layoutInfo.visibleItemsInfo.lastOrNull()?.index
                    }.collectLatest { lastVisible ->
                        if (lastVisible != null &&
                            lastVisible >= (comments.lastIndex - 2).coerceAtLeast(0) &&
                            hasMore &&
                            !isLoadingMore
                        ) {
                            onLoadMore()
                        }
                    }
                }

                LazyColumn(
                    state = commentsListState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(
                        start = 16.sdp(),
                        end = 16.sdp(),
                        top = 6.sdp(),
                        bottom = 12.sdp()
                    ),
                    verticalArrangement = Arrangement.spacedBy(14.sdp())
                ) {
                    items(comments, key = { it.id }) { comment ->
                        CommentItemRow(
                            comment = comment,
                            fontFamily = fontFamily,
                            onLikeClick = { onToggleCommentLike(comment.id) }
                        )
                    }

                    if (isLoadingMore) {
                        item(key = "comments_pagination_loader") {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.sdp()),
                                contentAlignment = Alignment.Center
                            ) {
                                SegmentedSpinner(
                                    modifier = Modifier.size(20.sdp()),
                                    color = Color(0xFF139E2A)
                                )
                            }
                        }
                    }
                }
            }

            HorizontalDivider(thickness = 1.dp, color = Color(0xFFEBEBEB))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.sdp(), vertical = 10.sdp()),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.sdp())
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(40.sdp())
                        .clip(RoundedCornerShape(19.sdp()))
                        .background(Color(0xFFF6F6F8))
                        .border(
                            width = 1.sdp(),
                            color = AuthGlowGreen.copy(alpha = 0.45f),
                            shape = RoundedCornerShape(19.sdp())
                        )
                        .padding(horizontal = 14.sdp()),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = draft,
                        onValueChange = onDraftChange,
                        singleLine = true,
                        cursorBrush = SolidColor(AuthGlowGreen),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = { onSubmitComment() }),
                        textStyle = TextStyle(
                            fontFamily = fontFamily,
                            fontSize = 11.ssp(),
                            color = Color.Black
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        decorationBox = { innerTextField ->
                            if (draft.isEmpty()) {
                                Text(
                                    text = com.dv.apna.core.theme.bilingualText(stringResource(id = R.string.write_comment_hint)),
                                    style = TextStyle(
                                        fontFamily = fontFamily,
                                        fontSize = 11.ssp(),
                                        color = Color.Black.copy(alpha = 0.40f)
                                    )
                                )
                            }
                            innerTextField()
                        }
                    )
                }

                val canSend = draft.isNotBlank()
                Box(
                    modifier = Modifier
                        .size(36.sdp())
                        .clip(CircleShape)
                        .background(if (canSend) AuthGlowGreen else Color(0xFFD9D9D9))
                        .clickable(enabled = canSend, onClick = onSubmitComment),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = stringResource(id = R.string.send_comment),
                        tint = Color.White,
                        modifier = Modifier.size(16.sdp())
                    )
                }
            }
        }
    }
}

@Composable
private fun CommentItemRow(
    comment: PostCommentModel,
    fontFamily: FontFamily,
    onLikeClick: () -> Unit
) {
    val likeInteraction = remember { MutableInteractionSource() }
    var showCommentAvatar by remember(comment.authorAvatarUrl) { mutableStateOf(false) }

    if (showCommentAvatar && !comment.authorAvatarUrl.isNullOrBlank()) {
        FullScreenProfileImageDialog(
            imageUrl = comment.authorAvatarUrl,
            title = comment.authorName,
            onDismiss = { showCommentAvatar = false }
        )
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Box(
            modifier = Modifier
                .size(24.sdp())
                .clip(CircleShape)
                .background(AuthOtpFilledBg)
                .border(1.dp, AuthGlowGreen.copy(alpha = 0.35f), CircleShape)
                .then(
                    if (!comment.authorAvatarUrl.isNullOrBlank()) {
                        Modifier.clickable { showCommentAvatar = true }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (!comment.authorAvatarUrl.isNullOrBlank()) {
                AppAsyncImage(
                    model = comment.authorAvatarUrl,
                    contentDescription = comment.authorName,
                    contentScale = ContentScale.Crop,
                    loaderSize = 12.sdp(),
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = comment.authorName.firstOrNull()?.uppercase() ?: "U",
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.ssp(),
                        color = AuthLinkGreen
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(8.sdp()))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.sdp())
            ) {
                Text(
                    text = comment.authorName,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Medium,
                        fontSize = 10.ssp(),
                        lineHeight = 15.ssp(),
                        color = Color.Black
                    )
                )

                Text(
                    text = comment.timeAgo,
                    style = TextStyle(
                        fontFamily = fontFamily,
                        fontWeight = FontWeight.Normal,
                        fontSize = 8.ssp(),
                        lineHeight = 12.ssp(),
                        color = Color.Black.copy(alpha = 0.50f)
                    )
                )
            }

            Spacer(modifier = Modifier.height(3.sdp()))

            Text(
                text = comment.text,
                style = TextStyle(
                    fontFamily = fontFamily,
                    fontWeight = FontWeight.Normal,
                    fontSize = 10.ssp(),
                    lineHeight = 15.ssp(),
                    color = Color.Black
                )
            )
        }

        Spacer(modifier = Modifier.width(8.sdp()))

        Icon(
            imageVector = if (comment.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
            contentDescription = null,
            tint = if (comment.isLiked) Color(0xFFFF1414) else Color.Black.copy(alpha = 0.60f),
            modifier = Modifier
                .padding(top = 4.sdp())
                .size(16.sdp())
                .clickable(
                    interactionSource = likeInteraction,
                    indication = null,
                    onClick = onLikeClick
                )
        )
    }
}

@Composable
private fun FullScreenImageDialog(
    images: List<String>,
    initialPage: Int,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        val pagerState = rememberPagerState(
            initialPage = initialPage.coerceIn(0, (images.size - 1).coerceAtLeast(0)),
            pageCount = { images.size }
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val url = images[page]
                val imageModel: Any = remember(url) {
                    if (url.startsWith("data:image/")) {
                        android.util.Base64.decode(url.substringAfter("base64,"), android.util.Base64.DEFAULT)
                    } else {
                        url
                    }
                }
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    PostImageWithLoader(
                        model = imageModel,
                        contentScale = ContentScale.Fit,
                        loaderColor = Color.White,
                        modifier = Modifier.fillMaxSize()
                    )
                }
            }

            if (images.size > 1) {
                Surface(
                    shape = RoundedCornerShape(14.sdp()),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 18.sdp())
                ) {
                    Text(
                        text = "${pagerState.currentPage + 1} / ${images.size}",
                        style = TextStyle(
                            fontSize = 12.ssp(),
                            fontWeight = FontWeight.Medium,
                            color = Color.White
                        ),
                        modifier = Modifier.padding(horizontal = 12.sdp(), vertical = 5.sdp())
                    )
                }

                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.sdp()),
                    horizontalArrangement = Arrangement.spacedBy(6.sdp(), Alignment.CenterHorizontally),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(images.size) { idx ->
                        val isSelected = pagerState.currentPage == idx
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 8.sdp() else 6.sdp())
                                .clip(CircleShape)
                                .background(
                                    if (isSelected) AuthLinkGreen else Color.White.copy(alpha = 0.40f)
                                )
                        )
                    }
                }
            }

            Surface(
                onClick = onDismiss,
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.sdp())
                    .size(36.sdp())
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Filled.Close,
                        contentDescription = stringResource(id = R.string.back),
                        tint = Color.White,
                        modifier = Modifier.size(20.sdp())
                    )
                }
            }
        }
    }
}

private fun formatCompactLikesCount(count: Int): String {
    return when {
        count >= 1_000_000 -> {
            val formatted = String.format(java.util.Locale.US, "%.1f", count / 1_000_000.0)
                .removeSuffix(".0")
            "${formatted}M"
        }
        count >= 1_000 -> {
            val formatted = String.format(java.util.Locale.US, "%.1f", count / 1_000.0)
                .removeSuffix(".0")
            "${formatted}K"
        }
        count > 2 -> "2+ more"
        else -> count.coerceAtLeast(0).toString()
    }
}

@Composable
private fun PostImageWithLoader(
    model: Any,
    contentScale: ContentScale,
    loaderColor: Color,
    modifier: Modifier = Modifier
) {
    var isLoading by remember(model) { mutableStateOf(true) }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        AsyncImage(
            model = model,
            contentDescription = null,
            contentScale = contentScale,
            onLoading = { isLoading = true },
            onSuccess = { isLoading = false },
            onError = { isLoading = false },
            modifier = Modifier.fillMaxSize()
        )
        if (isLoading) {
            SegmentedSpinner(
                modifier = Modifier.size(20.sdp()),
                color = Color(0xFF139E2A)
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
private fun PostsScreenPreview() {
    AapanGavTheme {
        PostsScreen(
            state = PostsState(
                posts = listOf(
                    PostModel(
                        id = "1",
                        authorName = "Ramesh Verma",
                        timeAgo = "1hr ago",
                        content = "Sample village update post for preview.",
                        likesCount = 123,
                        commentsCount = 64,
                        isLiked = true
                    )
                )
            ),
            onEvent = {},
            effect = emptyFlow(),
            onNavigateToNotifications = {},
            onNavigateToHome = {},
            onNavigateToCreatePost = {},
            onNavigateToProfile = {}
        )
    }
}
