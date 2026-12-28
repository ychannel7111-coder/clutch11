package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.firstOrNull

private val Context.clutchDataStore by preferencesDataStore(name = "clutch11_session")

class SessionStore(private val context: Context) {
    private val keyAccessToken = stringPreferencesKey("access_token")
    private val keyRefreshToken = stringPreferencesKey("refresh_token")
    private val keyUserId = stringPreferencesKey("user_id")
    private val keyEmail = stringPreferencesKey("email")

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

    suspend fun clearSession() {
        context.clutchDataStore.edit { it.clear() }
    }
}
