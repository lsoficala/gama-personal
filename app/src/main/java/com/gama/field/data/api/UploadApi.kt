package com.gama.field.data.api

import android.util.Log
import com.gama.field.utils.AppConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.UUID

sealed class UploadApiResult {
    data class Success(val data: JSONObject) : UploadApiResult()
    data class Error(val message: String) : UploadApiResult()
}

class UploadApi(
    private val baseUrl: String = com.gama.field.BuildConfig.API_BASE_URL
) {
    companion object {
        private const val TAG = "UploadApi"
        private const val TOKEN_PATH = "/api/token"
        private const val UPLOAD_PATH = "/api/uploadFile"
    }

    /**
     * Obtiene el token JWT necesario para la subida de archivos.
     */
    suspend fun getUploadToken(deviceId: String): String? = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("${baseUrl.trimEnd('/')}$TOKEN_PATH")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "application/json")
            }

            val requestBody = JSONObject().apply {
                put("device_fingerprint", deviceId)
                put("sub", "device_$deviceId")
                put("installation_id", UUID.randomUUID().toString())
                put("role", "device")
                put("scope", "mobile")
                put("app_version", "1.0.3")
            }.toString()

            Log.d(TAG, "Request URL: $url")
            Log.d(TAG, "Request Body: $requestBody")

            connection.outputStream.bufferedWriter().use { it.write(requestBody) }

            val responseCode = connection.responseCode
            val rawBody = readResponseBody(connection, responseCode)

            if (responseCode in 200..299) {
                val json = JSONObject(rawBody)
                // Buscamos el token en diferentes campos comunes por si la API cambia ligeramente
                return@withContext json.optString("token")
                    .ifBlank { json.optString("access_token") }
                    .ifBlank { json.optJSONObject("data")?.optString("token") ?: "" }
                    .ifBlank { null }
            } else {
                Log.e(TAG, "Error obteniendo token ($responseCode): $rawBody")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepción obteniendo token", e)
        } finally {
            connection?.disconnect()
        }
        null
    }

    /**
     * Sube un archivo usando Multipart Form Data.
     */
    suspend fun uploadFile(file: File, deviceId: String, token: String): UploadApiResult = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        val boundary = "Boundary-${System.currentTimeMillis()}"
        val lineEnd = "\r\n"
        val twoHyphens = "--"

        try {
            val url = URL("${baseUrl.trimEnd('/')}$UPLOAD_PATH")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                connectTimeout = 30000
                readTimeout = 30000
                doOutput = true
                useCaches = false
                setRequestProperty("Authorization", "Bearer $token")
                setRequestProperty("Connection", "Keep-Alive")
                setRequestProperty("Cache-Control", "no-cache")
                setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")
            }

            connection.outputStream.use { outputStream ->
                // 1. Campo 'device_id'
                writeFormField(outputStream, boundary, lineEnd, twoHyphens, "device_id", deviceId)

                // 2. Campo 'file'
                writeFileField(outputStream, boundary, lineEnd, twoHyphens, "file", file)

                // Fin del multipart
                outputStream.write("$twoHyphens$boundary$twoHyphens$lineEnd".toByteArray())
                outputStream.flush()
            }

            val responseCode = connection.responseCode
            val rawBody = readResponseBody(connection, responseCode)

            if (responseCode in 200..299) {
                UploadApiResult.Success(JSONObject(rawBody))
            } else {
                val errorMessage = parseErrorMessage(rawBody, responseCode)
                UploadApiResult.Error(errorMessage)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error en uploadFile", e)
            UploadApiResult.Error("Excepción: ${e.message}")
        } finally {
            connection?.disconnect()
        }
    }

    private fun readResponseBody(connection: HttpURLConnection, responseCode: Int): String {
        val stream = if (responseCode in 200..299) connection.inputStream else connection.errorStream
        return stream?.bufferedReader()?.use { it.readText() }.orEmpty()
    }

    private fun parseErrorMessage(rawBody: String, responseCode: Int): String {
        if (rawBody.isBlank()) return "Servidor respondió con código $responseCode"
        return try {
            val json = JSONObject(rawBody)
            json.optString("error")
                .ifBlank { json.optString("message") }
                .ifBlank { json.optJSONObject("data")?.optString("message") ?: "Error del servidor ($responseCode)" }
        } catch (_: Exception) {
            "Error del servidor ($responseCode): $rawBody"
        }
    }

    private fun writeFormField(
        output: OutputStream,
        boundary: String,
        lineEnd: String,
        twoHyphens: String,
        name: String,
        value: String
    ) {
        val field = "$twoHyphens$boundary$lineEnd" +
                    "Content-Disposition: form-data; name=\"$name\"$lineEnd$lineEnd" +
                    "$value$lineEnd"
        output.write(field.toByteArray())
    }

    private fun writeFileField(
        output: OutputStream,
        boundary: String,
        lineEnd: String,
        twoHyphens: String,
        fieldName: String,
        file: File
    ) {
        val header = "$twoHyphens$boundary$lineEnd" +
                     "Content-Disposition: form-data; name=\"$fieldName\"; filename=\"${file.name}\"$lineEnd" +
                     "Content-Type: ${getContentType(file)}$lineEnd$lineEnd"
        output.write(header.toByteArray())

        file.inputStream().use { input ->
            input.copyTo(output)
        }
        output.write(lineEnd.toByteArray())
    }

    private fun getContentType(file: File): String {
        return when {
            file.name.endsWith(".xlsx", true) -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
            file.name.endsWith(".jpg", true) || file.name.endsWith(".jpeg", true) -> "image/jpeg"
            else -> "text/csv"
        }
    }
}
