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
    private val keyPlayerCity = stringPreferencesKey("player_city")
    private val keyCheckInStreak = stringPreferencesKey("checkin_streak_meta")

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

    suspend fun loadPlayerCity(): String {
        val prefs = context.clutchDataStore.data.firstOrNull() ?: return ""
        return prefs[keyPlayerCity].orEmpty()
    }

    suspend fun savePlayerCity(city: String) {
        context.clutchDataStore.edit { prefs ->
            prefs[keyPlayerCity] = city.trim().take(24)
        }
    }

    suspend fun loadCheckInStreak(): Pair<String, Int> {
        val prefs = context.clutchDataStore.data.firstOrNull() ?: return "" to 0
        val raw = prefs[keyCheckInStreak].orEmpty()
        val parts = raw.split("|")
        return if (parts.size == 2) parts[0] to (parts[1].toIntOrNull() ?: 0) else "" to 0
    }

    suspend fun saveCheckInStreak(dateIst: String, count: Int) {
        context.clutchDataStore.edit { prefs ->
            prefs[keyCheckInStreak] = "$dateIst|$count"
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
            val city = prefs[keyPlayerCity]
            prefs.clear()
            if (!seen.isNullOrEmpty()) prefs[keySeenAlertIds] = seen
            if (!city.isNullOrBlank()) prefs[keyPlayerCity] = city
        }
    }
}

