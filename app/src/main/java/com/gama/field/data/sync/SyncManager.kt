package com.gama.field.data.sync

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.provider.Settings
import android.util.Log
import android.content.Context.WIFI_SERVICE
import android.net.wifi.WifiManager
import kotlinx.coroutines.delay
import com.gama.field.data.export.InventoryCsvExporter
import com.gama.field.data.export.InventoryExcelExporter
import com.gama.field.data.export.UserCsvExporter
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
            
            // 1. Asegurar Wi-Fi y obtener sesión
            tryEnableWifi(context)
            val session = com.gama.field.data.auth.AuthSessionStore(context).getSession()
            val username = session?.username ?: "General"
            val folderName = com.gama.field.utils.NamingConfig.folderName(
                com.gama.field.utils.NamingConfig.todayDateYYMMDD(),
                username
            )

            val id = deviceId(context)
            val invList = inventoryRepo.allInventory.first()
            val userList = userRepo.allUsers.first()
            val pendingPhotos = photoRepo.getPendingPhotos()

            // 2. Validar si hay registros
            if (invList.isEmpty() && userList.isEmpty() && pendingPhotos.isEmpty()) {
                return@withContext SyncResult.Empty
            }

            // Exportar Inventario
            val inventoryCsvFile = if (invList.isNotEmpty()) {
                InventoryCsvExporter().export(context, invList, id, folderName)
            } else null
            val inventoryExcelFile = if (invList.isNotEmpty()) {
                InventoryExcelExporter().export(context, invList, id, folderName)
            } else null
            
            // Exportar Usuarios (CSV y Excel)
            val usersCsvFile = if (userList.isNotEmpty()) {
                UserCsvExporter().export(context, userList, id, folderName)
            } else null
            val usersExcelFile = if (userList.isNotEmpty()) {
                com.gama.field.data.export.UserExcelExporter().export(context, userList, id, folderName)
            } else null
            
            // 3. Sincronizar Inventario CSV
            if (inventoryCsvFile != null) {
                val invResultCsv = tryUploadToGoogleDrive(inventoryCsvFile, isPhoto = false, isExcel = false, folder = folderName)
                if (invResultCsv is SyncResult.Error) return@withContext invResultCsv
            }

            // 3.5. Sincronizar Inventario EXCEL
            if (inventoryExcelFile != null) {
                val invResultExcel = tryUploadToGoogleDrive(inventoryExcelFile, isPhoto = false, isExcel = true, folder = folderName)
                if (invResultExcel is SyncResult.Error) return@withContext invResultExcel
            }

            // 4. Sincronizar Usuarios CSV
            if (usersCsvFile != null) {
                val userResult = tryUploadToGoogleDrive(usersCsvFile, isPhoto = false, isExcel = false, folder = folderName)
                if (userResult is SyncResult.Error) return@withContext userResult
            }

            // 4.1. Sincronizar Usuarios EXCEL
            if (usersExcelFile != null) {
                val userExcelResult = tryUploadToGoogleDrive(usersExcelFile, isPhoto = false, isExcel = true, folder = folderName)
                if (userExcelResult is SyncResult.Error) return@withContext userExcelResult
            }
            
            // 4.5. Sincronizar Fotos
            if (pendingPhotos.isNotEmpty()) {
                for (photo in pendingPhotos) {
                    val photoFile = File(photo.rutaArchivo)
                    if (photoFile.exists()) {
                        // Las fotos se suben a la misma carpeta que los archivos
                        val photoResult = tryUploadToGoogleDrive(photoFile, isPhoto = true, folder = folderName)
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
            inventoryCsvFile?.delete()
            inventoryExcelFile?.delete()
            usersCsvFile?.delete()
            usersExcelFile?.delete()
            photoRepo.deleteAll()

            Log.i(TAG, "Proceso de sincronización finalizado con éxito - Datos eliminados localmente")
            SyncResult.Success
        } catch (e: Exception) {
            Log.e(TAG, "Error crítico en exportAndSync", e)
            SyncResult.Error(e.message ?: "Error desconocido")
        }
    }

    private fun tryUploadToGoogleDrive(file: File, isPhoto: Boolean = false, isExcel: Boolean = false, folder: String = ""): SyncResult {
        val baseUrl = com.gama.field.utils.AppConfig.GOOGLE_APPS_SCRIPT_URL
        var uploadUrl = "$baseUrl?device_id=${java.net.URLEncoder.encode(file.name, "UTF-8")}"
        
        if (folder.isNotBlank()) {
            uploadUrl += "&nodo=${java.net.URLEncoder.encode(folder, "UTF-8")}"
        }
        
        return try {
            val url = java.net.URL(uploadUrl)
            Log.i(TAG, "Attempting upload to: $uploadUrl")
            
            val connection = url.openConnection() as java.net.HttpURLConnection
            connection.requestMethod = "POST"
            connection.doOutput = true
            
            val contentType = when {
                isPhoto -> "image/jpeg"
                isExcel -> "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
                else -> "text/csv"
            }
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
