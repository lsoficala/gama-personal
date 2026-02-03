# Gama Field App - Android Kotlin

Aplicación nativa Android para gestión en campo de **Gama Diseños e Ingeniería**.

## 🚀 Tecnologías Utilizadas

- **Lenguaje**: Kotlin
- **UI Framework**: Jetpack Compose
- **Arquitectura**: MVVM (Model-View-ViewModel)
- **Base de Datos**: Room (SQLite)
- **Navegación**: Jetpack Navigation Compose
- **Compilación**: Gradle con Kotlin DSL

## 📱 Funcionalidades

### ✅ Implementadas

1. **Pantalla Principal (Home)**
   - Cards de navegación para Inventario y Usuarios
   - Botón de sincronización (placeholder)
   - Tema con colores de marca Gama

2. **Inventario de Red**
   - Formulario completo con todos los campos
   - Validación de campos obligatorios
   - Guardado local en base de datos Room
   - Campos: Fecha, Nodo, Contrato, Municipio, Sector, Subestación, Código Línea, Estructura, Descripción, Latitud, Longitud, Material, Observaciones

3. **Usuarios**
   - Formulario de registro de clientes
   - Radio buttons para Acometida (M/T/B) y Tipo Servicio (R/C/I)
   - Checkboxes para Fases (A/B/C/N)
   - Guardado local en base de datos
   - Campos: Código Usuario, Dirección, Contador, Marca, Carga, etc.

4. **Almacenamiento Local**
   - Base de datos Room para persistencia
   - Repositorios para acceso a datos
   - Flow para observar cambios en tiempo real

## 🏗️ Estructura del Proyecto

```
app/src/main/java/com/gama/field/
├── MainActivity.kt              # Activity principal
├── data/
│   ├── dao/                     # Data Access Objects
│   │   ├── InventoryDao.kt
│   │   └── UserDao.kt
│   ├── database/
│   │   └── AppDatabase.kt       # Base de datos Room
│   ├── model/                   # Modelos de datos
│   │   ├── InventoryItem.kt
│   │   └── User.kt
│   └── repository/              # Repositorios
│       ├── InventoryRepository.kt
│       └── UserRepository.kt
├── navigation/
│   ├── AppNavigation.kt         # Configuración de navegación
│   └── Screen.kt                # Definición de rutas
├── ui/
│   ├── components/              # Componentes reutilizables
│   │   ├── ActionCard.kt
│   │   └── FormComponents.kt
│   ├── screens/
│   │   ├── home/
│   │   │   ├── HomeScreen.kt
│   │   │   └── HomeViewModel.kt
│   │   ├── inventory/
│   │   │   ├── InventoryScreen.kt
│   │   │   └── InventoryViewModel.kt
│   │   └── users/
│   │       ├── UsersScreen.kt
│   │       └── UsersViewModel.kt
│   └── theme/                   # Tema de la app
│       ├── Color.kt
│       ├── Theme.kt
│       └── Type.kt
```

## 🎨 Tema y Colores

Los colores están basados en la marca **Gama Diseños e Ingeniería**:

- **Primary**: Azul `#1A699D`
- **Secondary**: Verde `#78B23F`
- **Accent**: Gris Oscuro `#4A565E`

El tema soporta modo claro y oscuro automático.

## 🔧 Cómo Compilar y Ejecutar

### ✅ Configuración Completada

El proyecto está **100% configurado** para desarrollar desde VS Code.

### Requisitos (Ya instalados)

- ✅ JDK 21
- ✅ Android SDK 34 (en `/Volumes/Nicolas/Mac/DataApps/AndroidSDK`)
- ✅ Gradle 9.0
- ✅ Emulador Android (GamaPhone)
- ✅ VS Code con extensiones de Kotlin y Java

### 🚀 Inicio Rápido

**Desde VS Code Terminal:**

```bash
# Opción más simple (todo en uno)
./run.sh

# O verificar configuración primero
./test-setup.sh
```

### Scripts Disponibles

- `./run.sh` - Inicia emulador + compila + instala + ejecuta
- `./build.sh` - Solo compila la app
- `./clean.sh` - Limpia el proyecto
- `./logs.sh` - Ver logs en tiempo real
- `./test-setup.sh` - Verifica configuración

**📖 Lee la guía completa en:** [DESARROLLO-VSCODE.md](DESARROLLO-VSCODE.md)

### Pasos Manuales (alternativa)

1. Abre el proyecto en Android Studio
2. Espera a que Gradle sincronice las dependencias
3. Conecta un dispositivo Android o inicia un emulador
4. Click en **Run** (▶️) o presiona `Shift + F10`

### Configuración de Gradle

El proyecto ya está configurado con:
- Kotlin 1.9.20
- Compose BOM 2023.10.01
- Room 2.6.1
- Navigation Compose 2.7.6

## 📦 Dependencias Principales

```kotlin
// Jetpack Compose
implementation("androidx.compose.material3:material3")
implementation("androidx.compose.material:material-icons-extended")

// Room Database
implementation("androidx.room:room-runtime:2.6.1")
implementation("androidx.room:room-ktx:2.6.1")
ksp("androidx.room:room-compiler:2.6.1")

// Navigation
implementation("androidx.navigation:navigation-compose:2.7.6")

// Gson
implementation("com.google.code.gson:gson:2.10.1")
```

## 🚧 Próximas Mejoras

- [ ] Pantalla de "Mis Registros" para ver datos guardados
- [ ] Implementar sincronización con servidor
- [ ] Agregar permisos de ubicación para captura de GPS
- [ ] Exportación de datos a CSV/Excel
- [ ] Captura de fotos para inventario
- [ ] Login y autenticación de usuarios
- [ ] Modo offline completo

## 📝 Notas de Migración

Esta app fue migrada desde **React Native/Expo** (TypeScript) a **Android nativo en Kotlin**.

### Cambios principales:
- AsyncStorage → Room Database
- React Navigation → Jetpack Navigation Compose
- React Native Components → Jetpack Compose
- TypeScript → Kotlin

### Ventajas de la migración:
- ✅ Mejor rendimiento nativo
- ✅ Acceso directo a APIs de Android
- ✅ Menor tamaño de APK
- ✅ No depende de Expo/Metro bundler
- ✅ Compilación más rápida

## 🐛 Troubleshooting

### Error de compilación de Gradle
```bash
./gradlew clean
./gradlew build
```

### Room no genera código
Asegúrate de que KSP esté configurado correctamente en `build.gradle.kts`

## 📄 Licencia

© 2026 Gama Diseños e Ingeniería - Todos los derechos reservados

---

**Desarrollado con ❤️ usando Kotlin & Jetpack Compose**
