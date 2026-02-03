#!/bin/bash

# 🚀 Script de inicio rápido para Gama Field App
# Este script lanza el emulador y compila/instala la app

export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"
export PATH="$ANDROID_HOME/emulator:$ANDROID_HOME/platform-tools:$PATH"

echo "🎯 Gama Field App - Inicio Rápido"
echo "=================================="
echo ""

# Verificar si el emulador ya está corriendo
EMULATOR_RUNNING=$(adb devices 2>/dev/null | grep emulator | wc -l)

if [ $EMULATOR_RUNNING -eq 0 ]; then
    echo "📱 Iniciando emulador GamaPhone..."
    echo "   (Esto puede tardar 1-2 minutos la primera vez)"
    $ANDROID_HOME/emulator/emulator -avd GamaPhone > /tmp/gama-emulator.log 2>&1 &
    EMULATOR_PID=$!
    
    echo "⏳ Esperando que el emulador esté listo..."
    adb wait-for-device > /dev/null 2>&1
    
    # Esperar a que termine de bootear
    echo "⏳ Esperando boot completo..."
    while [ "$(adb shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" != "1" ]; do
        sleep 2
        echo -n "."
    done
    echo ""
    
    echo "✅ Emulador listo!"
else
    echo "✅ Emulador ya está corriendo"
fi

echo ""
echo "🔨 Compilando e instalando app..."
cd "$(dirname "$0")"
./gradlew installDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ App instalada exitosamente!"
    echo "🚀 Abriendo app en el emulador..."
    sleep 2
    adb shell am start -n com.gama.field/.MainActivity > /dev/null 2>&1
    
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "✨ ¡Listo! La app está corriendo"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "💡 Comandos útiles:"
    echo "   ./logs.sh     - Ver logs en tiempo real"
    echo "   adb devices   - Ver dispositivos conectados"
    echo ""
else
    echo ""
    echo "❌ Error al compilar/instalar la app"
    echo "Revisa los errores arriba"
fi
