package com.example.itu_gpa_app.data.local

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

data class UserSession(
    val accessToken: String,
    val refreshToken: String,
    val userId: String,
    val email: String
)

@Suppress("DEPRECATION")
class SessionStore(context: Context) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val preferences = EncryptedSharedPreferences.create(
        context,
        "secure_session",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    @Volatile
    private var cachedSession: UserSession? = read()

    fun get(): UserSession? = cachedSession

    fun save(session: UserSession) {
        preferences.edit()
            .putString(ACCESS_TOKEN, session.accessToken)
            .putString(REFRESH_TOKEN, session.refreshToken)
            .putString(USER_ID, session.userId)
            .putString(EMAIL, session.email)
            .apply()
        cachedSession = session
    }

    fun updateTokens(accessToken: String, refreshToken: String) {
        val current = cachedSession ?: return
        save(current.copy(accessToken = accessToken, refreshToken = refreshToken))
    }

    fun clear() {
        preferences.edit().clear().apply()
        cachedSession = null
    }

    private fun read(): UserSession? {
        val accessToken = preferences.getString(ACCESS_TOKEN, null) ?: return null
        val refreshToken = preferences.getString(REFRESH_TOKEN, null) ?: return null
        val userId = preferences.getString(USER_ID, null) ?: return null
        return UserSession(accessToken, refreshToken, userId, preferences.getString(EMAIL, "").orEmpty())
    }

    private companion object {
        const val ACCESS_TOKEN = "access_token"
        const val REFRESH_TOKEN = "refresh_token"
        const val USER_ID = "user_id"
        const val EMAIL = "email"
    }
}
