# 02 · Instalación y configuración

## Requisitos observados

- Android Studio compatible con la cadena de Android Gradle Plugin (AGP) y Gradle declarada en el repositorio.
- Android SDK API 37 para `compileSdk` y `targetSdk`.
- Gradle JDK compatible con el wrapper y AGP del proyecto; no cambiar la versión por ensayo sin coordinar con el equipo.
- Emulador o dispositivo Android API 24 o superior.
- Internet durante la primera sincronización para descargar dependencias. La aplicación instalada no requiere conexión para el núcleo local.

Consulta `app/build.gradle.kts`, `gradle/libs.versions.toml` y `gradle/wrapper/gradle-wrapper.properties` para las versiones exactas. Evita copiar versiones de una guía antigua si el version catalog cambió.

## Abrir el proyecto

```bash
git clone https://github.com/Hernando-sys/RentaCuarto.git
```

En Android Studio: **File → Open** → seleccionar la carpeta que contiene `settings.gradle.kts` → sincronizar Gradle → seleccionar el módulo `app` → ejecutar la variante `debug`.

## Variantes e identificadores

- Aplicación normal: `com.rentacuarto`.
- Debug: `com.rentacuarto.debug` (por `applicationIdSuffix = ".debug"`).
- La fuente `app/src/debug/` contiene datos ficticios y no se compila en Release.
- El proyecto experimental anterior usó otro `applicationId`; Android no transfiere datos automáticamente entre identificadores distintos.

## Comandos de validación

```bash
# Windows
.\gradlew.bat clean assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleRelease

# Linux / macOS
./gradlew clean assembleDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest
./gradlew assembleRelease
```

Las pruebas instrumentadas requieren dispositivo/emulador detectado por `adb devices`. Los comandos no acreditan resultados hasta que se ejecutan y se guarda su salida.

## Problemas frecuentes

| Síntoma | Revisión |
|---|---|
| `SDK location not found` | Configurar Android SDK en Android Studio; no versionar `local.properties`. |
| AGP no compatible | Alinear Android Studio, AGP, Gradle y JDK a las versiones del proyecto. |
| Error de KSP/Room | Revisar `libs.versions.toml` y sincronización Kotlin/KSP/Room. |
| Error de migración | Conservar la base, revisar Logcat y verificar el esquema; no borrar datos como solución automática. |
| No aparecen datos ficticios | Instalar Debug y verificar si su base local está vacía. |
| Tests instrumentados no arrancan | Confirmar `adb devices` y que el dispositivo esté en estado `device`. |

## Datos y privacidad

Usa datos ficticios para QA y capturas. La configuración actual declara `allowBackup="false"` y las reglas legacy/Android 12+ excluyen los datos locales de backup y transferencia directa de dispositivo. Esto evita la restauración automática; no hay exportación/importación explícita en esta versión. Verifica el comportamiento real en Android antes de manejar datos reales y consulta `SECURITY.md`.

Registra la compilación y los resultados Android en `docs/08_GUIA_DE_PRUEBAS.md`.
