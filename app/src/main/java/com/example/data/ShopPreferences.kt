package com.example.data

import android.content.Context
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.i18n.AppLanguage
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import java.util.UUID

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "shop_settings")

data class FirebaseWebConfig(
    val apiKey: String,
    val projectId: String,
    val authDomain: String = "",
    val storageBucket: String = "",
    val messagingSenderId: String = "",
    val appId: String = "",
) {
    val isValid: Boolean get() = apiKey.isNotBlank() && projectId.isNotBlank()

    companion object {
        fun parseJson(raw: String): FirebaseWebConfig? {
            if (raw.isBlank()) return null
            return try {
                // Support users pasting either pure JSON or a JS snippet containing { ... }
                val trimmed = raw.trim()
                val start = trimmed.indexOf('{')
                val end = trimmed.lastIndexOf('}')
                if (start < 0 || end <= start) return null
                var jsonCandidate = trimmed.substring(start, end + 1)
                // Gently quote unquoted JS object keys like apiKey: "..."
                jsonCandidate = jsonCandidate.replace(
                    Regex("""([{,\s])([a-zA-Z_][a-zA-Z0-9_]*)\s*:"""),
                    """$1"$2":"""
                ).replace("'", "\"")
                val obj = JSONObject(jsonCandidate)
                val apiKey = obj.optString("apiKey", "").trim()
                val projectId = obj.optString("projectId", "").trim()
                if (apiKey.isEmpty() || projectId.isEmpty()) return null
                FirebaseWebConfig(
                    apiKey = apiKey,
                    projectId = projectId,
                    authDomain = obj.optString("authDomain", "").trim(),
                    storageBucket = obj.optString("storageBucket", "").trim(),
                    messagingSenderId = obj.optString("messagingSenderId", "").trim(),
                    appId = obj.optString("appId", "").trim(),
                )
            } catch (_: Exception) {
                null
            }
        }
    }
}

data class ShopPrefsState(
    val language: AppLanguage = AppLanguage.BN,
    val isUnlocked: Boolean = false,
    val userName: String = "",
    val passwordHash: String = ShopPreferences.DEFAULT_PASSWORD_HASH,
    val passwordUpdatedAt: Long = 0L,
    val firebaseConfigJson: String = ShopPreferences.DEFAULT_FIREBASE_CONFIG_JSON,
    val cloudSyncDisabled: Boolean = false,
    val cloudinaryCloudName: String = "",
    val cloudinaryUploadPreset: String = "",
    val lastSyncTimestamp: Long = 0L,
    val lockedByRemoteChange: Boolean = false,
    val deviceId: String = "",
) {
    val firebaseConfig: FirebaseWebConfig?
        get() = if (cloudSyncDisabled) null else FirebaseWebConfig.parseJson(firebaseConfigJson)
    val isCloudConfigured: Boolean
        get() = !cloudSyncDisabled && firebaseConfig?.isValid == true
}

class ShopPreferences(private val context: Context) {

    companion object {
        // SHA-256 hash of initial default shop password; never displayed or hinted in UI
        val DEFAULT_PASSWORD_HASH: String = FormatUtils.sha256("01930563788")

        // Built-in default Firebase Web Config so Firestore cloud sync works out of the box
        const val DEFAULT_FIREBASE_CONFIG_JSON: String = """{
  "apiKey": "AIzaSyCkCqdV1nPyqjLFo4yzSJhyUm-k7NljxA8",
  "authDomain": "al-ehasan-bastra-bitan.firebaseapp.com",
  "projectId": "al-ehasan-bastra-bitan",
  "storageBucket": "al-ehasan-bastra-bitan.firebasestorage.app",
  "messagingSenderId": "421761746775",
  "appId": "1:421761746775:web:3e3d205b3f3405e7966012"
}"""

        private val KEY_LANGUAGE = stringPreferencesKey("language")
        private val KEY_IS_UNLOCKED = booleanPreferencesKey("is_unlocked")
        private val KEY_USER_NAME = stringPreferencesKey("user_name")
        private val KEY_PASSWORD_HASH = stringPreferencesKey("password_hash")
        private val KEY_PASSWORD_UPDATED_AT = longPreferencesKey("password_updated_at")
        private val KEY_FIREBASE_CONFIG = stringPreferencesKey("firebase_config_json")
        private val KEY_CLOUD_SYNC_DISABLED = booleanPreferencesKey("cloud_sync_disabled")
        private val KEY_CLOUDINARY_NAME = stringPreferencesKey("cloudinary_cloud_name")
        private val KEY_CLOUDINARY_PRESET = stringPreferencesKey("cloudinary_upload_preset")
        private val KEY_LAST_SYNC = longPreferencesKey("last_sync_ts")
        private val KEY_LOCKED_REMOTE = booleanPreferencesKey("locked_by_remote_change")
        private val KEY_DEVICE_ID = stringPreferencesKey("device_id")

        fun getDeviceModelName(): String {
            val manufacturer = Build.MANUFACTURER.orEmpty().trim()
            val model = Build.MODEL.orEmpty().trim()
            if (manufacturer.isEmpty() && model.isEmpty()) return "Android Device"
            if (manufacturer.isEmpty()) return model
            val prettyMfg = manufacturer.replaceFirstChar { it.uppercaseChar() }
            return if (model.lowercase().startsWith(manufacturer.lowercase())) {
                model.replaceFirstChar { it.uppercaseChar() }
            } else {
                "$prettyMfg $model"
            }
        }
    }

