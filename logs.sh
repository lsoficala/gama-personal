#!/bin/bash

# Script para ver logs de la app en tiempo real

export ANDROID_HOME="/Volumes/Nicolas/Mac/DataApps/AndroidSDK"
export PATH="$ANDROID_HOME/platform-tools:$PATH"

echo "📋 Mostrando logs de Gama Field App..."
echo "Presiona Ctrl+C para salir"
echo ""

# Limpiar el buffer de logcat primero
adb logcat -c

# Mostrar solo logs de la app y errores
adb logcat | grep -E "(GamaField|com.gama.field)" --color=always
