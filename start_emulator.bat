@echo off
setlocal

echo ==========================================
echo   GAMA - Iniciar Emulador y Desplegar App
echo ==========================================

REM 1. Detener procesos previos para evitar conflictos
echo [1/6] Deteniendo sesiones previas del emulador...
taskkill /F /IM emulator.exe /T 2>nul
taskkill /F /IM qemu-system-x86_64.exe /T 2>nul
REM Delay usando powershell (mas fiable que ping o timeout)
powershell -Command "Start-Sleep -Seconds 2"

REM 2. Compilar la aplicacion (Solo generar APK, no instalar aun)
echo [2/6] Compilando version mas reciente (Generando APK)...
call .\gradlew.bat clean assembleDebug
if %ERRORLEVEL% neq 0 (
    echo [ERROR] No se pudo compilar la aplicacion.
    pause
    exit /b %ERRORLEVEL%
)

REM 3. Iniciar el emulador de forma asincrona
echo [3/6] Lanzando el emulador GamaEmulator...
start "" "C:\NelsonCala\Personales\1_Empresa\1_proyecto\1_Gama\1_Desarrollo\AndroidSDK\emulator\emulator.exe" -avd GamaEmulator -no-snapshot-load

REM 4. Esperar deteccion de dispositivo
echo [4/6] Esperando conexion de Google ADB...
"..\AndroidSDK\platform-tools\adb.exe" wait-for-device
echo Dispositivo detectado. Cargando sistema operativo (espera de 20s)...
powershell -Command "Start-Sleep -Seconds 20"

REM 5. Instalar la aplicacion ya compilada
echo [5/6] Instalando APK en el emulador...
"..\AndroidSDK\platform-tools\adb.exe" install -r "app\build\outputs\apk\debug\app-debug.apk"
if %ERRORLEVEL% neq 0 (
    echo [ERROR] No se pudo instalar el APK.
    pause
    exit /b %ERRORLEVEL%
)

REM 6. Ejecutar App Gama
echo [6/6] Lanzando aplicacion Gama...
"..\AndroidSDK\platform-tools\adb.exe" shell monkey -p com.gama.field -c android.intent.category.LAUNCHER 1

echo ------------------------------------------
echo PROCESO COMPLETADO
echo ------------------------------------------
powershell -Command "Start-Sleep -Seconds 5"
