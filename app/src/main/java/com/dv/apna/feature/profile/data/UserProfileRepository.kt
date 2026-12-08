package com.dv.apna.feature.profile.data

import android.content.Context
import android.net.Uri
import com.dv.apna.core.datastore.PreferenceManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.storage.FirebaseStorage
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserProfileRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val firebaseAuth: FirebaseAuth,
    private val firestore: FirebaseFirestore,
    private val firebaseStorage: FirebaseStorage,
    private val preferenceManager: PreferenceManager
) {
    companion object {
        private const val USERS_COLLECTION = "users"
        private const val AVATARS_FOLDER = "profile_avatars"
    }

    suspend fun syncProfileFromCloud() {
        val user = firebaseAuth.currentUser ?: return
        val uid = user.uid

        val authParts = user.displayName?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.split(" ", limit = 2)
            .orEmpty()

        val docSnapshot = try {
            firestore.collection(USERS_COLLECTION).document(uid).get().await()
        } catch (_: Exception) {
            null
        }

        val firstName = docSnapshot?.getString("firstName")?.takeIf { it.isNotBlank() }
            ?: authParts.getOrNull(0).orEmpty()
        val lastName = docSnapshot?.getString("lastName")?.takeIf { it.isNotBlank() }
            ?: authParts.getOrNull(1).orEmpty()
        val email = docSnapshot?.getString("email")?.takeIf { it.isNotBlank() }
            ?: user.email.orEmpty()
        val gender = docSnapshot?.getString("gender").orEmpty()
        val cloudAvatar = docSnapshot?.getString("avatarUrl")
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        val authAvatar = user.photoUrl?.toString()
            ?.takeIf { it.isNotBlank() && !it.startsWith("content://") }
        val localAvatarFile = File(context.filesDir, "profile_avatar_$uid.jpg")
        val localAvatar = localAvatarFile.takeIf { it.exists() }?.let { Uri.fromFile(it).toString() }
        val avatarUrl = cloudAvatar ?: authAvatar ?: localAvatar

        preferenceManager.saveUserProfile(
            firstName = firstName,
            lastName = lastName,
            email = email,
            gender = gender,
            avatarUri = avatarUrl
        )

        if (docSnapshot == null || !docSnapshot.exists()) {
            try {
                val payload = hashMapOf<String, Any>(
                    "uid" to uid,
                    "firstName" to firstName,
                    "lastName" to lastName,
                    "fullName" to listOf(firstName, lastName).filter { it.isNotBlank() }.joinToString(" "),
                    "email" to email,
                    "gender" to gender,
                    "avatarUrl" to (avatarUrl ?: ""),
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(USERS_COLLECTION).document(uid)
                    .set(payload, SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            }
        }
    }

    suspend fun saveProfile(
        firstName: String,
        lastName: String,
        email: String,
        gender: String,
        avatarUri: String?
    ): String? {
        val user = firebaseAuth.currentUser
        val uid = user?.uid

        val resolvedAvatarUrl = if (!avatarUri.isNullOrBlank() &&
            (avatarUri.startsWith("content://") || avatarUri.startsWith("file://"))
        ) {
            val persistentLocalUri = persistAvatarLocally(uid, avatarUri) ?: avatarUri
            if (uid != null) {
                uploadAvatarToStorage(uid, persistentLocalUri) ?: persistentLocalUri
            } else {
                persistentLocalUri
            }
        } else {
            avatarUri
        }

        preferenceManager.saveUserProfile(
            firstName = firstName,
            lastName = lastName,
            email = email,
            gender = gender,
            avatarUri = resolvedAvatarUrl
        )

        val trimmedFirst = firstName.trim()
        val trimmedLast = lastName.trim()
        val fullName = listOf(trimmedFirst, trimmedLast).filter { it.isNotBlank() }.joinToString(" ")

        if (user != null) {
            try {
                val request = userProfileChangeRequest {
                    displayName = fullName
                    if (!resolvedAvatarUrl.isNullOrBlank()) {
                        photoUri = Uri.parse(resolvedAvatarUrl)
                    }
                }
                user.updateProfile(request).await()
            } catch (_: Exception) {
            }

            try {
                val payload = hashMapOf<String, Any>(
                    "uid" to user.uid,
                    "firstName" to trimmedFirst,
                    "lastName" to trimmedLast,
                    "fullName" to fullName,
                    "email" to email.trim(),
                    "gender" to gender.trim(),
                    "avatarUrl" to (resolvedAvatarUrl ?: ""),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
                firestore.collection(USERS_COLLECTION).document(user.uid)
                    .set(payload, SetOptions.merge())
                    .await()
            } catch (_: Exception) {
            }

            syncAuthorInfoOnUserPosts(
                uid = user.uid,
                fullName = fullName,
                avatarUrl = resolvedAvatarUrl
            )
        }

        return resolvedAvatarUrl
    }

    suspend fun uploadAndSaveAvatar(uriString: String) {
        val user = firebaseAuth.currentUser
        val persistentLocalUri = persistAvatarLocally(user?.uid, uriString) ?: uriString

        if (user == null) {
            preferenceManager.saveProfileAvatar(persistentLocalUri)
            return
        }

        // Save persistent local file immediately so UI updates at once
        preferenceManager.saveProfileAvatar(persistentLocalUri)

        val uploadedUrl = uploadAvatarToStorage(user.uid, persistentLocalUri) ?: persistentLocalUri
        if (uploadedUrl != persistentLocalUri) {
            preferenceManager.saveProfileAvatar(uploadedUrl)
        }

        try {
            user.updateProfile(
                userProfileChangeRequest {
                    photoUri = Uri.parse(uploadedUrl)
                }
            ).await()
        } catch (_: Exception) {
        }

        try {
            firestore.collection(USERS_COLLECTION).document(user.uid)
                .set(
                    mapOf(
                        "avatarUrl" to uploadedUrl,
                        "updatedAt" to FieldValue.serverTimestamp()
                    ),
                    SetOptions.merge()
                )
                .await()
        } catch (_: Exception) {
        }

        syncAuthorInfoOnUserPosts(
            uid = user.uid,
            fullName = null,
            avatarUrl = uploadedUrl
        )
    }

    private suspend fun syncAuthorInfoOnUserPosts(
        uid: String,
        fullName: String?,
        avatarUrl: String?
    ) {
        val updates = buildMap<String, Any> {
            if (!fullName.isNullOrBlank()) put("authorName", fullName)
            if (!avatarUrl.isNullOrBlank()) put("authorAvatarUrl", avatarUrl)
        }
        if (updates.isEmpty()) return

        try {
            val blockId = PreferenceManager.resolveBlockId(preferenceManager.villageId.first())
            val docs = firestore.collection("blocks")
                .document(blockId)
                .collection("posts")
                .whereEqualTo("authorUid", uid)
                .get()
                .await()
            if (docs.isEmpty) return

            docs.documents.chunked(450).forEach { chunk ->
                val batch = firestore.batch()
                chunk.forEach { doc ->
                    batch.update(doc.reference, updates)
                }
                batch.commit().await()
            }
        } catch (_: Exception) {
        }
    }

    sealed interface DeleteAccountResult {
        data object Success : DeleteAccountResult
        data object RequiresRecentLogin : DeleteAccountResult
        data class Error(val message: String?) : DeleteAccountResult
    }

    suspend fun clearLocalProfile() {
        preferenceManager.clearUserProfile()
    }

    suspend fun deleteAccount(): DeleteAccountResult {
        val user = firebaseAuth.currentUser ?: return DeleteAccountResult.Error("Not signed in")
        val uid = user.uid

        return try {
            // Delete Auth account first so if re-auth is required, user data is not left half-deleted.
            // Clean up user data before deleting auth if needed; if auth delete requires recent login,
            // we haven't wiped Firestore yet. Wait: firestore rules require request.auth != null.
            // So verify/clean user-owned documents, then delete auth user.
            try {
                val userPosts = firestore.collection("posts")
                    .whereEqualTo("authorUid", uid)
                    .get()
                    .await()
                if (!userPosts.isEmpty) {
                    userPosts.documents.chunked(450).forEach { chunk ->
                        val batch = firestore.batch()
                        chunk.forEach { doc -> batch.delete(doc.reference) }
                        batch.commit().await()
                    }
                }
            } catch (_: Exception) {
            }

            try {
                firestore.collection(USERS_COLLECTION).document(uid).delete().await()
            } catch (_: Exception) {
            }

            try {
                firebaseStorage.reference
                    .child("$AVATARS_FOLDER/$uid.jpg")
                    .delete()
                    .await()
            } catch (_: Exception) {
            }

            withContext(Dispatchers.IO) {
                runCatching { File(context.filesDir, "profile_avatar_$uid.jpg").delete() }
            }

            user.delete().await()
            preferenceManager.clearUserProfile()
            runCatching { firebaseAuth.signOut() }
            DeleteAccountResult.Success
        } catch (_: FirebaseAuthRecentLoginRequiredException) {
            DeleteAccountResult.RequiresRecentLogin
        } catch (e: Exception) {
            DeleteAccountResult.Error(e.localizedMessage)
        }
    }

    private suspend fun persistAvatarLocally(uid: String?, sourceUri: String): String? {
        return withContext(Dispatchers.IO) {
            try {
                val destFile = File(context.filesDir, "profile_avatar_${uid ?: "local"}.jpg")
                val parsed = Uri.parse(sourceUri)
                if (parsed.scheme == "file" && parsed.path == destFile.absolutePath) {
                    return@withContext Uri.fromFile(destFile).toString()
                }
                context.contentResolver.openInputStream(parsed)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                } ?: return@withContext null
                Uri.fromFile(destFile).toString()
            } catch (_: Exception) {
                null
            }
        }
    }

    private suspend fun uploadAvatarToStorage(uid: String, localUri: String): String? {
        return try {
            val parsedUri = Uri.parse(localUri)
            val compressedBytes = com.dv.apna.feature.posts.data.MediaCompressor.compressImageToJpegBytes(
                context = context,
                uri = parsedUri,
                maxDim = 512,
                quality = 75
            )
            val ref = firebaseStorage.reference.child("$AVATARS_FOLDER/$uid.jpg")
            if (compressedBytes != null) {
                ref.putBytes(compressedBytes).await()
            } else {
                ref.putFile(parsedUri).await()
            }
            ref.downloadUrl.await().toString()
        } catch (_: Exception) {
            null
        }
    }
}
