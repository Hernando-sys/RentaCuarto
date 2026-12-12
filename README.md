# RentaCuarto

**Aplicación Android local para administrar propiedades residenciales, habitaciones, inquilinos, contratos y movimientos económicos de alquiler.**

Versión Android declarada: **1.1.0** (`versionCode=4`). Este ZIP es el paquete de cierre documental **1.2.0**, construido sobre el commit `16beb980d9a2ad025af53cbeee97cebb5b21b531` de `main`. Estado de validación: **pendiente de ejecución y acreditación de QA Android**.

Proyecto académico de Desarrollo de Sistemas Móviles · UNMSM · Facultad de Ingeniería de Sistemas e Informática · 2026.

## Alcance actual

RentaCuarto está dirigida a un único actor operativo: el propietario/administrador. El inquilino es un dato del contrato; no tiene cuenta ni sesión dentro de la aplicación. El producto funciona localmente con Room/SQLite y no requiere un servidor ni conexión permanente a Internet.

La versión 1.1.0 mantiene el alcance y contiene los módulos de Inicio, Alertas, Propiedades, Habitaciones, Inquilinos, Contratos y Finanzas. Finanzas incluye pantallas para rentas, cargos, abonos, garantías, gastos e informes. La existencia de esas pantallas y clases no equivale a que los requisitos estén probados o aceptados.

## Estado de calidad conocido

- Código Android en Kotlin, Jetpack Compose y Material 3.
- Room/SQLite, diez entidades, diez DAO y esquema Room versión 4.
- Migraciones incrementales declaradas: 1→2, 2→3 y 3→4. `exportSchema=true` y KSP configurado; se incluye el snapshot Room v4 en `app/schemas/com.rentacuarto.data.local.RentaCuartoDatabase/4.json`. No se incluyen snapshots históricos v1–v3 y KSP no pudo volver a ejecutarse durante este cierre.
- Reglas de negocio centralizadas principalmente en repositorios y utilidades.
- Pruebas unitarias e instrumentadas incluidas en el repositorio.
- **No se encontró evidencia de ejecución completa de `assembleDebug`, `assembleRelease`, pruebas unitarias y pruebas instrumentadas en un entorno Android.**
- **La política de respaldo se cambió:** `android:allowBackup="false"` y las reglas XML excluyen los datos de la app en backup en nube y transferencia directa entre dispositivos. Esto desactiva la restauración automática del sistema; todavía falta probarlo en Android.
- La trazabilidad vigente se define en `docs/06_TRAZABILIDAD_RF.md` y `docs/16_TRAZABILIDAD_RNF.md`. Los flujos RF tienen código encontrado, pero no se consideran aceptados hasta ejecutar sus pruebas.

## Inicio rápido

1. Clona el repositorio: `git clone https://github.com/Hernando-sys/RentaCuarto.git`.
2. Abre en Android Studio la carpeta que contiene `settings.gradle.kts`.
3. Sincroniza Gradle con el JDK compatible con la versión de AGP y Gradle declarada en el proyecto.
4. Instala el SDK Android correspondiente a `compileSdk` (37) y crea un emulador o conecta un dispositivo con API 24 o superior.
5. Ejecuta primero Debug. La variante Debug utiliza el identificador `com.rentacuarto.debug` y puede cargar datos ficticios desde `app/src/debug/`.

El workflow `.github/workflows/android-ci.yml` automatiza `test`, `assembleDebug`, `assembleRelease` y pruebas instrumentadas en emulador API 35. Su definición se incluye en este paquete, pero no existe todavía una ejecución de GitHub Actions acreditada.

Comandos orientativos:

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

Estos comandos son instrucciones, **no resultados aprobados**. Registrar salida, fecha, entorno y evidencias en `docs/08_GUIA_DE_PRUEBAS.md`.

## Estructura

```text
RentaCuarto/
├── app/src/main/java/com/rentacuarto/
│   ├── MainActivity.kt
│   ├── navigation/             # Routes y NavHost
│   ├── ui/                     # Compose, ViewModels y tema
│   ├── data/local/              # Room, entidades y DAO
│   ├── data/repository/         # Reglas, consultas y transacciones
│   └── util/                    # Dinero, fechas y periodos
├── app/src/debug/               # Datos ficticios solo para Debug
├── app/src/test/                # Pruebas unitarias
├── app/src/androidTest/         # Pruebas en dispositivo/emulador
├── docs/                        # Especificación, trazabilidad y QA
├── BACKLOG.md                   # Product Backlog
├── CONTEXT.md                   # Glosario breve del dominio
├── CHANGELOG.md
├── CONTRIBUTING.md
└── SECURITY.md
```

## Documentación principal

Comienza por [`docs/INDICE.md`](docs/INDICE.md). Documentos de referencia:

- [`BACKLOG.md`](BACKLOG.md): historias, aceptación, prioridad, dependencias y tareas técnicas.
- [`docs/06_TRAZABILIDAD_RF.md`](docs/06_TRAZABILIDAD_RF.md): catálogo original RF01–RF22 y estado contrastado con el código.
- [`docs/16_TRAZABILIDAD_RNF.md`](docs/16_TRAZABILIDAD_RNF.md): redacción original RNF01–RNF16 y evidencia necesaria.
- [`docs/05_REGLAS_DE_NEGOCIO.md`](docs/05_REGLAS_DE_NEGOCIO.md): RN01–RN18.
- [`docs/03_ARQUITECTURA.md`](docs/03_ARQUITECTURA.md): arquitectura realmente presente en el código.
- [`docs/17_AUDITORIA_INTEGRAL.md`](docs/17_AUDITORIA_INTEGRAL.md): auditoría del cierre anterior 1.1.0; sus resultados históricos no sustituyen el estado actual.
- [`docs/18_AUDITORIA_CIERRE_1.2.0.md`](docs/18_AUDITORIA_CIERRE_1.2.0.md): auditoría de este paquete, archivos intervenidos, KDoc, UI, matrices, validaciones y pendientes.

## Privacidad

Usa datos ficticios en demos, capturas, issues y pruebas. No publiques bases SQLite ni DNI, teléfonos o direcciones reales. La política actual desactiva Auto Backup y Device Transfer de Android; por ello los datos locales no se restauran automáticamente al reinstalar o cambiar de dispositivo. La validación en dispositivos y cualquier mecanismo de exportación explícita siguen pendientes. Consulta [`SECURITY.md`](SECURITY.md).

## Estado de las correcciones

El paquete incorpora correcciones para ocupación global, respaldo, cierre contractual, garantías, fechas futuras de abono, devoluciones y consistencia FIFO; además completa alertas, constancias individuales y consultas/gráficos por rango. La auditoría detalla las limitaciones históricas del modelo y las pruebas aún no ejecutadas en [`docs/07_ESTADO_Y_PENDIENTES.md`](docs/07_ESTADO_Y_PENDIENTES.md).

## Equipo

Proyecto del **Grupo 6**. La responsabilidad funcional de los cinco integrantes y la matriz de revisión cruzada se documentan en [`docs/11_EQUIPO_Y_GESTION.md`](docs/11_EQUIPO_Y_GESTION.md). El historial Git disponible se presenta por separado: no se asigna autoría histórica por módulo sin commits, PR, reviews o entregables atribuibles.
