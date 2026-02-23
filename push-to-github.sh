#!/bin/bash

# 📤 Script para subir el proyecto a GitHub
# 
# INSTRUCCIONES:
# 1. Ve a https://github.com (inicia sesión con syneritgroup)
# 2. Click en "New repository" (botón verde)
# 3. Nombre: gama-field-app (o el que prefieras)
# 4. Descripción: Aplicación Android nativa para gestión en campo - Gama Diseños e Ingeniería
# 5. ✅ Public o Private (tú decides)
# 6. ❌ NO marques "Initialize with README" (ya tenemos código)
# 7. Click "Create repository"
# 8. Copia la URL que te da (https://github.com/syneritgroup/TU-REPO.git)
# 9. Ejecuta este script con la URL:
#    ./push-to-github.sh https://github.com/syneritgroup/TU-REPO.git

echo "📤 Subiendo Gama Field App a GitHub"
echo "===================================="
echo ""

if [ -z "$1" ]; then
    echo "❌ Error: Debes proporcionar la URL del repositorio"
    echo ""
    echo "Uso:"
    echo "  ./push-to-github.sh https://github.com/syneritgroup/TU-REPO.git"
    echo ""
    echo "Pasos:"
    echo "  1. Crea el repositorio en GitHub (syneritgroup)"
    echo "  2. Copia la URL del repositorio"
    echo "  3. Ejecuta: ./push-to-github.sh [URL]"
    exit 1
fi

REPO_URL="$1"

echo "📍 Repositorio: $REPO_URL"
echo "👤 Usuario configurado: $(git config user.name)"
echo "📧 Email configurado: $(git config user.email)"
echo ""

# Verificar que estamos en el directorio correcto
if [ ! -f "app/build.gradle.kts" ]; then
    echo "❌ Error: Debes ejecutar este script desde el directorio del proyecto"
    exit 1
fi

# Verificar que hay un commit
if ! git log -1 > /dev/null 2>&1; then
    echo "❌ Error: No hay commits. Algo salió mal."
    exit 1
fi

# Agregar el remote
echo "🔗 Conectando con el repositorio remoto..."
git remote add origin "$REPO_URL" 2>/dev/null || {
    echo "⚠️  Remote 'origin' ya existe. Actualizando URL..."
    git remote set-url origin "$REPO_URL"
}

# Mostrar info del remote
echo "✅ Remote configurado"
git remote -v
echo ""

# Hacer push
echo "⬆️  Subiendo código a GitHub..."
echo "   (Te pedirá tu usuario y token/contraseña de GitHub)"
echo ""

git push -u origin main

if [ $? -eq 0 ]; then
    echo ""
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo "✅ ¡Código subido exitosamente!"
    echo "━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━"
    echo ""
    echo "🌐 Ver en GitHub:"
    echo "   $REPO_URL"
    echo ""
    echo "💡 Para futuras actualizaciones:"
    echo "   git add ."
    echo "   git commit -m \"Descripción del cambio\""
    echo "   git push"
    echo ""
else
    echo ""
    echo "❌ Error al subir el código"
    echo ""
    echo "Posibles soluciones:"
    echo "  1. Verifica que la URL del repositorio sea correcta"
    echo "  2. Verifica que tengas permisos en el repositorio"
    echo "  3. Si pide contraseña, usa un Personal Access Token"
    echo "     (GitHub → Settings → Developer settings → Personal access tokens)"
    echo ""
fi
