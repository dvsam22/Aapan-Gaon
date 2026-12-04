package com.dv.apna.core.datastore

import android.content.Context
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore by preferencesDataStore(name = "settings")

data class StoredUserProfile(
    val firstName: String = "",
    val lastName: String = "",
    val email: String = "",
    val gender: String = "",
    val avatarUri: String? = null
) {
    val fullName: String
        get() = listOf(firstName.trim(), lastName.trim())
            .filter { it.isNotEmpty() }
            .joinToString(" ")
}

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val DEFAULT_BLOCK_ID = "block_paniyara"

        fun resolveBlockId(savedId: String?): String {
            return if (!savedId.isNullOrBlank() && savedId.startsWith("block_")) {
                savedId
            } else {
                DEFAULT_BLOCK_ID
            }
        }

        fun defaultBlockName(@Suppress("UNUSED_PARAMETER") languageCode: String?): String = "Paniyara Block"

        private val VILLAGE_ID = stringPreferencesKey("village_id")
        private val VILLAGE_NAME = stringPreferencesKey("village_name")
        private val VILLAGE_LAT = doublePreferencesKey("village_lat")
        private val VILLAGE_LNG = doublePreferencesKey("village_lng")
        private val LANGUAGE_CODE = stringPreferencesKey("language_code")
        private val PROFILE_FIRST_NAME = stringPreferencesKey("profile_first_name")
        private val PROFILE_LAST_NAME = stringPreferencesKey("profile_last_name")
        private val PROFILE_EMAIL = stringPreferencesKey("profile_email")
        private val PROFILE_GENDER = stringPreferencesKey("profile_gender")
        private val PROFILE_AVATAR_URI = stringPreferencesKey("profile_avatar_uri")
    }

    suspend fun saveVillage(id: String, name: String, lat: Double = 0.0, lng: Double = 0.0) {
        context.dataStore.edit { preferences ->
            preferences[VILLAGE_ID] = id
            preferences[VILLAGE_NAME] = name
            preferences[VILLAGE_LAT] = lat
            preferences[VILLAGE_LNG] = lng
        }
    }

    val villageId: Flow<String?> = context.dataStore.data.map { preferences ->
        resolveBlockId(preferences[VILLAGE_ID])
    }

    val villageName: Flow<String?> = context.dataStore.data.map { preferences ->
        preferences[VILLAGE_NAME]
    }

    val villageLat: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[VILLAGE_LAT] ?: 0.0
    }

    val villageLng: Flow<Double> = context.dataStore.data.map { preferences ->
        preferences[VILLAGE_LNG] ?: 0.0
    }

    suspend fun saveLanguage(code: String) {
        context.dataStore.edit { preferences ->
            preferences[LANGUAGE_CODE] = code
        }
    }

    val languageCode: Flow<String?> = context.dataStore.data.map { "en" }

    val userProfile: Flow<StoredUserProfile> = context.dataStore.data.map { preferences ->
        StoredUserProfile(
            firstName = preferences[PROFILE_FIRST_NAME].orEmpty(),
            lastName = preferences[PROFILE_LAST_NAME].orEmpty(),
            email = preferences[PROFILE_EMAIL].orEmpty(),
            gender = preferences[PROFILE_GENDER].orEmpty(),
            avatarUri = preferences[PROFILE_AVATAR_URI]
        )
    }

    suspend fun saveUserProfile(
        firstName: String,
        lastName: String,
        email: String,
        gender: String,
        avatarUri: String?
    ) {
        context.dataStore.edit { preferences ->
            preferences[PROFILE_FIRST_NAME] = firstName.trim()
            preferences[PROFILE_LAST_NAME] = lastName.trim()
            preferences[PROFILE_EMAIL] = email.trim()
            preferences[PROFILE_GENDER] = gender.trim()
            if (avatarUri.isNullOrBlank()) {
                preferences.remove(PROFILE_AVATAR_URI)
            } else {
                preferences[PROFILE_AVATAR_URI] = avatarUri
            }
        }
    }

    suspend fun saveProfileAvatar(avatarUri: String) {
        context.dataStore.edit { preferences ->
            preferences[PROFILE_AVATAR_URI] = avatarUri
        }
    }

    suspend fun clearUserProfile() {
        context.dataStore.edit { preferences ->
            preferences.remove(PROFILE_FIRST_NAME)
            preferences.remove(PROFILE_LAST_NAME)
            preferences.remove(PROFILE_EMAIL)
            preferences.remove(PROFILE_GENDER)
            preferences.remove(PROFILE_AVATAR_URI)
        }
    }
}
