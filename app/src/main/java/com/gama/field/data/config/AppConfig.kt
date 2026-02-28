package com.gama.field.data.config

import android.content.Context
import android.util.Base64
import org.json.JSONObject
import java.io.InputStream
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec

object AppConfig {
    private const val ENCRYPTION_KEY = "GamaFieldAppKey2026!@12345678901" // 32 chars for AES-256

    data class DriveConfig(
        val accountId: String,
        val credentialsData: String,
        val uploadRoute: String,
        val deviceIdRouteParam: String
    )

    var oneDriveConfig: DriveConfig? = null
    var googleDriveConfig: DriveConfig? = null

    fun load(context: Context) {
        try {
            val inputStream: InputStream = context.assets.open("config.json.enc")
            val encryptedBytes = inputStream.readBytes()
            val decryptedJson = decrypt(encryptedBytes)
            val jsonObject = JSONObject(decryptedJson)

            val onedrive = jsonObject.getJSONObject("onedrive")
            oneDriveConfig = DriveConfig(
                accountId = onedrive.getString("account"),
                credentialsData = onedrive.getString("credentials"),
                uploadRoute = onedrive.getString("route"),
                deviceIdRouteParam = onedrive.getString("deviceIdParam")
            )

            val google = jsonObject.getJSONObject("google_drive")
            googleDriveConfig = DriveConfig(
                accountId = google.getString("account"),
                credentialsData = google.getString("credentials"),
                uploadRoute = google.getString("route"),
                deviceIdRouteParam = google.getString("deviceIdParam")
            )
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    private fun decrypt(encryptedData: ByteArray): String {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        val secretKey = SecretKeySpec(ENCRYPTION_KEY.toByteArray(Charsets.UTF_8).sliceArray(0 until 32), "AES")
        cipher.init(Cipher.DECRYPT_MODE, secretKey)
        val decryptedBytes = cipher.doFinal(encryptedData)
        return String(decryptedBytes, Charsets.UTF_8)
    }

    fun encryptForTool(data: String): ByteArray {
        val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
        val secretKey = SecretKeySpec(ENCRYPTION_KEY.toByteArray(Charsets.UTF_8).sliceArray(0 until 32), "AES")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey)
        return cipher.doFinal(data.toByteArray(Charsets.UTF_8))
    }
}
