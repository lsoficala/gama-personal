package com.gama.field.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.util.Log
import android.content.Context.WIFI_SERVICE
import android.net.wifi.WifiManager
import kotlinx.coroutines.delay
import com.gama.field.data.export.CsvGenerator
import com.gama.field.data.model.InventoryItem
import com.gama.field.data.model.User
import com.gama.field.data.repository.InventoryRepository
import com.gama.field.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

/**
 * SyncManager: generates CSV files and attempts upload to OneDrive first, then
 * Google Drive as fallback.
 */
object SyncManager {
    private const val TAG = "SyncManager"

    fun deviceId(context: Context): String {
        return Settings.Secure.getString(context.contentResolver, Settings.Secure.ANDROID_ID)
            ?: "unknown"
    }

    suspend fun exportAndSync(
        context: Context,
        inventoryRepo: InventoryRepository,
        userRepo: UserRepository
    ): SyncResult = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "Iniciando proceso de exportación y sincronización")
            
            // 1. Asegurar Wi-Fi
            tryEnableWifi(context)
            
            // Cargar config (opcional - Google Drive la necesita)
            val configLoaded = try {
                com.gama.field.data.config.AppConfig.load(context)
                true
            } catch (e: Exception) {
                Log.w(TAG, "config.json.enc no disponible – Google Drive deshabilitado", e)
                false
            }

            val id = deviceId(context)
            val invList = inventoryRepo.allInventory.first()
            val userList = userRepo.allUsers.first()

            // 2. Validar si hay registros
            if (invList.isEmpty() && userList.isEmpty()) {
                return@withContext SyncResult.Empty
            }

            val inventoryFile = if (invList.isNotEmpty()) CsvGenerator.generateInventoryCsv(context, invList, id) else null
            val usersFile = if (userList.isNotEmpty()) CsvGenerator.generateUsersCsv(context, userList, id) else null
            
            // 3. Sincronizar Inventario
            if (inventoryFile != null) {
                // Prioridad: OneDrive (MSAL) → Google Drive (contingencia, necesita config)
                val invOneDrive = tryUploadToOneDrive(inventoryFile)
                if (invOneDrive !is SyncResult.Success) {
                    if (configLoaded) {
                        Log.w(TAG, "OneDrive falló para inventario, intentando Google Drive")
                        val invGDrive = tryUploadToGoogleDrive(inventoryFile)
                        if (invGDrive is SyncResult.Error) return@withContext invGDrive
                    } else {
                        return@withContext invOneDrive
                    }
                }
            }

            // 4. Sincronizar Usuarios
            if (usersFile != null) {
                val userOneDrive = tryUploadToOneDrive(usersFile)
                if (userOneDrive !is SyncResult.Success) {
                    if (configLoaded) {
                        Log.w(TAG, "OneDrive falló para usuarios, intentando Google Drive")
                        val userGDrive = tryUploadToGoogleDrive(usersFile)
                        if (userGDrive is SyncResult.Error) return@withContext userGDrive
                    } else {
                        return@withContext userOneDrive
                    }
                }
            }
            
            // 5. Limpieza Post-Sincronización Exitosa
            inventoryRepo.deleteAll()
            userRepo.deleteAll()
            inventoryFile?.delete()
            usersFile?.delete()

            Log.i(TAG, "Proceso de sincronización finalizado con éxito - Datos eliminados localmente")
            SyncResult.Success
        } catch (e: Exception) {
            Log.e(TAG, "Error crítico en exportAndSync", e)
            SyncResult.Error(e.message ?: "Error desconocido")
        }
    }

    /**
     * Sube un archivo a OneDrive usando Client Credentials (app-to-app, sin login de usuario).
     * Requiere CLIENT_SECRET y ONEDRIVE_TARGET_USER configurados en OneDriveAuthManager.kt.
     */
    private suspend fun tryUploadToOneDrive(file: File): SyncResult {
        if (!OneDriveAuthManager.isConfigured()) {
            return SyncResult.Error(
                "OneDrive no configurado. Llena CLIENT_SECRET y ONEDRIVE_TARGET_USER " +
                "en OneDriveAuthManager.kt."
            )
        }

        val token = OneDriveAuthManager.getAccessToken()
            ?: return SyncResult.Error(
                "OneDrive: no se pudo obtener token. " +
                "Verifica CLIENT_SECRET y permisos en Azure."
            )

        return try {
            val filename = file.name
            val folder = OneDriveAuthManager.ONEDRIVE_FOLDER
            val user   = OneDriveAuthManager.ONEDRIVE_TARGET_USER
            val uploadUrl = "https://graph.microsoft.com/v1.0/users/$user/drive/root:/$folder/$filename:/content"
            val url = java.net.URL(uploadUrl)

            Log.i(TAG, "Subiendo a OneDrive: $uploadUrl")

            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "PUT"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "text/csv")
            connection.setRequestProperty("Authorization", "Bearer $token")

            file.inputStream().use { input ->
                connection.outputStream.use { output ->
                    input.copyTo(output)
                }
            }

            val responseCode = connection.responseCode
            Log.d(TAG, "OneDrive Response Code: $responseCode")

            if (responseCode in 200..299) {
                SyncResult.Success
            } else {
                val errorMsg = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Error OneDrive"
                SyncResult.Error("OneDrive ($responseCode): ${stripHtml(errorMsg).take(100)}")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error OneDrive: ${file.name}", e)
            SyncResult.Error("OneDrive no disponible: ${e.message}")
        }
    }

    private fun tryUploadToGoogleDrive(file: File): SyncResult {
        val config = com.gama.field.data.config.AppConfig.googleDriveConfig 
            ?: return SyncResult.Error("Configuración de Google Drive no encontrada")
            
        // Si la ruta ya tiene el placeholder, lo reemplaza. Si no, lo añade como parámetro (Apps Script)
        val uploadUrl = if (config.uploadRoute.contains("{${config.deviceIdRouteParam}}")) {
            config.uploadRoute.replace("{${config.deviceIdRouteParam}}", file.name)
        } else {
            val separator = if (config.uploadRoute.contains("?")) "&" else "?"
            "${config.uploadRoute}${separator}${config.deviceIdRouteParam}=${file.name}"
        }
        
        return try {
            val url = java.net.URL(uploadUrl)
            Log.i(TAG, "Attempting upload to: $uploadUrl")
            
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            connection.setRequestProperty("Content-Type", "text/csv")
            // REMOVED: Authorization header for public Google Apps Script to avoid 403
            
            file.inputStream().use { input ->
                connection.outputStream.use { output ->
                    input.copyTo(output)
                }
            }
            
            val responseCode = connection.responseCode
            Log.d(TAG, "GDrive Upload Response Code: $responseCode for ${file.name}")
            
            if (responseCode in 200..299) {
                SyncResult.Success 
            } else {
                val errorMsg = connection.errorStream?.bufferedReader()?.use { it.readText() } ?: "Sin detalle"
                val cleanMsg = stripHtml(errorMsg).take(150) // Truncate to avoid UI overflow
                SyncResult.Error("Servidor respondió $responseCode: $cleanMsg...")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error uploading ${file.name} to Google Drive", e)
            SyncResult.Error("Error de red: ${e.message}")
        }
    }
    private fun stripHtml(html: String): String {
        return html.replace(Regex("<[^>]*>"), " ").replace(Regex("\\s+"), " ").trim()
    }

    private fun isWifiConnected(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val nw = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(nw) ?: return false
        return caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) || caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)
    }

    private fun tryEnableWifi(context: Context): Boolean {
        return try {
            val wm = context.applicationContext.getSystemService(WIFI_SERVICE) as? WifiManager
            if (wm == null) return false
            val result = try { wm.isWifiEnabled || wm.setWifiEnabled(true) } catch (e: Exception) { false }
            result
        } catch (e: Exception) {
            false
        }
    }
}
