package com.dv.apna.feature.posts.presentation.effect

import androidx.annotation.StringRes

sealed interface PostsEffect {
    data class SharePost(val authorName: String, val content: String) : PostsEffect
    data object PostPublished : PostsEffect
    data object ReportSubmitted : PostsEffect
    data class ShowMessage(
        @param:StringRes val messageRes: Int,
        val arg: Int? = null
    ) : PostsEffect
}
