package com.gama.field.data.config

import android.content.Context

object ConfigManager {
    private const val PREFS = "gama_config"
    private const val KEY_ONEDRIVE_TOKEN = "onedrive_token"
    private const val KEY_GDRIVE_TOKEN = "gdrive_token"
    private const val KEY_PREFERRED = "preferred_provider"

    fun saveOneDriveToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ONEDRIVE_TOKEN, token).apply()
    }

    fun getOneDriveToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ONEDRIVE_TOKEN, null)
    }

    fun saveGoogleDriveToken(context: Context, token: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_GDRIVE_TOKEN, token).apply()
    }

    fun getGoogleDriveToken(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_GDRIVE_TOKEN, null)
    }

    fun setPreferredProvider(context: Context, provider: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_PREFERRED, provider).apply()
    }

    fun getPreferredProvider(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        return prefs.getString(KEY_PREFERRED, null)
    }
}

/*
 Note: This implementation uses plain SharedPreferences for simplicity in the
 prototype. For production, switch to EncryptedSharedPreferences (AndroidX
 Security) or store OAuth tokens in the Android Keystore. Add the dependency:

 implementation "androidx.security:security-crypto:1.1.0"

 and replace the getSharedPreferences usage accordingly.
*/
