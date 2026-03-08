package com.gama.field.data.auth

import com.gama.field.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

data class AuthApiPayload(
    val token: String,
    val username: String,
    val role: String,
    val firstName: String,
    val lastName: String,
    val offlinePolicyDays: Int
)

sealed class AuthApiResult {
    data class Success(val payload: AuthApiPayload) : AuthApiResult()
    data class Error(val message: String, val isNetworkError: Boolean = false) : AuthApiResult()
}

class AuthApi(
    private val baseUrl: String = BuildConfig.API_BASE_URL
) {
    companion object {
        private const val LOGIN_PATH = "/login"
        private const val DEFAULT_OFFLINE_DAYS = 3
        private const val MIN_OFFLINE_DAYS = 1
        private const val MAX_OFFLINE_DAYS = 30
    }

    suspend fun login(username: String, password: String, token: String): AuthApiResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("${baseUrl.trimEnd('/')}$LOGIN_PATH")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val requestBody = JSONObject()
                .put("username", username)
                .put("password", password)
                .toString()

            connection.outputStream.bufferedWriter().use { writer ->
                writer.write(requestBody)
            }

            val responseCode = connection.responseCode
            val rawBody = readResponseBody(connection, responseCode)

            if (responseCode !in 200..299) {
                val errorMessage = parseErrorMessage(rawBody)
                return@withContext AuthApiResult.Error(errorMessage, isNetworkError = false)
            }

            val responseJson = JSONObject(rawBody)
            val payloadContainer = responseJson.optJSONObject("data")
                ?: responseJson.optJSONObject("auth")
                ?: responseJson

            val token = payloadContainer.optString("token")
            if (token.isBlank()) {
                return@withContext AuthApiResult.Error("Respuesta inválida del servidor de autenticación")
            }

            val userJson = payloadContainer.optJSONObject("user")
                ?: payloadContainer.optJSONObject("profile")
                ?: JSONObject()
            val payload = AuthApiPayload(
                token = token,
                username = userJson.optString("username", username),
                role = userJson.optString("role", "tecnico"),
                firstName = userJson.optString("firstName", ""),
                lastName = userJson.optString("lastName", ""),
                offlinePolicyDays = normalizeOfflineDays(
                    payloadContainer.optInt(
                        "offlinePolicyDays",
                        responseJson.optInt("offlinePolicyDays", DEFAULT_OFFLINE_DAYS)
                    )
                )
            )

            AuthApiResult.Success(payload)
        } catch (e: Exception) {
            AuthApiResult.Error("No fue posible conectar con el servidor: ${e.message}", isNetworkError = true)
        } finally {
            connection?.disconnect()
        }
    }

    private fun readResponseBody(connection: HttpURLConnection, responseCode: Int): String {
        val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
        return stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }

    private fun parseErrorMessage(rawBody: String): String {
        if (rawBody.isBlank()) return "Credenciales inválidas o usuario inactivo"
        return try {
            val json = JSONObject(rawBody)
            json.optString("error")
                .ifBlank { json.optString("message") }
                .ifBlank { "Credenciales inválidas o usuario inactivo" }
        } catch (_: Exception) {
            "Credenciales inválidas o usuario inactivo"
        }
    }

    private fun normalizeOfflineDays(value: Int): Int {
        return value.coerceIn(MIN_OFFLINE_DAYS, MAX_OFFLINE_DAYS)
    }
}
