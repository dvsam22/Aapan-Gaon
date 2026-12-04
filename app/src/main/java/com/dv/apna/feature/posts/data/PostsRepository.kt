package com.dv.apna.feature.posts.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.text.format.DateUtils
import android.util.Base64
import com.dv.apna.core.datastore.PreferenceManager
import com.dv.apna.feature.posts.domain.model.PostCommentModel
import com.dv.apna.feature.posts.domain.model.PostModel
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

data class PostPageResult(
    val posts: List<PostModel>,
    val lastDocument: DocumentSnapshot?,
    val hasMore: Boolean
)

data class CommentPageResult(
    val comments: List<PostCommentModel>,
    val lastDocument: DocumentSnapshot?,
    val hasMore: Boolean
)

@Singleton
class PostsRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage,
    private val firebaseAuth: FirebaseAuth
) {
    companion object {
        private const val BLOCKS_COLLECTION = "blocks"
        private const val POSTS_SUBCOLLECTION = "posts"
        private const val COMMENTS_SUBCOLLECTION = "comments"
        private const val POST_REPORTS_COLLECTION = "post_reports"
    }

    private fun postsCollection(savedLocationId: String?) =
        firestore.collection(BLOCKS_COLLECTION)
            .document(PreferenceManager.resolveBlockId(savedLocationId))
            .collection(POSTS_SUBCOLLECTION)

    fun observePosts(savedLocationId: String?, pageSize: Long = 15L): Flow<PostPageResult> = callbackFlow {
        val colRef = postsCollection(savedLocationId)
        val registration = colRef
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    return@addSnapshotListener
                }
                val currentUid = firebaseAuth.currentUser?.uid
                val posts = snapshot.documents.mapNotNull { doc -> doc.toPostModel(currentUid) }
                trySend(
                    PostPageResult(
                        posts = posts,
                        lastDocument = snapshot.documents.lastOrNull(),
                        hasMore = snapshot.documents.size.toLong() >= pageSize
                    )
                )
            }

        awaitClose { registration.remove() }
    }

    suspend fun loadMorePosts(
        savedLocationId: String?,
        lastDocument: DocumentSnapshot,
        pageSize: Long = 15L
    ): PostPageResult {
        val snapshot = postsCollection(savedLocationId)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .startAfter(lastDocument)
            .limit(pageSize)
            .get()
            .await()
        val currentUid = firebaseAuth.currentUser?.uid
        val posts = snapshot.documents.mapNotNull { doc -> doc.toPostModel(currentUid) }
        return PostPageResult(
            posts = posts,
            lastDocument = snapshot.documents.lastOrNull(),
            hasMore = snapshot.documents.size.toLong() >= pageSize
        )
    }

    private fun DocumentSnapshot.toPostModel(currentUid: String?): PostModel? {
        if (getBoolean("isReel") == true) return null
        val content = getString("content").orEmpty()
        val authorUid = getString("authorUid").orEmpty()
        val isOwnPost = currentUid != null && authorUid == currentUid
        val currentUserName = if (isOwnPost) {
            firebaseAuth.currentUser?.displayName?.trim()?.takeIf { it.isNotBlank() }
        } else null
        val authorName = currentUserName ?: getString("authorName").orEmpty().ifBlank { "Apna Gaon Member" }
        val storedAuthorAvatar = getString("authorAvatarUrl")
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        val currentUserAvatar = if (isOwnPost) {
            firebaseAuth.currentUser?.photoUrl?.toString()
                ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        } else null
        val authorAvatarUrl = currentUserAvatar ?: storedAuthorAvatar
        val imageUrl = getString("imageUrl")?.takeIf { it.isNotBlank() }
        @Suppress("UNCHECKED_CAST")
        val imageUrls = (get("imageUrls") as? List<String>).orEmpty()
        @Suppress("UNCHECKED_CAST")
        val likedBy = (get("likedBy") as? List<String>).orEmpty()
        @Suppress("UNCHECKED_CAST")
        val savedBy = (get("savedBy") as? List<String>).orEmpty()
        val commentsCount = (get("commentsCount") as? Number)?.toInt() ?: 0
        val createdAtMs = extractTimeMillis(get("createdAt"))

        return PostModel(
            id = id,
            authorName = authorName,
            authorAvatarUrl = authorAvatarUrl,
            timeAgo = formatTimeAgo(createdAtMs),
            content = content,
            imageUrl = imageUrl ?: imageUrls.firstOrNull(),
            imageUrls = imageUrls,
            likesCount = likedBy.size,
            commentsCount = commentsCount,
            isLiked = currentUid != null && likedBy.contains(currentUid),
            isSaved = currentUid != null && savedBy.contains(currentUid),
            isOwnPost = isOwnPost
        )
    }

    fun observeComments(
        savedLocationId: String?,
        postId: String,
        pageSize: Long = 15L
    ): Flow<CommentPageResult> = callbackFlow {
        val registration = postsCollection(savedLocationId)
            .document(postId)
            .collection(COMMENTS_SUBCOLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(pageSize)
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) {
                    return@addSnapshotListener
                }
                val currentUid = firebaseAuth.currentUser?.uid
                val comments = snapshot.documents.map { doc -> doc.toCommentModel(currentUid) }
                trySend(
                    CommentPageResult(
                        comments = comments,
                        lastDocument = snapshot.documents.lastOrNull(),
                        hasMore = snapshot.documents.size.toLong() >= pageSize
                    )
                )
            }

        awaitClose { registration.remove() }
    }

    suspend fun loadMoreComments(
        savedLocationId: String?,
        postId: String,
        lastDocument: DocumentSnapshot,
        pageSize: Long = 15L
    ): CommentPageResult {
        val snapshot = postsCollection(savedLocationId)
            .document(postId)
            .collection(COMMENTS_SUBCOLLECTION)
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .startAfter(lastDocument)
            .limit(pageSize)
            .get()
            .await()
        val currentUid = firebaseAuth.currentUser?.uid
        val comments = snapshot.documents.map { doc -> doc.toCommentModel(currentUid) }
        return CommentPageResult(
            comments = comments,
            lastDocument = snapshot.documents.lastOrNull(),
            hasMore = snapshot.documents.size.toLong() >= pageSize
        )
    }

    private fun DocumentSnapshot.toCommentModel(currentUid: String?): PostCommentModel {
        @Suppress("UNCHECKED_CAST")
        val likedBy = (get("likedBy") as? List<String>).orEmpty()
        val authorUid = getString("authorUid").orEmpty()
        val isOwnComment = currentUid != null && authorUid == currentUid
        val ownName = if (isOwnComment) {
            firebaseAuth.currentUser?.displayName?.trim()?.takeIf { it.isNotBlank() }
        } else null
        val storedAvatar = getString("authorAvatarUrl")
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        val ownAvatar = if (isOwnComment) {
            firebaseAuth.currentUser?.photoUrl?.toString()
                ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        } else null
        return PostCommentModel(
            id = id,
            authorName = ownName ?: getString("authorName").orEmpty().ifBlank { "Apna Gaon Member" },
            authorAvatarUrl = ownAvatar ?: storedAvatar,
            timeAgo = formatTimeAgo(extractTimeMillis(get("createdAt"))),
            text = getString("text").orEmpty(),
            isLiked = currentUid != null && likedBy.contains(currentUid)
        )
    }

    suspend fun createPost(
        savedLocationId: String?,
        authorName: String,
        content: String,
        localImageUris: List<String>
    ) {
        val blockId = PreferenceManager.resolveBlockId(savedLocationId)
        val docRef = postsCollection(blockId).document()
        val postId = docRef.id
        val uid = firebaseAuth.currentUser?.uid.orEmpty()

        val uploadedImages = localImageUris.mapIndexed { idx, uri ->
            uploadMediaIfLocal(blockId, postId, "img_$idx.jpg", uri)
        }

        val authorAvatarUrl = firebaseAuth.currentUser?.photoUrl?.toString()
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
            .orEmpty()

        val payload = hashMapOf<String, Any?>(
            "id" to postId,
            "authorUid" to uid,
            "authorName" to authorName,
            "authorAvatarUrl" to authorAvatarUrl,
            "content" to content,
            "imageUrl" to uploadedImages.firstOrNull(),
            "imageUrls" to uploadedImages,
            "likedBy" to emptyList<String>(),
            "savedBy" to emptyList<String>(),
            "commentsCount" to 0,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        docRef.set(payload).await()
    }

    suspend fun updatePost(
        savedLocationId: String?,
        postId: String,
        content: String,
        imageUris: List<String>
    ) {
        val blockId = PreferenceManager.resolveBlockId(savedLocationId)
        val uploadedImages = imageUris.mapIndexed { idx, uri ->
            uploadMediaIfLocal(blockId, postId, "img_${System.currentTimeMillis()}_$idx.jpg", uri)
        }

        val updates = hashMapOf<String, Any?>(
            "content" to content,
            "imageUrl" to uploadedImages.firstOrNull(),
            "imageUrls" to uploadedImages,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        postsCollection(blockId).document(postId)
            .set(updates, SetOptions.merge())
            .await()
    }

    suspend fun deletePost(savedLocationId: String?, postId: String) {
        postsCollection(savedLocationId).document(postId).delete().await()
    }

    suspend fun toggleLike(savedLocationId: String?, postId: String, shouldLike: Boolean) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        val op = if (shouldLike) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        postsCollection(savedLocationId).document(postId).update("likedBy", op).await()
    }

    suspend fun toggleSave(savedLocationId: String?, postId: String, shouldSave: Boolean) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        val op = if (shouldSave) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        postsCollection(savedLocationId).document(postId).update("savedBy", op).await()
    }

    suspend fun addComment(
        savedLocationId: String?,
        postId: String,
        authorName: String,
        text: String
    ) {
        val uid = firebaseAuth.currentUser?.uid.orEmpty()
        val postRef = postsCollection(savedLocationId).document(postId)
        val commentRef = postRef.collection(COMMENTS_SUBCOLLECTION).document()
        val authorAvatarUrl = firebaseAuth.currentUser?.photoUrl?.toString()
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
            .orEmpty()
        val payload = hashMapOf<String, Any>(
            "id" to commentRef.id,
            "authorUid" to uid,
            "authorName" to authorName,
            "authorAvatarUrl" to authorAvatarUrl,
            "text" to text,
            "likedBy" to emptyList<String>(),
            "createdAt" to FieldValue.serverTimestamp()
        )
        commentRef.set(payload).await()
        postRef.update("commentsCount", FieldValue.increment(1)).await()
    }

    suspend fun toggleCommentLike(
        savedLocationId: String?,
        postId: String,
        commentId: String,
        shouldLike: Boolean
    ) {
        val uid = firebaseAuth.currentUser?.uid ?: return
        val op = if (shouldLike) FieldValue.arrayUnion(uid) else FieldValue.arrayRemove(uid)
        postsCollection(savedLocationId)
            .document(postId)
            .collection(COMMENTS_SUBCOLLECTION)
            .document(commentId)
            .update("likedBy", op)
            .await()
    }

    suspend fun reportPost(
        savedLocationId: String?,
        post: PostModel,
        reason: String,
        details: String
    ) {
        val uid = firebaseAuth.currentUser?.uid.orEmpty()
        val blockId = PreferenceManager.resolveBlockId(savedLocationId)
        val payload = hashMapOf<String, Any>(
            "postId" to post.id,
            "blockId" to blockId,
            "postAuthorName" to post.authorName,
            "postContent" to post.content,
            "reporterUid" to uid,
            "reason" to reason,
            "details" to details,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp()
        )
        firestore.collection(POST_REPORTS_COLLECTION).add(payload).await()
    }

    private suspend fun uploadMediaIfLocal(
        blockId: String,
        postId: String,
        fileName: String,
        uriString: String
    ): String {
        if (uriString.startsWith("http://") ||
            uriString.startsWith("https://") ||
            uriString.startsWith("data:")
        ) {
            return uriString
        }

        val parsedUri = Uri.parse(uriString)

        // Image: always compress before uploading to server
        val compressedBytes = MediaCompressor.compressImageToJpegBytes(
            context = context,
            uri = parsedUri,
            maxDim = 1080,
            quality = 72
        )

        val storageUrl = try {
            val bytesToUpload = compressedBytes ?: withContext(Dispatchers.IO) {
                context.contentResolver.openInputStream(parsedUri)?.use { it.readBytes() }
            }
            if (bytesToUpload != null) {
                val ref = firebaseStorage.reference.child("posts/$blockId/$postId/${UUID.randomUUID()}_$fileName")
                ref.putBytes(bytesToUpload).await()
                ref.downloadUrl.await().toString()
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }

        if (!storageUrl.isNullOrBlank()) return storageUrl

        val compactBytes = MediaCompressor.compressImageToJpegBytes(
            context = context,
            uri = parsedUri,
            maxDim = 800,
            quality = 60
        ) ?: compressedBytes
        if (compactBytes != null) {
            return "data:image/jpeg;base64," + Base64.encodeToString(compactBytes, Base64.NO_WRAP)
        }

        return persistMediaLocally(postId, fileName, parsedUri) ?: uriString
    }

    private suspend fun encodeCompressedImageDataUri(uri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: return@withContext null
                val original = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size)
                    ?: return@withContext null
                val maxDim = 900
                val scale = minOf(1f, maxDim.toFloat() / maxOf(original.width, original.height))
                val targetWidth = (original.width * scale).toInt().coerceAtLeast(1)
                val targetHeight = (original.height * scale).toInt().coerceAtLeast(1)
                val scaled = if (scale < 1f) {
                    Bitmap.createScaledBitmap(original, targetWidth, targetHeight, true)
                } else {
                    original
                }

                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, 65, out)
                if (scaled !== original) scaled.recycle()
                original.recycle()

                val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                "data:image/jpeg;base64,$encoded"
            } catch (_: Exception) {
                null
            }
        }
    }

    private suspend fun persistMediaLocally(postId: String, fileName: String, uri: Uri): String? {
        return withContext(Dispatchers.IO) {
            try {
                val destFile = File(context.filesDir, "post_${postId}_$fileName")
                context.contentResolver.openInputStream(uri)?.use { input ->
                    destFile.outputStream().use { output -> input.copyTo(output) }
                } ?: return@withContext null
                Uri.fromFile(destFile).toString()
            } catch (_: Exception) {
                null
            }
        }
    }

    private fun extractTimeMillis(raw: Any?): Long? {
        return when (raw) {
            is Timestamp -> raw.toDate().time
            is Number -> raw.toLong()
            is String -> raw.toLongOrNull()
            else -> null
        }
    }

    private fun formatTimeAgo(timeMs: Long?): String {
        if (timeMs == null || timeMs <= 0L) return "Just now"
        val now = System.currentTimeMillis()
        if (now - timeMs < DateUtils.MINUTE_IN_MILLIS) return "Just now"
        return DateUtils.getRelativeTimeSpanString(
            timeMs,
            now,
            DateUtils.MINUTE_IN_MILLIS,
            DateUtils.FORMAT_ABBREV_RELATIVE
        ).toString()
    }
}
