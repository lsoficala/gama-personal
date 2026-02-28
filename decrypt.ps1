
$keyStr = "GamaFieldAppKey2026!@12345678901"
$keyBytesFull = [System.Text.Encoding]::UTF8.GetBytes($keyStr)
$keyBytes = $keyBytesFull[0..31]
$encryptedBytes = [System.IO.File]::ReadAllBytes("app/src/main/assets/config.json.enc")

$aes = [System.Security.Cryptography.Aes]::Create()
$aes.Mode = [System.Security.Cryptography.CipherMode]::ECB
$aes.Padding = [System.Security.Cryptography.PaddingMode]::PKCS7
$aes.KeySize = 256
$aes.Key = $keyBytes

$decryptor = $aes.CreateDecryptor()
$decryptedBytes = $decryptor.TransformFinalBlock($encryptedBytes, 0, $encryptedBytes.Length)
[System.Text.Encoding]::UTF8.GetString($decryptedBytes)
