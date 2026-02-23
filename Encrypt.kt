import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import java.io.File

fun main() {
    val key = "GamaFieldAppKey2026!@12345678"
    val json = \"\"\"{
        "onedrive": {
            "account": "PENDIENTE_DEFINIR",
            "credentials": "PENDIENTE_DEFINIR",
            "route": "Gama/Inventario_Red",
            "deviceIdParam": "device"
        },
        "google_drive": {
            "account": "nelson.cala@gmail.com",
            "credentials": "Turin761225\$",
            "route": "/Gama",
            "deviceIdParam": "device_id"
        }
    }\"\"\"

    val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
    val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8).sliceArray(0 until 32), "AES")
    cipher.init(Cipher.ENCRYPT_MODE, secretKey)
    val encryptedBytes = cipher.doFinal(json.toByteArray(Charsets.UTF_8))
    
    File("app/src/main/assets/config.json.enc").writeBytes(encryptedBytes)
}
