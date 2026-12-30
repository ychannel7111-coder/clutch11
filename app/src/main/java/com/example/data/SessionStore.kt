package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull

private val Context.clutchDataStore by preferencesDataStore(name = "clutch11_session")

class SessionStore(private val context: Context) {
    private val keyAccessToken = stringPreferencesKey("access_token")
    private val keyRefreshToken = stringPreferencesKey("refresh_token")
    private val keyUserId = stringPreferencesKey("user_id")
    private val keyEmail = stringPreferencesKey("email")
    private val keySeenAlertIds = stringSetPreferencesKey("seen_alert_ids")
    private val keyPkceVerifier = stringPreferencesKey("pkce_code_verifier")

    suspend fun saveSession(session: AuthSession) {
        context.clutchDataStore.edit { prefs ->
            prefs[keyAccessToken] = session.accessToken
            prefs[keyRefreshToken] = session.refreshToken
            prefs[keyUserId] = session.userId
            prefs[keyEmail] = session.email
        }
    }

    suspend fun loadSession(): AuthSession? {
        val prefs = context.clutchDataStore.data.firstOrNull() ?: return null
        val access = prefs[keyAccessToken] ?: return null
        val refresh = prefs[keyRefreshToken].orEmpty()
        val uid = prefs[keyUserId] ?: return null
        val email = prefs[keyEmail].orEmpty()
        return if (access.isNotBlank() && uid.isNotBlank()) {
            AuthSession(access, refresh, uid, email)
        } else null
    }

    suspend fun loadSeenAlertIds(): Set<String> {
        val prefs = context.clutchDataStore.data.firstOrNull() ?: return emptySet()
        return prefs[keySeenAlertIds] ?: emptySet()
    }

    suspend fun saveSeenAlertIds(ids: Set<String>) {
        val capped = if (ids.size > 120) ids.toList().takeLast(120).toSet() else ids
        context.clutchDataStore.edit { prefs ->
            prefs[keySeenAlertIds] = capped
        }
    }

    suspend fun savePkceVerifier(verifier: String) {
        context.clutchDataStore.edit { prefs ->
            prefs[keyPkceVerifier] = verifier
        }
    }

    suspend fun consumePkceVerifier(): String? {
        val prefs = context.clutchDataStore.data.firstOrNull()
        val verifier = prefs?.get(keyPkceVerifier)
        if (verifier != null) {
            context.clutchDataStore.edit { it.remove(keyPkceVerifier) }
        }
        return verifier
    }

    suspend fun clearSession() {
        context.clutchDataStore.edit { prefs ->
            val seen = prefs[keySeenAlertIds]
            prefs.clear()
            if (!seen.isNullOrEmpty()) prefs[keySeenAlertIds] = seen
        }
    }
}

