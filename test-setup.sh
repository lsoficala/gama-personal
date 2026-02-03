#!/bin/bash

# 🎯 TEST RÁPIDO - Verifica que todo esté configurado

echo "🔍 Verificando Configuración Android..."
echo ""

# 1. Android SDK
if [ -d "/Volumes/Nicolas/Mac/DataApps/AndroidSDK" ]; then
    echo "✅ Android SDK encontrado en SSD"
else
    echo "❌ Android SDK NO encontrado"
    exit 1
fi

# 2. ANDROID_HOME
export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"
echo "✅ ANDROID_HOME configurado: $ANDROID_HOME"

# 3. Platform Tools
if [ -f "$ANDROID_HOME/platform-tools/adb" ]; then
    echo "✅ ADB disponible"
else
    echo "❌ ADB NO encontrado"
    exit 1
fi

# 4. Emulador
if [ -f "$ANDROID_HOME/emulator/emulator" ]; then
    echo "✅ Emulador instalado"
else
    echo "❌ Emulador NO encontrado"
    exit 1
fi

# 5. AVD
AVD_COUNT=$($ANDROID_HOME/cmdline-tools/latest/bin/avdmanager list avd | grep "Name: GamaPhone" | wc -l)
if [ $AVD_COUNT -gt 0 ]; then
    echo "✅ Emulador virtual 'GamaPhone' creado"
else
    echo "⚠️  AVD 'GamaPhone' no encontrado"
fi

# 6. Java
if command -v java &> /dev/null; then
    JAVA_VERSION=$(java -version 2>&1 | head -n 1)
    echo "✅ Java instalado: $JAVA_VERSION"
else
    echo "❌ Java NO encontrado"
    exit 1
fi

# 7. Gradle
cd "$(dirname "$0")"
if [ -f "./gradlew" ]; then
    echo "✅ Gradle wrapper presente"
    GRADLE_VERSION=$(./gradlew --version 2>&1 | grep "Gradle" | head -n 1)
    echo "   $GRADLE_VERSION"
else
    echo "❌ Gradle wrapper NO encontrado"
    exit 1
fi

# 8. Proyecto
if [ -f "app/build.gradle.kts" ]; then
    echo "✅ Proyecto Android configurado"
else
    echo "❌ build.gradle.kts NO encontrado"
    exit 1
fi

echo ""
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo "🎉 TODO ESTÁ LISTO PARA DESARROLLAR"
echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
echo ""
echo "Próximos pasos:"
echo "1. Ejecuta: ./run.sh"
echo "2. O lee: DESARROLLO-VSCODE.md"
echo ""
