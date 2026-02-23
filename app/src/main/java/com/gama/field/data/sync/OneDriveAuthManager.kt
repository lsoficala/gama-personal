package com.gama.field.data.sync

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

/**
 * Autenticación con Microsoft Graph usando Client Credentials (app-to-app).
 * No requiere login del usuario — las credenciales están configuradas aquí.
 *
 * PASOS PARA ACTIVAR (solo una vez en Azure Portal):
 *   1. portal.azure.com → App registrations → tu app → "Certificates & secrets"
 *      → "New client secret" → copia el valor y pégalo en CLIENT_SECRET abajo.
 *   2. "API permissions" → "Add a permission" → Microsoft Graph
 *      → "Application permissions" → busca "Files.ReadWrite.All" → Add.
 *   3. Clic en "Grant admin consent for [tu org]" (botón verde).
 *   4. En ONEDRIVE_TARGET_USER pon el email corporativo cuyo OneDrive
 *      recibirá los archivos (ej. "nicolas@tuempresa.com").
 */
object OneDriveAuthManager {
    private const val TAG = "OneDriveAuth"

    // ── CONFIGURACIÓN ─────────────────────────────────────────────────────────
    private const val CLIENT_ID     = "ea85b9a5-3f86-4f77-972a-d3c34bfcd6d2"
    private const val TENANT_ID     = "ea63fe67-f0e9-46fe-8a26-5bf2080d15a1"
    /** Crea un client secret en Azure y pégalo aquí */
    private const val CLIENT_SECRET = "PENDIENTE_CLIENT_SECRET"
    /** Email del usuario cuyo OneDrive recibe los archivos */
    const val ONEDRIVE_TARGET_USER  = "PENDIENTE_EMAIL_DESTINO"
    /** Carpeta dentro del OneDrive donde se guardan los CSV */
    const val ONEDRIVE_FOLDER       = "GamaField"
    // ──────────────────────────────────────────────────────────────

    // Caché del token para no llamar el endpoint en cada archivo
    @Volatile private var cachedToken: String? = null
    @Volatile private var tokenExpiresAt: Long = 0L

    /**
     * Devuelve un token válido. Si el cacheado sigue vigente lo reutiliza;
     * si no, pide uno nuevo al endpoint de Azure.
     */
    suspend fun getAccessToken(): String? = withContext(Dispatchers.IO) {
        val now = System.currentTimeMillis()
        if (cachedToken != null && now < tokenExpiresAt) {
            return@withContext cachedToken
        }

        if (CLIENT_SECRET == "PENDIENTE_CLIENT_SECRET") {
            Log.e(TAG, "CLIENT_SECRET no configurado en OneDriveAuthManager.kt")
            return@withContext null
        }
        if (ONEDRIVE_TARGET_USER == "PENDIENTE_EMAIL_DESTINO") {
            Log.e(TAG, "ONEDRIVE_TARGET_USER no configurado en OneDriveAuthManager.kt")
            return@withContext null
        }

        return@withContext try {
            val tokenUrl = "https://login.microsoftonline.com/$TENANT_ID/oauth2/v2.0/token"
            val body = listOf(
                "grant_type"    to "client_credentials",
                "client_id"     to CLIENT_ID,
                "client_secret" to CLIENT_SECRET,
                "scope"         to "https://graph.microsoft.com/.default"
            ).joinToString("&") { (k, v) ->
                "${URLEncoder.encode(k, "UTF-8")}=${URLEncoder.encode(v, "UTF-8")}"
            }

            val conn = (URL(tokenUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                setRequestProperty("Content-Type", "application/x-www-form-urlencoded")
            }
            OutputStreamWriter(conn.outputStream).use { it.write(body) }

            val responseCode = conn.responseCode
            val responseBody = if (responseCode in 200..299)
                conn.inputStream.bufferedReader().readText()
            else
                conn.errorStream?.bufferedReader()?.readText() ?: ""

            if (responseCode in 200..299) {
                val json = JSONObject(responseBody)
                val token = json.getString("access_token")
                val expiresIn = json.optLong("expires_in", 3600L)
                cachedToken = token
                tokenExpiresAt = now + (expiresIn - 120) * 1000 // -2 min de margen
                Log.i(TAG, "Token obtenido correctamente (expira en ${expiresIn}s)")
                token
            } else {
                Log.e(TAG, "Error obteniendo token ($responseCode): $responseBody")
                null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Excepción al obtener token", e)
            null
        }
    }

    fun isConfigured(): Boolean =
        CLIENT_SECRET != "PENDIENTE_CLIENT_SECRET" &&
        ONEDRIVE_TARGET_USER != "PENDIENTE_EMAIL_DESTINO"
}
