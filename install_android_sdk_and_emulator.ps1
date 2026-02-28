# PowerShell script to set up Android SDK and emulator for Gama project
# Save this as install_android_sdk_and_emulator.ps1 in the project root (c:\NelsonCala\Personales\1_Empresa\1_proyecto\1_Gama\1_Desarrollo\gama)

# ------------------------------------------------------------
# 1. Define paths
# ------------------------------------------------------------
$projectRoot = Split-Path -Parent $MyInvocation.MyCommand.Definition
$androidSdkDir = Join-Path $projectRoot "AndroidSDK"
$cmdlineToolsZip = Join-Path $androidSdkDir "cmdline-tools.zip"
$cmdlineToolsDir = Join-Path $androidSdkDir "cmdline-tools"
$latestDir = Join-Path $cmdlineToolsDir "latest"

# ------------------------------------------------------------
# 2. Ensure Java is available (use JDK 17 if installed)
# ------------------------------------------------------------
$javaHome = (Get-ItemProperty "HKLM:\SOFTWARE\JavaSoft\JDK" -ErrorAction SilentlyContinue).JavaHome
if (-not $javaHome) {
    Write-Host "Java JDK not found in registry. Trying common install path..."
    $javaHome = "C:\Program Files\Java\jdk-17"
}
if (-not (Test-Path $javaHome)) {
    Write-Error "Java JDK not found. Please install JDK 17 or set JAVA_HOME manually."
    exit 1
}
$env:JAVA_HOME = $javaHome
Write-Host "Using Java at: $env:JAVA_HOME"

# ------------------------------------------------------------
# 3. Download Android command‑line tools if not present
# ------------------------------------------------------------
if (-not (Test-Path $cmdlineToolsZip)) {
    $downloadUrl = "https://dl.google.com/android/repository/commandlinetools-win-11476770_latest.zip"
    Write-Host "Downloading Android command‑line tools..."
    Invoke-WebRequest -Uri $downloadUrl -OutFile $cmdlineToolsZip -UseBasicParsing
}

# ------------------------------------------------------------
# 4. Extract tools (if not already extracted)
# ------------------------------------------------------------
if (-not (Test-Path $latestDir)) {
    Write-Host "Extracting command‑line tools..."
    Expand-Archive -Path $cmdlineToolsZip -DestinationPath $cmdlineToolsDir -Force
    # The zip extracts to a folder named "cmdline-tools"; rename it to "latest"
    $extracted = Get-ChildItem $cmdlineToolsDir | Where-Object { $_.PSIsContainer }
    if ($extracted.Count -eq 1) {
        Rename-Item -Path $extracted[0].FullName -NewName "latest" -Force
    } else {
        Write-Error "Unexpected layout after extracting command‑line tools."
        exit 1
    }
}

# ------------------------------------------------------------
# 5. Add sdkmanager and avdmanager to PATH
# ------------------------------------------------------------
$sdkManagerPath = Join-Path $latestDir "bin"
$env:PATH = "$sdkManagerPath;$env:PATH"
$env:ANDROID_HOME = $androidSdkDir
Write-Host "ANDROID_HOME set to: $env:ANDROID_HOME"

# ------------------------------------------------------------
# 6. Accept all SDK licenses
# ------------------------------------------------------------
Write-Host "Accepting Android SDK licenses..."
& sdkmanager --licenses < $null | ForEach-Object { Write-Host $_ }

# ------------------------------------------------------------
# 7. Install required SDK components
# ------------------------------------------------------------
$packages = @(
    "platform-tools",
    "platforms;android-34",
    "build-tools;34.0.0",
    "emulator",
    "system-images;android-34;google_apis;x86_64"
)
Write-Host "Installing SDK packages: $($packages -join ', ')"
& sdkmanager $packages

# ------------------------------------------------------------
# 8. Create an Android Virtual Device (AVD)
# ------------------------------------------------------------
$avdName = "GamaEmulator"
Write-Host "Creating AVD '$avdName'..."
& avdmanager create avd -n $avdName -k "system-images;android-34;google_apis;x86_64" --force < $null

# ------------------------------------------------------------
# 9. Write local.properties for Gradle
# ------------------------------------------------------------
$localPropsPath = Join-Path $projectRoot "local.properties"
$sdkDirProp = "sdk.dir=$($androidSdkDir -replace '\\','/')"
Set-Content -Path $localPropsPath -Value $sdkDirProp -Encoding UTF8
Write-Host "Created local.properties with SDK path."

Write-Host "=== Android SDK and emulator setup complete! ==="
Write-Host "You can now run the app with: ./gradlew installDebug (or via Android Studio)."
