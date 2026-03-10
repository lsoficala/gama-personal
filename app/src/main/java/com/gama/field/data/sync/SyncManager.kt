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
import com.gama.field.data.api.UploadApi
import com.gama.field.data.api.UploadApiResult
import java.io.File

/**
 * SyncManager: genera archivos CSV y los sube al backend configurado.
 */
object SyncManager {
    private const val TAG = "SyncManager"
    private val uploadRepository = com.gama.field.data.api.UploadRepository(com.gama.field.data.api.UploadApi())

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
            
            val id = deviceId(context)
            
            // 0. Obtener Token de Subida usando el nuevo repositorio
            val uploadToken = uploadRepository.getUploadToken(id)
            if (uploadToken == null) {
                return@withContext SyncResult.Error("No se pudo obtener el token de autorización para la subida")
            }
            
            // 1. Asegurar Wi-Fi y obtener sesión
            tryEnableWifi(context)
            val session = com.gama.field.data.auth.AuthSessionStore(context).getSession()
            val username = session?.username ?: "General"
            val folderName = com.gama.field.utils.NamingConfig.folderName(
                com.gama.field.utils.NamingConfig.todayDateYYMMDD(),
                username
            )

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
                val invResultCsv = uploadToGamaApi(inventoryCsvFile, id, uploadToken)
                if (invResultCsv is SyncResult.Error) return@withContext invResultCsv
            }

            // 3.5. Sincronizar Inventario EXCEL
            if (inventoryExcelFile != null) {
                val invResultExcel = uploadToGamaApi(inventoryExcelFile, id, uploadToken)
                if (invResultExcel is SyncResult.Error) return@withContext invResultExcel
            }

            // 4. Sincronizar Usuarios CSV
            if (usersCsvFile != null) {
                val userResult = uploadToGamaApi(usersCsvFile, id, uploadToken)
                if (userResult is SyncResult.Error) return@withContext userResult
            }

            // 4.1. Sincronizar Usuarios EXCEL
            if (usersExcelFile != null) {
                val userExcelResult = uploadToGamaApi(usersExcelFile, id, uploadToken)
                if (userExcelResult is SyncResult.Error) return@withContext userExcelResult
            }
            
            // 4.5. Sincronizar Fotos
            if (pendingPhotos.isNotEmpty()) {
                for (photo in pendingPhotos) {
                    val photoFile = File(photo.rutaArchivo)
                    if (photoFile.exists()) {
                        val photoResult = uploadToGamaApi(photoFile, id, uploadToken)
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

    private suspend fun uploadToGamaApi(file: File, deviceId: String, token: String): SyncResult {
        Log.i(TAG, "Subiendo archivo ${file.name} a la API de Gama...")
        return when (val result = uploadRepository.uploadFile(file, deviceId, token)) {
            is com.gama.field.data.api.UploadApiResult.Success -> {
                Log.d(TAG, "Subida exitosa: ${file.name}")
                SyncResult.Success
            }
            is com.gama.field.data.api.UploadApiResult.Error -> {
                Log.e(TAG, "Error subiendo ${file.name}: ${result.message}")
                SyncResult.Error(result.message)
            }
        }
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
