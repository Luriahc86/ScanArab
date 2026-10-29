package com.example.siarab.data

import android.content.Context

// =============================================================
// PENYIMPANAN SESI LOGIN
// =============================================================
// Dipisah lewat interface supaya repository bisa diuji di JVM
// (unit test) tanpa butuh Android.

data class StoredUser(
    val id: Int,
    val email: String,
    val username: String,
    val fullName: String?,
    val role: String? = null
) {
    val isAdmin: Boolean get() = role == "admin"
    // Nama yang ditampilkan di Home/Profil.
    val displayName: String
        get() = fullName?.takeIf { it.isNotBlank() } ?: username
}

interface SessionStorage {
    val accessToken: String?
    val sessionId: String?
    val user: StoredUser?

    fun save(accessToken: String, sessionId: String, user: StoredUser)
    fun updateUser(user: StoredUser)
    fun clear()
}

class InMemorySessionStorage : SessionStorage {
    override var accessToken: String? = null
        private set
    override var sessionId: String? = null
        private set
    override var user: StoredUser? = null
        private set

    override fun save(accessToken: String, sessionId: String, user: StoredUser) {
        this.accessToken = accessToken
        this.sessionId = sessionId
        this.user = user
    }

    override fun updateUser(user: StoredUser) {
        this.user = user
    }

    override fun clear() {
        accessToken = null
        sessionId = null
        user = null
    }
}

class PrefsSessionStorage(context: Context) : SessionStorage {

    private val prefs = context.applicationContext
        .getSharedPreferences("scanarab_session", Context.MODE_PRIVATE)

    override val accessToken: String?
        get() = prefs.getString(KEY_TOKEN, null)

    override val sessionId: String?
        get() = prefs.getString(KEY_SESSION, null)

    override val user: StoredUser?
        get() {
            val id = prefs.getInt(KEY_USER_ID, -1)
            val email = prefs.getString(KEY_EMAIL, null)
            val username = prefs.getString(KEY_USERNAME, null)
            if (id < 0 || email == null || username == null) return null
            return StoredUser(id, email, username, prefs.getString(KEY_FULL_NAME, null), prefs.getString(KEY_ROLE, null))
        }

    override fun save(accessToken: String, sessionId: String, user: StoredUser) {
        prefs.edit()
            .putString(KEY_TOKEN, accessToken)
            .putString(KEY_SESSION, sessionId)
            .apply()
        updateUser(user)
    }

    override fun updateUser(user: StoredUser) {
        prefs.edit()
            .putInt(KEY_USER_ID, user.id)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_USERNAME, user.username)
            .putString(KEY_FULL_NAME, user.fullName)
            .putString(KEY_ROLE, user.role)
            .apply()
    }

    override fun clear() {
        prefs.edit().clear().apply()
    }

    private companion object {
        const val KEY_TOKEN = "access_token"
        const val KEY_SESSION = "session_id"
        const val KEY_USER_ID = "user_id"
        const val KEY_EMAIL = "email"
        const val KEY_USERNAME = "username"
        const val KEY_FULL_NAME = "full_name"
        const val KEY_ROLE = "role"
    }
}
