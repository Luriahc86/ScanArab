package com.example.siarab.data.local

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.first

private val Context.authDataStore by preferencesDataStore(name = "auth")

// =============================================================
// TOKEN STORE
// =============================================================
// Menyimpan access_token & session_id dari backend (login/register/
// ganti password). Token juga disimpan di memori supaya interceptor
// OkHttp bisa membacanya tanpa menunggu DataStore.

class TokenStore(private val context: Context) {

    @Volatile
    var accessToken: String? = null
        private set

    @Volatile
    var sessionId: String? = null
        private set

    suspend fun load() {
        val prefs = context.authDataStore.data.first()
        accessToken = prefs[KEY_ACCESS_TOKEN]
        sessionId = prefs[KEY_SESSION_ID]
    }

    suspend fun save(accessToken: String, sessionId: String) {
        this.accessToken = accessToken
        this.sessionId = sessionId
        context.authDataStore.edit { prefs ->
            prefs[KEY_ACCESS_TOKEN] = accessToken
            prefs[KEY_SESSION_ID] = sessionId
        }
    }

    suspend fun clear() {
        accessToken = null
        sessionId = null
        context.authDataStore.edit { it.clear() }
    }

    private companion object {
        val KEY_ACCESS_TOKEN = stringPreferencesKey("access_token")
        val KEY_SESSION_ID = stringPreferencesKey("session_id")
    }
}
