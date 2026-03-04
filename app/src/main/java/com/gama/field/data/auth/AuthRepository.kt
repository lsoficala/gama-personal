package com.gama.field.data.auth

sealed class LoginResult {
    data class Success(val session: AuthSession) : LoginResult()
    data class Error(val message: String, val isNetworkError: Boolean = false) : LoginResult()
}

class AuthRepository(
    private val authApi: AuthApi,
    private val sessionStore: AuthSessionStore
) {
    companion object {
        private const val MILLIS_PER_DAY = 24L * 60L * 60L * 1000L
    }

    suspend fun login(username: String, password: String): LoginResult {
        return when (val result = authApi.login(username, password)) {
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
