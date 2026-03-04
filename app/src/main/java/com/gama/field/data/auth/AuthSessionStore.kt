package com.gama.field.data.auth

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey

class AuthSessionStore(context: Context) {
    companion object {
        private const val PREFS_NAME = "gama_auth_session"
        private const val KEY_TOKEN = "token"
        private const val KEY_USERNAME = "username"
        private const val KEY_ROLE = "role"
        private const val KEY_FIRST_NAME = "first_name"
        private const val KEY_LAST_NAME = "last_name"
        private const val KEY_OFFLINE_DAYS = "offline_days"
        private const val KEY_LAST_ONLINE_AUTH_AT = "last_online_auth_at"
    }

    private val appContext = context.applicationContext
    private val masterKey by lazy {
        MasterKey.Builder(appContext)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }
    private val prefs by lazy {
        EncryptedSharedPreferences.create(
            appContext,
            PREFS_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun saveSession(session: AuthSession) {
        prefs.edit()
            .putString(KEY_TOKEN, session.token)
            .putString(KEY_USERNAME, session.username)
            .putString(KEY_ROLE, session.role)
            .putString(KEY_FIRST_NAME, session.firstName)
            .putString(KEY_LAST_NAME, session.lastName)
            .putInt(KEY_OFFLINE_DAYS, session.offlinePolicyDays)
            .putLong(KEY_LAST_ONLINE_AUTH_AT, session.lastOnlineAuthAtMillis)
            .apply()
    }

    fun getSession(): AuthSession? {
        val token = prefs.getString(KEY_TOKEN, null) ?: return null
        val username = prefs.getString(KEY_USERNAME, null) ?: return null
        val role = prefs.getString(KEY_ROLE, null) ?: return null
        val firstName = prefs.getString(KEY_FIRST_NAME, "") ?: ""
        val lastName = prefs.getString(KEY_LAST_NAME, "") ?: ""
        val offlineDays = prefs.getInt(KEY_OFFLINE_DAYS, 3)
        val lastOnlineAuthAt = prefs.getLong(KEY_LAST_ONLINE_AUTH_AT, 0L)

        if (lastOnlineAuthAt <= 0L) return null

        return AuthSession(
            token = token,
            username = username,
            role = role,
            firstName = firstName,
            lastName = lastName,
            offlinePolicyDays = offlineDays.coerceIn(1, 30),
            lastOnlineAuthAtMillis = lastOnlineAuthAt
        )
    }

    fun clear() {
        prefs.edit().clear().apply()
    }
}
