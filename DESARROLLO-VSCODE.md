# 🚀 Guía Rápida - Desarrollo desde VS Code

## ✅ Configuración Completada

Tu entorno de desarrollo Android en Kotlin está **100% configurado** para trabajar desde VS Code.

### 📍 Ubicaciones Importantes

- **Android SDK**: `/Volumes/Nicolas/Mac/DataApps/AndroidSDK` (en tu SSD)
- **Proyecto**: `/Users/nicolasramirez/Desktop/SynerIT/GamaDisenosIngenieria/gama-android-kotlin`
- **Emulador**: GamaPhone (Android 34 - Pixel 5)

---

## 🎯 Cómo Desarrollar

### Método 1: Scripts Rápidos (Recomendado) 🔥

Desde la terminal en VS Code (en el directorio del proyecto):

```bash
# Opción TODO-EN-UNO: Iniciar emulador + compilar + instalar + ejecutar
./run.sh

# O paso por paso:
./build.sh          # Solo compilar
./clean.sh          # Limpiar build
./logs.sh           # Ver logs en tiempo real
```

### Método 2: Comandos Gradle

```bash
# Compilar
./gradlew assembleDebug

# Instalar en emulador
./gradlew installDebug

# Limpiar proyecto
./gradlew clean
```

### Método 3: Comandos Personalizados en Terminal

Agrega esto a tu `~/.zshrc`:

```bash
source /Users/nicolasramirez/Desktop/SynerIT/GamaDisenosIngenieria/.zshrc_android
```

Luego reinicia la terminal y tendrás comandos como:
- `start-emulator` - Inicia el emulador
- `run-gama` - Compila, instala y ejecuta
- `build-gama` - Solo compila
- `install-gama` - Solo instala
- `logs-gama` - Ver logs
- `gama-android` - Ir al proyecto

---

## 🛠️ Flujo de Trabajo Típico

### Primera Vez (al abrir VS Code)

1. Abre el proyecto en VS Code:
   ```bash
   code /Users/nicolasramirez/Desktop/SynerIT/GamaDisenosIngenieria/gama-android-kotlin
   ```

2. Abre una terminal integrada (⌃ + `)

3. Ejecuta:
   ```bash
   ./run.sh
   ```

4. ¡Listo! El emulador se abrirá y la app se instalará automáticamente.

### Durante el Desarrollo

1. **Edita archivos Kotlin** en VS Code
   - Autocompletado funciona ✅
   - IntelliSense funciona ✅
   - Navegación de código funciona ✅

2. **Para probar cambios**, ejecuta:
   ```bash
   ./run.sh
   ```
   O si el emulador ya está abierto:
   ```bash
   ./gradlew installDebug
   ```

3. **Para ver logs mientras pruebas**:
   ```bash
   ./logs.sh
   ```

---

## 📱 Comandos del Emulador

```bash
# Ver dispositivos conectados
adb devices

# Instalar APK manualmente
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Abrir la app
adb shell am start -n com.gama.field/.MainActivity

# Ver logs
adb logcat

# Reiniciar el emulador
adb reboot

# Captura de pantalla
adb exec-out screencap -p > screenshot.png
```

---

## 🎨 Estructura del Código

```
app/src/main/java/com/gama/field/
├── MainActivity.kt              # Activity principal
├── data/
│   ├── dao/                     # Acceso a datos
│   ├── database/                # Base de datos Room
│   ├── model/                   # Modelos
│   └── repository/              # Repositorios
├── navigation/                  # Navegación Compose
├── ui/
│   ├── components/              # Componentes reutilizables
│   ├── screens/                 # Pantallas
│   └── theme/                   # Tema y colores
```

---

## 🔧 Tareas Comunes

### Agregar una nueva pantalla

1. Crea el archivo en `ui/screens/nombrePantalla/`
2. Crea el ViewModel correspondiente
3. Agrega la ruta en `navigation/Screen.kt`
4. Agrega el composable en `navigation/AppNavigation.kt`

### Agregar una nueva entidad de BD

1. Crea el modelo en `data/model/`
2. Crea el DAO en `data/dao/`
3. Actualiza `AppDatabase.kt` con la nueva entidad
4. Crea el Repository en `data/repository/`

### Cambiar colores/tema

Edita: `ui/theme/Color.kt` y `ui/theme/Theme.kt`

---

## 🐛 Troubleshooting

### El emulador no inicia
```bash
# Ver emuladores disponibles
$ANDROID_HOME/emulator/emulator -list-avds

# Iniciar manualmente
$ANDROID_HOME/emulator/emulator -avd GamaPhone
```

### Gradle no encuentra el SDK
```bash
# Verificar que la variable esté configurada
echo $ANDROID_HOME

# Debe mostrar: /Volumes/Nicolas/Mac/DataApps/AndroidSDK
```

### Build falla
```bash
# Limpiar y reconstruir
./clean.sh
./build.sh
```

### VS Code no reconoce Kotlin
1. Reinstala la extensión: `Kotlin Language`
2. Recarga la ventana: ⌘ + Shift + P → "Reload Window"

---

## 📦 APK de Producción

Para generar un APK optimizado (release):

```bash
./gradlew assembleRelease
```

El APK estará en: `app/build/outputs/apk/release/`

---

## 💡 Tips

1. **Hot Reload no existe en Android nativo** - tienes que reinstalar la app para ver cambios
2. **Gradle puede ser lento la primera vez** - descarga dependencias
3. **El emulador consume recursos** - ciérralo cuando no lo uses
4. **Usa logs para debuggear** - `./logs.sh` es tu amigo
5. **ADB es poderoso** - aprende sus comandos

---

## 🎓 Recursos Útiles

- [Jetpack Compose Docs](https://developer.android.com/jetpack/compose)
- [Kotlin Docs](https://kotlinlang.org/docs/home.html)
- [Android Developer](https://developer.android.com/)
- [Room Database](https://developer.android.com/training/data-storage/room)

---

¡Todo listo para desarrollar! 🚀
