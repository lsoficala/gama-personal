package com.gama.field.data.auth

import com.gama.field.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL

data class DeviceInfo(
    val deviceId: String,
    val model: String,
    val brand: String,
    val androidVersion: String,
    val appVersion: String
) {
    fun toJson(): String {
        return JSONObject()
            .put("device_fingerprint", deviceId)
            .put("model", model)
            .put("installation_id", "$deviceId-$brand")
            .put("role", "androidDevice")
            .put("scope", androidVersion)
            .put("app_version", appVersion)
            .toString()
    }
}

class DeviceAuthApi(
    private val endpointUrl: String = BuildConfig.API_BASE_URL
) {
    suspend fun registerDevice(deviceInfo: DeviceInfo): Boolean = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$endpointUrl/register")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val request = deviceInfo.toJson();

            connection.outputStream.bufferedWriter().use { writer ->
                writer.write(request)
            }

            val responseCode = connection.responseCode
            responseCode in 200..299
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun getToken(deviceInfo: DeviceInfo): String? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$endpointUrl/token")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            connection.outputStream.bufferedWriter().use { writer ->
                writer.write(deviceInfo.toJson())
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                val input: InputStream = connection.inputStream
                val responseBody = input.bufferedReader().use { it.readText() }
                
                // Trata de parsear JSON, si es JSON devuelve "token", si es texto plano devuelve el texto
                try {
                    val json = JSONObject(responseBody)
                    json.optString("token").ifEmpty { json.optString("access_token") }
                        .ifEmpty { responseBody.trim() }
                } catch (e: Exception) {
                    responseBody.trim().replace("\"", "") // por si devuelve el jwt directo con comillas
                }
            } else {
                null
            }
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun validate(token: String, deviceId: String): Boolean = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("$endpointUrl/validate")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val requestBody = JSONObject().put("device_fingerprint", deviceId).toString()
            connection.outputStream.bufferedWriter().use { writer ->
                writer.write(requestBody)
            }

            val responseCode = connection.responseCode
            if (responseCode in 200..299) {
                val input = connection.inputStream
                val responseBody = input.bufferedReader().use { it.readText() }
                try {
                    val json = JSONObject(responseBody)
                    json.optBoolean("valid", false)
                } catch (e: Exception) {
                    false
                }
            } else {
                false
            }
        } catch (e: Exception) {
            e.printStackTrace()
            false
        } finally {
            connection?.disconnect()
        }
    }
}
