#!/bin/bash

# 🛑 Script para detener todos los procesos de Android de forma segura
# Ejecuta esto antes de desconectar el SSD

export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

echo "🛑 Deteniendo todos los procesos de Android..."
echo ""

# 1. Detener emulador de forma limpia
echo "📱 Cerrando emulador..."
adb -s emulator-5554 emu kill > /dev/null 2>&1

# Esperar un poco
sleep 2

# 2. Matar servidor ADB
echo "🔌 Deteniendo servidor ADB..."
adb kill-server > /dev/null 2>&1

# 3. Buscar y matar procesos del emulador que queden
echo "🧹 Limpiando procesos restantes..."
pkill -f "qemu-system" > /dev/null 2>&1
pkill -f "emulator" > /dev/null 2>&1
pkill -f "crashpad_handler.*AndroidSDK" > /dev/null 2>&1

# Esperar que terminen
sleep 2

# 4. Detener Gradle daemon
echo "⚙️  Deteniendo Gradle daemon..."
cd "$(dirname "$0")"
./gradlew --stop > /dev/null 2>&1

# 5. Verificar que no queden procesos
echo ""
echo "🔍 Verificando procesos..."
REMAINING=$(ps aux | grep -E "(emulator|qemu|adb)" | grep -v grep | grep "AndroidSDK" | wc -l)

if [ $REMAINING -eq 0 ]; then
    echo "✅ Todos los procesos detenidos correctamente"
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "🔒 Ahora puedes expulsar el SSD de forma segura"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "Opciones para expulsar:"
    echo "  1. Finder → Click derecho en 'Nicolas' → Expulsar"
    echo "  2. Arrastrar el icono de 'Nicolas' a la papelera"
    echo "  3. Comando: diskutil unmount /Volumes/Nicolas"
    echo ""
else
    echo "⚠️  Aún hay algunos procesos corriendo:"
    ps aux | grep -E "(emulator|qemu|adb)" | grep -v grep | grep "AndroidSDK"
    echo ""
    echo "Puedes intentar cerrarlos manualmente o simplemente expulsar el SSD"
    echo "(macOS esperará a que terminen antes de desmontar)"
fi
