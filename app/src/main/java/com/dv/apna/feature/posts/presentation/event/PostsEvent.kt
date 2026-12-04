package com.dv.apna.feature.posts.presentation.event

import com.dv.apna.feature.posts.domain.model.PostModel
import com.dv.apna.feature.posts.presentation.state.CreatePostType
import com.dv.apna.feature.posts.presentation.state.PostFilter

sealed interface PostsEvent {
    data class SearchQueryChanged(val query: String) : PostsEvent
    data class FilterSelected(val filter: PostFilter) : PostsEvent
    data class ToggleLike(val postId: String) : PostsEvent
    data class ToggleSave(val postId: String) : PostsEvent
    data class DeletePost(val postId: String) : PostsEvent
    data class CommentClicked(val post: PostModel) : PostsEvent
    data object DismissCommentsSheet : PostsEvent
    data class CommentDraftChanged(val text: String) : PostsEvent
    data object SubmitComment : PostsEvent
    data class ToggleCommentLike(val postId: String, val commentId: String) : PostsEvent
    data class ShareClicked(val post: PostModel) : PostsEvent
    data object PrepareCreatePost : PostsEvent
    data class PrepareEditPost(val post: PostModel) : PostsEvent
    data class PrepareReportPost(val post: PostModel) : PostsEvent
    data class SubmitReport(val reason: String, val details: String) : PostsEvent
    data class CreateTypeSelected(val type: CreatePostType) : PostsEvent
    data class DraftChanged(val text: String) : PostsEvent
    data class DraftImagesSelected(val uris: List<String>) : PostsEvent
    data class RemoveDraftImage(val uri: String) : PostsEvent
    data object PublishPost : PostsEvent
    data object LoadMorePosts : PostsEvent
    data object LoadMoreComments : PostsEvent
}
