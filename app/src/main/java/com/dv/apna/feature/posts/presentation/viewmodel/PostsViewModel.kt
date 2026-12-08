package com.dv.apna.feature.posts.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dv.apna.R
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.posts.data.PostsRepository
import com.dv.apna.feature.posts.domain.model.PostCommentModel
import com.dv.apna.feature.posts.domain.model.PostModel
import com.dv.apna.feature.posts.presentation.effect.PostsEffect
import com.dv.apna.feature.posts.presentation.event.PostsEvent
import com.dv.apna.feature.posts.presentation.state.CreatePostType
import com.dv.apna.feature.posts.presentation.state.PostsState
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class PostsViewModel @Inject constructor(
    private val firebaseAuth: FirebaseAuth,
    private val preferenceManager: PreferenceManager,
    private val postsRepository: PostsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(PostsState())
    val state = _state.asStateFlow()

    private val _effect = MutableSharedFlow<PostsEffect>()
    val effect = _effect.asSharedFlow()

    private var commentsJob: Job? = null
    private var latestPosts: List<PostModel> = emptyList()
    private var olderPosts: List<PostModel> = emptyList()
    private var lastDocumentSnapshot: DocumentSnapshot? = null
    private var latestComments: List<PostCommentModel> = emptyList()
    private var olderComments: List<PostCommentModel> = emptyList()
    private var lastCommentSnapshot: DocumentSnapshot? = null

    init {
        observePosts()
    }

    private fun observePosts() {
        viewModelScope.launch {
            preferenceManager.villageId
                .flatMapLatest { villageId ->
                    olderPosts = emptyList()
                    lastDocumentSnapshot = null
                    postsRepository.observePosts(villageId)
                }
                .collectLatest { page ->
                    latestPosts = page.posts
                    if (olderPosts.isEmpty()) {
                        lastDocumentSnapshot = page.lastDocument
                    }
                    val merged = (latestPosts + olderPosts).distinctBy { it.id }
                    val hasMore = if (olderPosts.isEmpty()) page.hasMore else _state.value.hasMorePosts
                    _state.update {
                        it.copy(
                            posts = merged,
                            isLoading = false,
                            hasMorePosts = hasMore
                        )
                    }
                }
        }
    }

    private fun loadMorePosts() {
        val current = _state.value
        val cursor = lastDocumentSnapshot ?: return
        if (current.isLoadingMore || !current.hasMorePosts) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMore = true) }
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                val nextPage = postsRepository.loadMorePosts(villageId, cursor)
                olderPosts = (olderPosts + nextPage.posts).distinctBy { it.id }
                lastDocumentSnapshot = nextPage.lastDocument ?: cursor
                val merged = (latestPosts + olderPosts).distinctBy { it.id }
                _state.update {
                    it.copy(
                        posts = merged,
                        isLoadingMore = false,
                        hasMorePosts = nextPage.hasMore
                    )
                }
            } catch (_: Exception) {
                _state.update { it.copy(isLoadingMore = false) }
            }
        }
    }

    fun onEvent(event: PostsEvent) {
        when (event) {
            is PostsEvent.SearchQueryChanged -> {
                _state.update { it.copy(searchQuery = event.query) }
            }

            is PostsEvent.FilterSelected -> {
                _state.update { it.copy(selectedFilter = event.filter) }
            }

            is PostsEvent.ToggleLike -> toggleLike(event.postId)

            is PostsEvent.ToggleSave -> toggleSave(event.postId)

            is PostsEvent.DeletePost -> deletePost(event.postId)

            is PostsEvent.CommentClicked -> {
                _state.update {
                    it.copy(
                        activeCommentsPostId = event.post.id,
                        commentDraft = ""
                    )
                }
                observeCommentsForPost(event.post.id)
            }

            PostsEvent.DismissCommentsSheet -> {
                commentsJob?.cancel()
                _state.update {
                    it.copy(
                        activeCommentsPostId = null,
                        commentDraft = ""
                    )
                }
            }

            is PostsEvent.CommentDraftChanged -> {
                _state.update { it.copy(commentDraft = event.text) }
            }

            PostsEvent.SubmitComment -> submitComment()

            is PostsEvent.ToggleCommentLike -> toggleCommentLike(event.postId, event.commentId)

            is PostsEvent.ShareClicked -> {
                viewModelScope.launch {
                    _effect.emit(
                        PostsEffect.SharePost(
                            authorName = event.post.authorName,
                            content = event.post.content
                        )
                    )
                }
            }

            PostsEvent.PrepareCreatePost -> {
                _state.update {
                    it.copy(
                        editingPostId = null,
                        selectedCreateType = CreatePostType.TEXT,
                        draftContent = "",
                        draftImageUris = emptyList()
                    )
                }
            }

            is PostsEvent.PrepareEditPost -> {
                val post = event.post
                val type = if (post.imageUrls.isNotEmpty() || !post.imageUrl.isNullOrBlank()) {
                    CreatePostType.IMAGE
                } else {
                    CreatePostType.TEXT
                }
                val images = post.imageUrls.ifEmpty { listOfNotNull(post.imageUrl) }
                _state.update {
                    it.copy(
                        editingPostId = post.id,
                        selectedCreateType = type,
                        draftContent = post.content,
                        draftImageUris = images
                    )
                }
            }

            is PostsEvent.PrepareReportPost -> {
                _state.update { it.copy(reportingPost = event.post) }
            }

            is PostsEvent.SubmitReport -> submitReport(event.reason, event.details)

            is PostsEvent.CreateTypeSelected -> {
                _state.update { current ->
                    val shouldClearMedia = current.selectedCreateType != event.type
                    current.copy(
                        selectedCreateType = event.type,
                        draftImageUris = if (shouldClearMedia) emptyList() else current.draftImageUris
                    )
                }
            }

            is PostsEvent.DraftChanged -> {
                _state.update { it.copy(draftContent = event.text.take(MAX_POST_CHARACTERS)) }
            }

            is PostsEvent.DraftImagesSelected -> {
                val current = _state.value.draftImageUris
                val merged = (current + event.uris).distinct()
                val limited = merged.take(MAX_IMAGES_PER_POST)
                _state.update {
                    it.copy(
                        selectedCreateType = if (limited.isNotEmpty()) CreatePostType.IMAGE else it.selectedCreateType,
                        draftImageUris = limited
                    )
                }
                if (merged.size > MAX_IMAGES_PER_POST) {
                    viewModelScope.launch {
                        _effect.emit(PostsEffect.ShowMessage(R.string.max_images_limit_msg))
                    }
                }
            }

            is PostsEvent.RemoveDraftImage -> {
                _state.update { current ->
                    val remaining = current.draftImageUris.filterNot { it == event.uri }
                    current.copy(
                        selectedCreateType = if (remaining.isEmpty()) CreatePostType.TEXT else CreatePostType.IMAGE,
                        draftImageUris = remaining
                    )
                }
            }

            PostsEvent.PublishPost -> publishNewPost()

            PostsEvent.LoadMorePosts -> loadMorePosts()

            PostsEvent.LoadMoreComments -> loadMoreComments()
        }
    }

    private fun resolveAuthorName(): String =
        firebaseAuth.currentUser?.displayName
            ?.takeIf { it.isNotBlank() }
            ?: firebaseAuth.currentUser?.email?.substringBefore('@')
            ?: "Apna Gaon Member"

    private fun toggleLike(postId: String) {
        val target = _state.value.posts.find { it.id == postId } ?: return
        val shouldLike = !target.isLiked

        _state.update { current ->
            current.copy(
                posts = current.posts.map { post ->
                    if (post.id == postId) {
                        post.copy(
                            isLiked = shouldLike,
                            likesCount = (post.likesCount + if (shouldLike) 1 else -1).coerceAtLeast(0)
                        )
                    } else post
                }
            )
        }

        viewModelScope.launch {
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                postsRepository.toggleLike(villageId, postId, shouldLike)
            } catch (_: Exception) {
            }
        }
    }

    private fun toggleSave(postId: String) {
        val target = _state.value.posts.find { it.id == postId } ?: return
        val savedNow = !target.isSaved

        _state.update { current ->
            current.copy(
                posts = current.posts.map { post ->
                    if (post.id == postId) post.copy(isSaved = savedNow) else post
                }
            )
        }

        viewModelScope.launch {
            _effect.emit(
                PostsEffect.ShowMessage(
                    if (savedNow) R.string.post_saved_msg else R.string.post_unsaved_msg
                )
            )
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                postsRepository.toggleSave(villageId, postId, savedNow)
            } catch (_: Exception) {
            }
        }
    }

    private fun deletePost(postId: String) {
        _state.update { current ->
            current.copy(posts = current.posts.filterNot { it.id == postId })
        }
        viewModelScope.launch {
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                postsRepository.deletePost(villageId, postId)
                _effect.emit(PostsEffect.ShowMessage(R.string.post_deleted_msg))
            } catch (_: Exception) {
                _effect.emit(PostsEffect.ShowMessage(R.string.post_deleted_msg))
            }
        }
    }

    private fun observeCommentsForPost(postId: String) {
        commentsJob?.cancel()
        latestComments = emptyList()
        olderComments = emptyList()
        lastCommentSnapshot = null
        _state.update { it.copy(isLoadingMoreComments = false, hasMoreComments = false) }

        commentsJob = viewModelScope.launch {
            val villageId = preferenceManager.villageId.firstOrNull()
            postsRepository.observeComments(villageId, postId).collectLatest { page ->
                latestComments = page.comments
                if (olderComments.isEmpty()) {
                    lastCommentSnapshot = page.lastDocument
                }
                val merged = (latestComments + olderComments).distinctBy { it.id }
                val hasMore = if (olderComments.isEmpty()) page.hasMore else _state.value.hasMoreComments
                _state.update { current ->
                    current.copy(
                        commentsByPostId = current.commentsByPostId + (postId to merged),
                        hasMoreComments = hasMore
                    )
                }
            }
        }
    }

    private fun loadMoreComments() {
        val current = _state.value
        val postId = current.activeCommentsPostId ?: return
        val cursor = lastCommentSnapshot ?: return
        if (current.isLoadingMoreComments || !current.hasMoreComments) return

        viewModelScope.launch {
            _state.update { it.copy(isLoadingMoreComments = true) }
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                val nextPage = postsRepository.loadMoreComments(villageId, postId, cursor)
                olderComments = (olderComments + nextPage.comments).distinctBy { it.id }
                lastCommentSnapshot = nextPage.lastDocument ?: cursor
                val merged = (latestComments + olderComments).distinctBy { it.id }
                _state.update { state ->
                    state.copy(
                        commentsByPostId = state.commentsByPostId + (postId to merged),
                        isLoadingMoreComments = false,
                        hasMoreComments = nextPage.hasMore
                    )
                }
            } catch (_: Exception) {
                _state.update { it.copy(isLoadingMoreComments = false) }
            }
        }
    }

    private fun submitComment() {
        val current = _state.value
        val postId = current.activeCommentsPostId ?: return
        val text = current.commentDraft.trim()
        if (text.isEmpty()) return

        _state.update { it.copy(commentDraft = "") }

        viewModelScope.launch {
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                postsRepository.addComment(
                    savedLocationId = villageId,
                    postId = postId,
                    authorName = resolveAuthorName(),
                    text = text
                )
            } catch (_: Exception) {
            }
        }
    }

    private fun toggleCommentLike(postId: String, commentId: String) {
        val existing = _state.value.commentsByPostId[postId] ?: return
        val target = existing.find { it.id == commentId } ?: return
        val shouldLike = !target.isLiked

        _state.update { state ->
            val updated = existing.map { comment ->
                if (comment.id == commentId) comment.copy(isLiked = shouldLike) else comment
            }
            state.copy(commentsByPostId = state.commentsByPostId + (postId to updated))
        }

        viewModelScope.launch {
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                postsRepository.toggleCommentLike(villageId, postId, commentId, shouldLike)
            } catch (_: Exception) {
            }
        }
    }

    private fun submitReport(reason: String, details: String) {
        val post = _state.value.reportingPost
        _state.update { it.copy(reportingPost = null) }
        viewModelScope.launch {
            if (post != null) {
                try {
                    val villageId = preferenceManager.villageId.firstOrNull()
                    postsRepository.reportPost(villageId, post, reason, details)
                } catch (_: Exception) {
                }
            }
            _effect.emit(PostsEffect.ReportSubmitted)
        }
    }

    private fun publishNewPost() {
        val current = _state.value
        if (!current.canPublishPost || current.isPublishing) return
        val text = current.draftContent.trim()
        val images = current.draftImageUris
        val editingId = current.editingPostId

        viewModelScope.launch {
            _state.update { it.copy(isPublishing = true) }
            try {
                val villageId = preferenceManager.villageId.firstOrNull()
                if (editingId != null) {
                    postsRepository.updatePost(
                        savedLocationId = villageId,
                        postId = editingId,
                        content = text,
                        imageUris = images
                    )
                } else {
                    postsRepository.createPost(
                        savedLocationId = villageId,
                        authorName = resolveAuthorName(),
                        content = text,
                        localImageUris = images
                    )
                }

                _state.update {
                    it.copy(
                        isPublishing = false,
                        editingPostId = null,
                        selectedCreateType = CreatePostType.TEXT,
                        draftContent = "",
                        draftImageUris = emptyList()
                    )
                }
                _effect.emit(
                    PostsEffect.ShowMessage(
                        if (editingId != null) R.string.post_updated_msg else R.string.post_published_msg
                    )
                )
                _effect.emit(PostsEffect.PostPublished)
            } catch (_: Exception) {
                _state.update { it.copy(isPublishing = false) }
            }
        }
    }

    companion object {
        const val MAX_POST_CHARACTERS = 500
        const val MAX_IMAGES_PER_POST = 5
    }
}
