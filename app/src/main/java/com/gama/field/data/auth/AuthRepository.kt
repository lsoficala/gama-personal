package com.gama.field.data.auth

import android.annotation.SuppressLint
import android.content.Context
import android.os.Build
import android.provider.Settings
import com.gama.field.BuildConfig

sealed class LoginResult {
    data class Success(val session: AuthSession) : LoginResult()
    data class Error(val message: String, val isNetworkError: Boolean = false) : LoginResult()
}
class AuthRepository(
    private val context: Context,
    private val authApi: AuthApi,
    private val sessionStore: AuthSessionStore,
    private val deviceAuthApi: DeviceAuthApi = DeviceAuthApi()
) {
    companion object {
        private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    }

    @SuppressLint("HardwareIds")
    private fun getDeviceInfo(): DeviceInfo {
        val androidId = Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID) ?: "UNKNOWN_ID"
        return DeviceInfo(
            deviceId = androidId,
            model = Build.MODEL,
            brand = Build.BRAND,
            androidVersion = Build.VERSION.RELEASE,
            appVersion = BuildConfig.VERSION_NAME
        )
    }

    suspend fun login(username: String, password: String): LoginResult {
        val deviceInfo = getDeviceInfo()
        val token = deviceAuthApi.getToken(deviceInfo)
        if (token.isNullOrEmpty()) {
            return LoginResult.Error("No se pudo obtener el token del dispositivo", isNetworkError = false)
        }

        return when (val result = authApi.login(username, password, token)) {
            is AuthApiResult.Success -> {
                val payload = result.payload
                val session = AuthSession(
                    token = payload.token,
                    username = payload.username,
                    role = payload.role,
                    firstName = payload.firstName,
                    lastName = payload.lastName,
                    offlinePolicyDays = payload.offlinePolicyDays,
                    lastOnlineAuthAtMillis = System.currentTimeMillis()
                )
                sessionStore.saveSession(session)
                LoginResult.Success(session)
            }
            is AuthApiResult.Error -> LoginResult.Error(
                message = result.message,
                isNetworkError = result.isNetworkError
            )
        }
    }

    fun currentSession(): AuthSession? = sessionStore.getSession()

    fun isOfflineAccessAllowed(nowMillis: Long = System.currentTimeMillis()): Boolean {
        val session = sessionStore.getSession() ?: return false
        val expiresAt = session.lastOnlineAuthAtMillis + (session.offlinePolicyDays * MILLIS_PER_DAY)
        return nowMillis <= expiresAt
    }

    fun logout() {
        sessionStore.clear()
    }
}
