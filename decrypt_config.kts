
import javax.crypto.Cipher
import javax.crypto.spec.SecretKeySpec
import java.io.File
import java.util.Base64

fun main() {
    val key = "GamaFieldAppKey2026!@12345678901"
    val inputFile = File("app/src/main/assets/config.json.enc")
    
    if (!inputFile.exists()) {
        println("File not found: ${inputFile.absolutePath}")
        return
    }
    
    val encryptedBytes = inputFile.readBytes()
    val cipher = Cipher.getInstance("AES/ECB/PKCS5Padding")
    val secretKey = SecretKeySpec(key.toByteArray(Charsets.UTF_8).sliceArray(0 until 32), "AES")
    cipher.init(Cipher.DECRYPT_MODE, secretKey)
    val decryptedBytes = cipher.doFinal(encryptedBytes)
    println(String(decryptedBytes, Charsets.UTF_8))
}
