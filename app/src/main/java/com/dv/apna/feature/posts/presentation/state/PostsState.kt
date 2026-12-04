package com.dv.apna.feature.posts.presentation.state

import com.dv.apna.feature.posts.domain.model.PostCommentModel
import com.dv.apna.feature.posts.domain.model.PostModel

enum class PostFilter {
    LATEST,
    POPULAR,
    MY_POSTS,
    SAVED
}

enum class CreatePostType {
    TEXT,
    IMAGE
}

data class PostsState(
    val searchQuery: String = "",
    val selectedFilter: PostFilter = PostFilter.LATEST,
    val isLoading: Boolean = true,
    val isLoadingMore: Boolean = false,
    val hasMorePosts: Boolean = false,
    val isPublishing: Boolean = false,
    val posts: List<PostModel> = emptyList(),
    val selectedCreateType: CreatePostType = CreatePostType.TEXT,
    val draftContent: String = "",
    val draftImageUris: List<String> = emptyList(),
    val editingPostId: String? = null,
    val reportingPost: PostModel? = null,
    val activeCommentsPostId: String? = null,
    val isLoadingMoreComments: Boolean = false,
    val hasMoreComments: Boolean = false,
    val commentsByPostId: Map<String, List<PostCommentModel>> = emptyMap(),
    val commentDraft: String = ""
) {
    val activeComments: List<PostCommentModel>
        get() = activeCommentsPostId?.let { commentsByPostId[it] }.orEmpty()

    val canPublishPost: Boolean
        get() = when (selectedCreateType) {
            CreatePostType.TEXT -> draftContent.trim().isNotEmpty()
            CreatePostType.IMAGE -> draftImageUris.isNotEmpty() || draftContent.trim().isNotEmpty()
        }
    val visiblePosts: List<PostModel>
        get() {
            val baseList = when (selectedFilter) {
                PostFilter.LATEST -> posts
                PostFilter.POPULAR -> posts.sortedByDescending { it.likesCount }
                PostFilter.MY_POSTS -> posts.filter { it.isOwnPost }
                PostFilter.SAVED -> posts.filter { it.isSaved }
            }
            val q = searchQuery.trim()
            return if (q.isEmpty()) {
                baseList
            } else {
                baseList.filter {
                    it.content.contains(q, ignoreCase = true) ||
                        it.authorName.contains(q, ignoreCase = true)
                }
            }
        }
}
