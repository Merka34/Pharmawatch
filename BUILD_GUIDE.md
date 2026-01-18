# 🏗️ GUÍA COMPLETA DE COMPILACIÓN - PHARMAWATCH

## Requisitos Previos

### Hardware
- **RAM**: Mínimo 4GB (recomendado 8GB)
- **Espacio en disco**: 5GB libre
- **Procesador**: Intel i5 o equivalente

### Software
- **JDK**: Versión 11 o superior
  - Windows: Descarga desde [java.com](https://www.java.com)
  - Mac: `brew install openjdk@11`
  - Linux: `sudo apt install openjdk-11-jdk`

- **Android Studio**: Versión 2024.1 o superior
  - Descarga desde [developer.android.com](https://developer.android.com/studio)

- **Git**: Para clonar repositorios si es necesario
  - Descarga desde [git-scm.com](https://git-scm.com)

- **Gradle**: 8.13.2 (incluido con el proyecto)

---

## Paso 1: Preparar el Entorno

### Windows

#### 1.1 Instalar JDK
```powershell
# Descarga JDK 11 desde Oracle
# Instala en C:\Program Files\Java\jdk-11

# Verifica la instalación
java -version
javac -version
```

#### 1.2 Configurar variables de entorno
```powershell
# Abre: Settings → System → Advanced system settings
# Variables de entorno → New
# JAVA_HOME = C:\Program Files\Java\jdk-11
```

#### 1.3 Descargar Android Studio
```powershell
# Descarga desde developer.android.com
# Instala en C:\Program Files\Android\Android Studio
# Ejecuta Android Studio
```

#### 1.4 Instalar Android SDK
```
Android Studio → Settings → Appearance & Behavior → System Settings → Android SDK

Marcar:
□ Android SDK Platform 34
□ Android SDK Platform 35
□ Android SDK Platform 36 (necesario)
□ Android Emulator
□ Android SDK Build-Tools 36
□ Google Play Services
```

### macOS

```bash
# Instalar JDK via Homebrew
brew install openjdk@11
brew link openjdk@11

# Verificar
java -version

# Instalar Android Studio
# Descargar desde developer.android.com
# O via Homebrew:
brew install android-studio
```

### Linux (Ubuntu/Debian)

```bash
# Instalar JDK
sudo apt update
sudo apt install openjdk-11-jdk

# Verificar
java -version
javac -version

# Instalar Android Studio
# Descargar desde developer.android.com
sudo apt-get install android-studio
```

---

## Paso 2: Configurar el Proyecto

### 2.1 Abrir proyecto en Android Studio

```
1. Abre Android Studio
2. File → Open
3. Navega a: C:\Users\[usuario]\AndroidStudioProjects\Pharmawatch
4. Presiona "Open"
```

### 2.2 Sync del Proyecto

Cuando abras el proyecto, Android Studio mostrará:
```
"Gradle files have changed since last project sync"
```

Presiona el botón azul:
```
[Sync Now]
```

Espera a que complete (puede tomar 5-10 minutos en primera vez).

### 2.3 Verificar Gradle

```bash
# En terminal (desde carpeta del proyecto)
./gradlew --version

# Salida esperada:
# Gradle 8.13.2
```

---

## Paso 3: Compilar el Proyecto

### Opción A: Desde Android Studio

```
1. Build → Build Bundle(s) / APK(s) → Build APK(s)
2. Espera a que compile (5-10 minutos)
3. Verás notificación: "Built successfully"
```

### Opción B: Desde Terminal (Recomendado)

#### Windows (PowerShell)
```powershell
# Navega a carpeta del proyecto
cd C:\Users\[usuario]\AndroidStudioProjects\Pharmawatch

# Compila
.\gradlew.bat build

# O compilar debug APK directamente
.\gradlew.bat assembleDebug
```

#### macOS/Linux
```bash
# Navega a carpeta del proyecto
cd ~/AndroidStudioProjects/Pharmawatch

# Dale permisos a gradlew
chmod +x gradlew

# Compila
./gradlew build

# O compilar debug APK directamente
./gradlew assembleDebug
```

### 3.1 Mensaje de Compilación Exitosa

Deberías ver algo como:
```
BUILD SUCCESSFUL in 4m 23s
```

Si ves `BUILD FAILED`, revisa los errores en rojo.

---

## Paso 4: Instalar en Dispositivo

### Opción A: Dispositivo Físico

#### 4.1 Preparar dispositivo
```
1. Conecta teléfono por USB
2. En el teléfono:
   - Settings → About Phone
   - Toca "Build Number" 7 veces
   - Settings → Developer Options
   - Activa "USB Debugging"
3. En computadora: Acepta el diálogo de confianza
4. Verifica conexión: adb devices
```

#### 4.2 Instalar APK
```bash
# Desde terminal
./gradlew installDebug

# O desde Android Studio
Run → Run 'app'
```

### Opción B: Emulador

#### 4.1 Crear emulador
```
Android Studio → Tools → Device Manager → Create Device

Selecciona:
- Phone 6 (o similar)
- Android 15 (API 35) mínimo

Presiona "Create"
```

#### 4.2 Iniciar emulador
```
Device Manager → Botón Play (▶) junto al emulador
# Espera a que arranque completamente (2-3 minutos)
```

#### 4.3 Instalar app
```bash
# Desde terminal
./gradlew installDebug

# O desde Android Studio
Run → Run 'app' → Selecciona emulador
```

---

## Paso 5: Resolver Errores Comunes

### Error: "SDK not found"
```
Solución:
1. Android Studio → Settings → Languages & Frameworks → Android SDK
2. Instala API level 36
3. SDK Tools → Android SDK Build-Tools 36
4. Presiona "Apply" y "OK"
5. Sync del proyecto
```

### Error: "Gradle Sync failed"
```
Solución:
./gradlew clean
./gradlew sync
```

### Error: "compileSdk not found"
```
En app/build.gradle.kts, cambia:
compileSdk {
    version = release(36)
}

Por:
compileSdk = 36
```

### Error: "Kotlin not found"
```
Solución:
1. Limpia el proyecto
./gradlew clean

2. Invalida caches
File → Invalidate Caches → Invalidate and Restart

3. Sync nuevamente
```

### Error: "kapt not found"
```
Asegúrate que plugins incluye:
alias(libs.plugins.kotlin.kapt)

En build.gradle.kts
```

### Error: "Method getDependencies() not found"
```
Solución:
./gradlew clean build --refresh-dependencies
```

### Error: "Target API 36 not available"
```
Solución:
1. Abre SDK Manager
2. Instala Android 15 (API level 36)
3. Instala Build Tools 36
4. Sync proyecto
```

---

## Paso 6: Verificar Instalación

### Desde Android Studio
```
1. Abre Logcat (View → Tool Windows → Logcat)
2. Instala app: Run → Run 'app'
3. Deberías ver:
   "Installation successful"
```

### Desde Terminal
```bash
adb devices                    # Ve dispositivos conectados
adb shell pm list packages | grep pharmawatch  # Verifica instalación
adb logcat | grep pharmawatch  # Ve logs de la app
```

### En el dispositivo
```
1. Abre lista de apps
2. Busca "Pharmawatch"
3. Toca para abrir
4. Deberías ver MainActivity vacía (sin medicamentos)
```

---

## Paso 7: Build Variants

### Debug (Recomendado para desarrollo)
```bash
./gradlew assembleDebug
# Genera: app/build/outputs/apk/debug/app-debug.apk
```

### Release (Para distribución)
```bash
./gradlew assembleRelease
# Requiere keystore (firma)
# Genera: app/build/outputs/apk/release/app-release.apk
```

### Clean Build (Si tienes problemas)
```bash
./gradlew clean
./gradlew build
```

---

## Paso 8: Configuración Avanzada

### Aumentar memoria de Gradle
```properties
# En gradle.properties, agrega/modifica:
org.gradle.jvmargs=-Xmx2048m -XX:MaxPermSize=512m
```

### Habilitar offline mode
```bash
# Descarga todas las dependencias primero
./gradlew build --offline
```

### Build con logging detallado
```bash
./gradlew build --info
./gradlew build --debug  # Muy verboso
```

---

## Paso 9: Ciclo de Desarrollo

### Hacer cambios en código

#### 1. Modifica archivo Kotlin
```kotlin
// Ejemplo: cambiar un String en MainActivity.kt
val nuevaTitulo = "Mi App"
```

#### 2. Rebuild incrementales
```bash
# Opción A: Compile rápida
./gradlew assembleDebug

# Opción B: Compile limpia
./gradlew clean assembleDebug

# Opción C: Desde Android Studio
Ctrl+F9 (Windows) o Cmd+B (Mac)
```

#### 3. Instalar nuevamente
```bash
./gradlew installDebug

# O presiona Run en Android Studio
```

### Hot Reload (cambios rápidos)
```
Si solo cambias UI:
Android Studio → Build → Rerun app
Ctrl+F10
```

---

## Paso 10: Publicación (Opcional)

### Crear firma (keystore)

```bash
# Windows
keytool -genkey -v -keystore C:\mykeys\pharmawatch.jks -keyalg RSA -keysize 2048 -validity 10000 -alias pharmawatch

# macOS/Linux
keytool -genkey -v -keystore ~/mykeys/pharmawatch.jks -keyalg RSA -keysize 2048 -validity 10000 -alias pharmawatch
```

### Compilar APK firmado
```bash
./gradlew assembleRelease -P"store=C:\mykeys\pharmawatch.jks" -P"storePass=mypassword" -P"keyPass=mypassword"
```

---

## Troubleshooting Avanzado

### Logcat para debugging
```bash
# Ver solo errores
adb logcat | grep ERROR

# Ver solo la app
adb logcat | grep pharmawatch

# Guardar en archivo
adb logcat > logcat.txt
```

### Desinstalar app completamente
```bash
adb uninstall com.booblitic.pharmawatch
./gradlew installDebug
```

### Reset de Android Studio
```
File → Invalidate Caches → Invalidate and Restart
```

### Limpiar caché de Gradle
```bash
# Windows
rmdir /S %USERPROFILE%\.gradle

# macOS/Linux
rm -rf ~/.gradle
```

---

## Optimizaciones de Build

### Gradle Daemon (acelera compilación)
```properties
# gradle.properties
org.gradle.daemon=true
org.gradle.parallel=true
```

### Build cache
```bash
./gradlew build --build-cache
```

### Compilación paralela
```properties
org.gradle.parallel=true
org.gradle.workers.max=4  # Ajusta al número de cores
```

---

## CI/CD (Opcional)

### GitHub Actions ejemplo
```yaml
name: Build

on: [push, pull_request]

jobs:
  build:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - name: Set up JDK 11
        uses: actions/setup-java@v2
        with:
          java-version: '11'
      - name: Build
        run: ./gradlew build
```

---

## Checklist de Compilación

- [ ] JDK 11+ instalado
- [ ] Android Studio actualizado
- [ ] SDK Android 36 instalado
- [ ] Proyecto abierto en Android Studio
- [ ] Gradle sync completado
- [ ] `./gradlew build` sin errores
- [ ] APK generado
- [ ] Dispositivo/emulador conectado
- [ ] `./gradlew installDebug` exitoso
- [ ] App abierta sin crashes

---

## Tiempo Estimado

| Tarea | Tiempo |
|-------|--------|
| Instalar JDK | 10 min |
| Instalar Android Studio | 20 min |
| Descargar SDK | 15 min |
| Abrir proyecto | 2 min |
| Sync Gradle (primera vez) | 10 min |
| Compilar | 5 min |
| Instalar en dispositivo | 2 min |
| **Total** | **~60 minutos** |

*En compilaciones posteriores (5-10 minutos)*

---

## Soporte

Si tienes problemas:

1. Revisa [QUICK_START.md](QUICK_START.md)
2. Revisa la sección de errores arriba
3. Busca en [Stack Overflow](https://stackoverflow.com) con el error exacto
4. Consulta [Android Studio Docs](https://developer.android.com/studio/build)

---

**¡Listo para compilar! 🚀**
