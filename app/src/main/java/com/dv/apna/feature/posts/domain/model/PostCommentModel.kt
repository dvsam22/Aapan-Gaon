package com.dv.apna.feature.posts.domain.model

data class PostCommentModel(
    val id: String,
    val authorName: String,
    val authorAvatarUrl: String? = null,
    val timeAgo: String,
    val text: String,
    val isLiked: Boolean = false
)
