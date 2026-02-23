
$json = @'
{
    "onedrive": {
        "account": "PENDIENTE_DEFINIR",
        "credentials": "PENDIENTE_DEFINIR",
        "route": "Gama/Inventario_Red",  
        "deviceIdParam": "device"
    },
    "google_drive": {
        "account": "nelson.cala@gmail.com",
        "credentials": "12345",
        "route": "https://script.google.com/macros/s/AKfycbyfYa4aEvP4tGm_nFh4szZ13hMsWqNVRZaBVcpzdtPclGeXvPXtdaOjn4LdQKevViKtRQ/exec",
        "deviceIdParam": "device_id"
    }
}
# INSTRUCCIONES:
# 1. Modifica los valores de arriba (correo, password, rutas) según necesites.
# 2. Guarda este archivo.
# 3. Ejecuta en PowerShell: .\encrypt_config.ps1
# 4. Compila la App y los nuevos valores se usarán automáticamente.
'@

$keyStr = "GamaFieldAppKey2026!@12345678901"
$keyBytesFull = [System.Text.Encoding]::UTF8.GetBytes($keyStr)
$keyBytes = $keyBytesFull[0..31]

$aes = [System.Security.Cryptography.Aes]::Create()
$aes.Mode = [System.Security.Cryptography.CipherMode]::ECB
$aes.Padding = [System.Security.Cryptography.PaddingMode]::PKCS7
$aes.KeySize = 256
$aes.Key = $keyBytes

$encryptor = $aes.CreateEncryptor()
$dataBytes = [System.Text.Encoding]::UTF8.GetBytes($json)
$encryptedBytes = $encryptor.TransformFinalBlock($dataBytes, 0, $dataBytes.Length)

[System.IO.File]::WriteAllBytes("app/src/main/assets/config.json.enc", $encryptedBytes)
Write-Host "Config encrypted successfully."
