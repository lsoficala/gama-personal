#!/bin/bash

# Script para compilar la app sin instalar

export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

echo "🔨 Compilando Gama Field App..."
cd "$(dirname "$0")"
./gradlew assembleDebug

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Compilación exitosa!"
    echo "📦 APK ubicado en: app/build/outputs/apk/debug/app-debug.apk"
else
    echo ""
    echo "❌ Error en la compilación"
fi
