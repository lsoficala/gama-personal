#!/bin/bash

# Script para limpiar el proyecto

export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"

echo "🧹 Limpiando proyecto..."
cd "$(dirname "$0")"
./gradlew clean

if [ $? -eq 0 ]; then
    echo ""
    echo "✅ Proyecto limpiado exitosamente"
    echo "Ahora puedes hacer un build limpio con ./build.sh"
else
    echo ""
    echo "❌ Error al limpiar el proyecto"
fi