    val state: Flow<ShopPrefsState> = context.dataStore.data.map { prefs ->
        val storedConfig = prefs[KEY_FIREBASE_CONFIG].orEmpty().trim()
        val effectiveConfig = storedConfig.ifBlank { DEFAULT_FIREBASE_CONFIG_JSON }
        ShopPrefsState(
            language = AppLanguage.fromCode(prefs[KEY_LANGUAGE]),
            isUnlocked = prefs[KEY_IS_UNLOCKED] ?: false,
            userName = prefs[KEY_USER_NAME] ?: "",
            passwordHash = prefs[KEY_PASSWORD_HASH] ?: DEFAULT_PASSWORD_HASH,
            passwordUpdatedAt = prefs[KEY_PASSWORD_UPDATED_AT] ?: 0L,
            firebaseConfigJson = effectiveConfig,
            cloudSyncDisabled = prefs[KEY_CLOUD_SYNC_DISABLED] ?: false,
            cloudinaryCloudName = prefs[KEY_CLOUDINARY_NAME] ?: "",
            cloudinaryUploadPreset = prefs[KEY_CLOUDINARY_PRESET] ?: "",
            lastSyncTimestamp = prefs[KEY_LAST_SYNC] ?: 0L,
            lockedByRemoteChange = prefs[KEY_LOCKED_REMOTE] ?: false,
            deviceId = prefs[KEY_DEVICE_ID] ?: "",
        )
    }

    suspend fun getOrCreateDeviceId(): String {
        var resolved = ""
        context.dataStore.edit { prefs ->
            val existing = prefs[KEY_DEVICE_ID].orEmpty()
            if (existing.isNotBlank()) {
                resolved = existing
            } else {
                val created = UUID.randomUUID().toString()
                prefs[KEY_DEVICE_ID] = created
                resolved = created
            }
        }
        return resolved
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { it[KEY_LANGUAGE] = language.code }
    }

    suspend fun unlockSession(userName: String) {
        context.dataStore.edit {
            it[KEY_USER_NAME] = userName.trim()
            it[KEY_IS_UNLOCKED] = true
            it[KEY_LOCKED_REMOTE] = false
        }
    }

    suspend fun lockSession(fromRemotePasswordChange: Boolean = false) {
        context.dataStore.edit {
            it[KEY_IS_UNLOCKED] = false
            it[KEY_LOCKED_REMOTE] = fromRemotePasswordChange
        }
    }

    suspend fun updateUserName(userName: String) {
        context.dataStore.edit { it[KEY_USER_NAME] = userName.trim() }
    }

    suspend fun updatePasswordHash(hash: String, updatedAt: Long = System.currentTimeMillis()) {
        context.dataStore.edit {
            it[KEY_PASSWORD_HASH] = hash
            it[KEY_PASSWORD_UPDATED_AT] = updatedAt
        }
    }

    suspend fun updateFirebaseConfigJson(json: String) {
        context.dataStore.edit {
            if (json.isBlank()) {
                it[KEY_CLOUD_SYNC_DISABLED] = true
                it[KEY_LAST_SYNC] = 0L
            } else {
                it[KEY_FIREBASE_CONFIG] = json.trim()
                it[KEY_CLOUD_SYNC_DISABLED] = false
            }
        }
    }

    suspend fun updateCloudinarySettings(cloudName: String, preset: String) {
        context.dataStore.edit {
            it[KEY_CLOUDINARY_NAME] = cloudName.trim()
            it[KEY_CLOUDINARY_PRESET] = preset.trim()
        }
    }

    suspend fun updateLastSyncTimestamp(ts: Long) {
        context.dataStore.edit { it[KEY_LAST_SYNC] = ts }
    }
}
