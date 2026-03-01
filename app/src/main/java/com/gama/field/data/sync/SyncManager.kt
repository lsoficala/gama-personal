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
import com.gama.field.data.repository.PhotoRepository
import com.gama.field.data.repository.UserRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File

/**
 * SyncManager: genera archivos CSV y los sube al backend configurado.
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
        userRepo: UserRepository,
        photoRepo: PhotoRepository
    ): SyncResult = withContext(Dispatchers.IO) {
        try {
            Log.i(TAG, "Iniciando proceso de exportación y sincronización")
            
            // 1. Asegurar Wi-Fi
            tryEnableWifi(context)

            val id = deviceId(context)
            val invList = inventoryRepo.allInventory.first()
            val userList = userRepo.allUsers.first()
            val pendingPhotos = photoRepo.getPendingPhotos()

            // 2. Validar si hay registros
            if (invList.isEmpty() && userList.isEmpty() && pendingPhotos.isEmpty()) {
                return@withContext SyncResult.Empty
            }

            val inventoryFile = if (invList.isNotEmpty()) CsvGenerator.generateInventoryCsv(context, invList, id) else null
            val usersFile = if (userList.isNotEmpty()) CsvGenerator.generateUsersCsv(context, userList, id) else null
            
            // 3. Sincronizar Inventario
            if (inventoryFile != null) {
                val defaultNodo = invList.firstOrNull()?.nodo ?: "General"
                val invResult = tryUploadToGoogleDrive(inventoryFile, isPhoto = false, nodo = defaultNodo)
                if (invResult is SyncResult.Error) return@withContext invResult
            }

            // 4. Sincronizar Usuarios
            if (usersFile != null) {
                val defaultNodo = userList.firstOrNull()?.codigoNodo ?: "General"
                val userResult = tryUploadToGoogleDrive(usersFile, isPhoto = false, nodo = defaultNodo)
                if (userResult is SyncResult.Error) return@withContext userResult
            }
            
            // 4.5. Sincronizar Fotos
            if (pendingPhotos.isNotEmpty()) {
                for (photo in pendingPhotos) {
                    val photoFile = File(photo.rutaArchivo)
                    if (photoFile.exists()) {
                        val photoResult = tryUploadToGoogleDrive(photoFile, isPhoto = true, nodo = photo.nodo)
                        if (photoResult is SyncResult.Error) return@withContext photoResult
                        // Marcar como subida y borrar
                        photoRepo.markAsSynced(photo.id)
                        photoFile.delete()
                    }
                }
            }
            
            // 5. Limpieza Post-Sincronización Exitosa
            inventoryRepo.deleteAll()
            userRepo.deleteAll()
            inventoryFile?.delete()
            usersFile?.delete()
            photoRepo.deleteAll() // Ya se borraron los archivos arriba, borramos registros

            Log.i(TAG, "Proceso de sincronización finalizado con éxito - Datos eliminados localmente")
            SyncResult.Success
        } catch (e: Exception) {
            Log.e(TAG, "Error crítico en exportAndSync", e)
            SyncResult.Error(e.message ?: "Error desconocido")
        }
    }

    private fun tryUploadToGoogleDrive(file: File, isPhoto: Boolean = false, nodo: String = ""): SyncResult {
        val baseUrl = "https://script.google.com/macros/s/AKfycbxtKZAnJHNByHUQxJQs7OQadgYNH-e43MgQZHRsmeEOtivGVPGRFd0NrLgeTr18po34fw/exec"
        var uploadUrl = "$baseUrl?device_id=${java.net.URLEncoder.encode(file.name, "UTF-8")}"
        
        if (nodo.isNotBlank()) {
            uploadUrl += "&nodo=${java.net.URLEncoder.encode(nodo, "UTF-8")}"
        }
        
        return try {
            val url = java.net.URL(uploadUrl)
            Log.i(TAG, "Attempting upload to: $uploadUrl")
            
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            
            val contentType = if (isPhoto) "image/jpeg" else "text/csv"
            connection.setRequestProperty("Content-Type", contentType)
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
