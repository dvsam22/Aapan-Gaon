package com.dv.apna.feature.posts.domain.model

import androidx.annotation.DrawableRes

data class PostModel(
    val id: String,
    val authorName: String,
    val authorAvatarUrl: String? = null,
    val timeAgo: String,
    val content: String,
    @param:DrawableRes val imageRes: Int? = null,
    val imageUrl: String? = null,
    val imageUrls: List<String> = emptyList(),
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val isOwnPost: Boolean = false
)
