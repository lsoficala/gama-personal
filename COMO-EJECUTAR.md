# 🚀 Cómo Ejecutar la App Gama Field

## 📍 Tu Configuración Detectada

- ✅ Android Studio instalado en: `/Volumes/Nicolas/Mac/Apps/Android Studio.app` (SSD)
- ✅ Android SDK en: `/Volumes/Nicolas/Mac/AndroidStudio/`
- ✅ Emulador disponible: **Medium_Phone_API_36.1**

---

## Método 1: Desde Android Studio (Recomendado)

### Paso 1: Abrir Android Studio
```bash
# Desde terminal
open -a "/Volumes/Nicolas/Mac/Apps/Android Studio.app"

# O con el alias (después de reiniciar terminal)
android-studio
```

O simplemente busca "Android Studio" en Spotlight (⌘ + Espacio)

### Paso 2: Abrir el Proyecto
1. En la pantalla de bienvenida, click en **"Open"**
2. Navega a:
   ```
   /Users/nicolasramirez/Desktop/SynerIT/Gama diseños e ingeniería/gama-android-kotlin
   ```
3. Click en **"Open"**

### Paso 3: Configurar el SDK
Cuando se abra el proyecto:

1. Ve a **File → Project Structure** (o presiona ⌘ + ;)
2. En "SDK Location", configura:
   ```
   /Volumes/Nicolas/Mac/AndroidStudio
   ```
3. Click **"Apply"** y luego **"OK"**

### Paso 4: Sincronizar Gradle
- Android Studio automáticamente sincronizará Gradle
- Espera a que termine (verás una barra de progreso abajo)
- Si no inicia automático, click en el ícono 🐘 (Sync Project with Gradle Files)

### Paso 5: Iniciar el Emulador
1. Click en el menú desplegable del dispositivo (arriba a la derecha)
2. Selecciona **"Medium_Phone_API_36.1"**
3. Si no aparece, click en **"Device Manager"** y inicia el emulador desde ahí

### Paso 6: Ejecutar la App
1. Click en el botón verde ▶️ **Run** (o presiona ⌃ + R)
2. La app se compilará e instalará en el emulador
3. ¡Listo! 🎉

---

## Método 2: Desde la Terminal

### Paso 1: Configurar Variables de Entorno
Abre tu terminal y ejecuta:

```bash
# Navegar al proyecto
cd "/Users/nicolasramirez/Desktop/SynerIT/Gama diseños e ingeniería/gama-android-kotlin"

# Configurar ANDROID_HOME (necesario para Gradle)
export ANDROID_HOME="/Volumes/Nicolas/Mac/AndroidStudio"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"
```

### Paso 2: Iniciar el Emulador (en otra pestaña de terminal)
```bash
/Volumes/Nicolas/Mac/AndroidStudio/emulator/emulator -avd Medium_Phone_API_36.1
```

**Deja esta terminal abierta** - el emulador se ejecutará aquí

### Paso 3: Compilar e Instalar la App (en la terminal principal)
```bash
# Compilar el proyecto
./gradlew assembleDebug

# Instalar en el emulador
./gradlew installDebug

# O hacer todo en un comando:
./gradlew installDebug
```

### Paso 4: Abrir la App
Una vez instalada, busca "Gama Field App" en el emulador y ábrela.

---

## ⚡ Atajo Rápido (Script)

Puedes crear un script para lanzar todo de una vez:

```bash
# Crear el script
cat > ~/launch-gama-app.sh << 'EOF'
#!/bin/bash

# Configurar Android SDK
export ANDROID_HOME="/Volumes/Nicolas/Mac/AndroidStudio"
export PATH="$ANDROID_HOME/platform-tools:$ANDROID_HOME/emulator:$PATH"

# Iniciar emulador en segundo plano
/Volumes/Nicolas/Mac/AndroidStudio/emulator/emulator -avd Medium_Phone_API_36.1 &

# Esperar a que el emulador esté listo
echo "Esperando a que el emulador inicie..."
adb wait-for-device

# Compilar e instalar la app
cd "/Users/nicolasramirez/Desktop/SynerIT/Gama diseños e ingeniería/gama-android-kotlin"
./gradlew installDebug

echo "✅ App instalada! Búscala en el emulador como 'Gama Field App'"
EOF

# Dar permisos de ejecución
chmod +x ~/launch-gama-app.sh
```

Luego simplemente ejecuta:
```bash
~/launch-gama-app.sh
```

---

## 🐛 Solución de Problemas

### Error: "SDK not found"
En `local.properties` (crear si no existe), agrega:
```properties
sdk.dir=/Volumes/Nicolas/Mac/AndroidStudio
```

### Error: "Gradle sync failed"
```bash
cd "/Users/nicolasramirez/Desktop/SynerIT/Gama diseños e ingeniería/gama-android-kotlin"
./gradlew clean
./gradlew build
```

### El emulador no aparece en Android Studio
1. Abre **Tools → Device Manager**
2. Si no aparece el emulador, créalo:
   - Click en **"Create Device"**
   - Selecciona un teléfono (ej: Pixel 7)
   - Selecciona **API 36 (Android 14)**
   - Click **"Finish"**

### Ver logs de la app
```bash
# Mientras la app está corriendo
/Volumes/Nicolas/Mac/AndroidStudio/platform-tools/adb logcat | grep Gama
```

---

## 📱 Primera Vez que Ejecutes

La primera compilación puede tardar **5-10 minutos** porque:
- Gradle descarga dependencias
- Se compila todo el código Kotlin
- Se generan archivos de Room Database

Las siguientes veces serán **mucho más rápidas** (30-60 segundos).

---

## 💡 Recomendaciones

1. **Usa Android Studio** - Es más fácil y visual
2. **Mantén el emulador abierto** entre compilaciones para ahorrar tiempo
3. **Usa Hot Reload** - Los cambios en Compose se reflejan casi instantáneamente
4. **Instala Android Studio en el SSD** - Para mejor rendimiento

---

## 🎯 Resumen Rápido

```bash
# 1. Abrir Android Studio
open -a "Android Studio"

# 2. Abrir el proyecto:
#    File → Open → Seleccionar carpeta "gama-android-kotlin"

# 3. Configurar SDK:
#    File → Project Structure → SDK Location → /Volumes/Nicolas/Mac/AndroidStudio

# 4. Click en ▶️ Run

# ¡Eso es todo! 🚀
```

---

**¿Problemas?** Avísame y te ayudo a resolverlos paso a paso.
