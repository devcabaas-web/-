package com.example.data.session

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AuthEnvironmentMode
import com.example.domain.model.AuthSession
import com.example.security.SessionEncryptor
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import org.json.JSONObject

private val Context.mrcabaasSessionDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "mrcabaas_secure_session"
)

interface SessionStore {
    fun observeSession(): Flow<AuthSession?>
    suspend fun getSession(): AuthSession?
    suspend fun saveSession(session: AuthSession)
    suspend fun clearSession()
    fun observeDarkModeOverride(): Flow<Boolean?>
    suspend fun setDarkModeOverride(isDark: Boolean?)
}

class SessionStorage(
    private val context: Context,
    private val encryptor: SessionEncryptor
) : SessionStore {
    private val dataStore = context.mrcabaasSessionDataStore

    override fun observeSession(): Flow<AuthSession?> =
        dataStore.data.map { prefs ->
            val encrypted = prefs[KEY_ENCRYPTED_SESSION] ?: return@map null
            decodeSession(encrypted)
        }

    override suspend fun getSession(): AuthSession? {
        val prefs = dataStore.data.first()
        val encrypted = prefs[KEY_ENCRYPTED_SESSION] ?: return null
        return decodeSession(encrypted)
    }

    override suspend fun saveSession(session: AuthSession) {
        val json = JSONObject().apply {
            put("uid", session.userId)
            put("token", session.sessionToken)
            put("mode", session.authMode.name)
            put("issuedAt", session.issuedAtMillis)
        }.toString()
        val encrypted = encryptor.encrypt(json)
        dataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_SESSION] = encrypted
        }
    }

    override suspend fun clearSession() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_SESSION)
        }
    }

    override fun observeDarkModeOverride(): Flow<Boolean?> =
        dataStore.data.map { prefs ->
            when (prefs[KEY_THEME_MODE]) {
                "dark" -> true
                "light" -> false
                else -> null
            }
        }

    override suspend fun setDarkModeOverride(isDark: Boolean?) {
        dataStore.edit { prefs ->
            when (isDark) {
                true -> prefs[KEY_THEME_MODE] = "dark"
                false -> prefs[KEY_THEME_MODE] = "light"
                null -> prefs.remove(KEY_THEME_MODE)
            }
        }
    }

    private fun decodeSession(encryptedPayload: String): AuthSession? {
        val decrypted = encryptor.decrypt(encryptedPayload) ?: return null
        return try {
            val json = JSONObject(decrypted)
            val uid = json.optString("uid")
            val token = json.optString("token")
            val modeName = json.optString("mode")
            val issuedAt = json.optLong("issuedAt", 0L)
            if (uid.isBlank() || token.isBlank()) return null
            val mode = AuthEnvironmentMode.entries.firstOrNull { it.name == modeName }
                ?: AuthEnvironmentMode.LOCAL_VAULT_DEMO
            AuthSession(
                userId = uid,
                sessionToken = token,
                authMode = mode,
                issuedAtMillis = issuedAt
            )
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private val KEY_ENCRYPTED_SESSION = stringPreferencesKey("encrypted_auth_session")
        private val KEY_THEME_MODE = stringPreferencesKey("theme_override")
    }
}
