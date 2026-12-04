package com.dv.apna.feature.posts

import com.dv.apna.feature.posts.domain.model.PostCommentModel
import com.dv.apna.feature.posts.domain.model.PostModel
import com.dv.apna.feature.posts.presentation.state.CreatePostType
import com.dv.apna.feature.posts.presentation.state.PostFilter
import com.dv.apna.feature.posts.presentation.state.PostsState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PostsStateTest {

    private val samplePosts = listOf(
        PostModel(id = "1", authorName = "A", timeAgo = "1h", content = "Mandi wheat rates", likesCount = 10, isSaved = false, isOwnPost = true),
        PostModel(id = "2", authorName = "B", timeAgo = "2h", content = "Health camp notice", likesCount = 90, isSaved = true, isOwnPost = false),
        PostModel(id = "3", authorName = "C", timeAgo = "3h", content = "Tractor service", likesCount = 40, isSaved = false, isOwnPost = false)
    )

    @Test
    fun `popular sorts by likes descending`() {
        val state = PostsState(selectedFilter = PostFilter.POPULAR, posts = samplePosts)
        assertEquals(listOf("2", "3", "1"), state.visiblePosts.map { it.id })
    }

    @Test
    fun `myPosts and saved filters narrow down posts`() {
        val myPosts = PostsState(selectedFilter = PostFilter.MY_POSTS, posts = samplePosts)
        assertEquals(listOf("1"), myPosts.visiblePosts.map { it.id })

        val saved = PostsState(selectedFilter = PostFilter.SAVED, posts = samplePosts)
        assertEquals(listOf("2"), saved.visiblePosts.map { it.id })
    }

    @Test
    fun `searchQuery filters matching content case-insensitively`() {
        val state = PostsState(searchQuery = "mandi", posts = samplePosts)
        assertEquals(listOf("1"), state.visiblePosts.map { it.id })
    }

    @Test
    fun `activeComments returns comments for active post or empty when null`() {
        val comment = PostCommentModel(
            id = "c1",
            authorName = "User-1",
            timeAgo = "1hr ago",
            text = "Sample comment"
        )
        val openState = PostsState(
            posts = samplePosts,
            activeCommentsPostId = "1",
            commentsByPostId = mapOf("1" to listOf(comment))
        )
        assertEquals(listOf(comment), openState.activeComments)

        val closedState = openState.copy(activeCommentsPostId = null)
        assertEquals(emptyList<PostCommentModel>(), closedState.activeComments)
    }

    @Test
    fun `canPublishPost checks text and media based on selectedCreateType`() {
        assertFalse(PostsState(selectedCreateType = CreatePostType.TEXT, draftContent = "   ").canPublishPost)
        assertTrue(PostsState(selectedCreateType = CreatePostType.TEXT, draftContent = "Mandi update").canPublishPost)

        assertFalse(PostsState(selectedCreateType = CreatePostType.IMAGE).canPublishPost)
        assertTrue(
            PostsState(
                selectedCreateType = CreatePostType.IMAGE,
                draftImageUris = listOf("content://media/picker/1")
            ).canPublishPost
        )
    }
}
