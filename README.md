# RentaCuarto

**Aplicación Android local para administrar propiedades residenciales, habitaciones, inquilinos, contratos y movimientos económicos de alquiler.**

Versión declarada del proyecto: **1.0.0**. Estado de validación: **pendiente de ejecución y acreditación de QA Android**.

Proyecto académico de Desarrollo de Sistemas Móviles · UNMSM · Facultad de Ingeniería de Sistemas e Informática · 2026.

## Alcance actual

RentaCuarto está dirigida a un único actor operativo: el propietario/administrador. El inquilino es un dato del contrato; no tiene cuenta ni sesión dentro de la aplicación. El producto funciona localmente con Room/SQLite y no requiere un servidor ni conexión permanente a Internet.

La versión inspeccionada contiene los módulos de Inicio, Alertas, Propiedades, Habitaciones, Inquilinos, Contratos y Finanzas. Finanzas incluye pantallas para rentas, cargos, abonos, garantías, gastos e informes. La existencia de esas pantallas y clases no equivale a que los requisitos estén probados o aceptados.

## Estado de calidad conocido

- Código Android en Kotlin, Jetpack Compose y Material 3.
- Room/SQLite, diez entidades, diez DAO y esquema Room versión 3.
- Migraciones incrementales declaradas: 1→2 y 2→3.
- Reglas de negocio centralizadas principalmente en repositorios y utilidades.
- Pruebas unitarias e instrumentadas incluidas en el repositorio.
- **No se encontró evidencia de ejecución completa de `assembleDebug`, `assembleRelease`, pruebas unitarias y pruebas instrumentadas en un entorno Android.**
- **La configuración de respaldo requiere corrección:** el manifiesto inspeccionado declara `android:allowBackup="true"`; no debe afirmarse que el respaldo está desactivado hasta corregir y probar esa configuración.
- La matriz de RF y varios documentos anteriores estaban desactualizados. La trazabilidad vigente se define en `docs/06_TRAZABILIDAD_RF.md` y `docs/16_TRAZABILIDAD_RNF.md`.

## Inicio rápido

1. Clona el repositorio: `git clone https://github.com/Hernando-sys/RentaCuarto.git`.
2. Abre en Android Studio la carpeta que contiene `settings.gradle.kts`.
3. Sincroniza Gradle con el JDK compatible con la versión de AGP y Gradle declarada en el proyecto.
4. Instala el SDK Android correspondiente a `compileSdk` (37) y crea un emulador o conecta un dispositivo con API 24 o superior.
5. Ejecuta primero Debug. La variante Debug utiliza el identificador `com.rentacuarto.debug` y puede cargar datos ficticios desde `app/src/debug/`.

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
- [`docs/17_AUDITORIA_INTEGRAL.md`](docs/17_AUDITORIA_INTEGRAL.md): hallazgos y límites de la revisión estática.

## Privacidad

Usa datos ficticios en demos, capturas, issues y pruebas. No publiques bases SQLite ni DNI, teléfonos o direcciones reales. La configuración de respaldo de Android debe corregirse y validarse antes de usar la aplicación con datos reales; consulta [`SECURITY.md`](SECURITY.md).

## Equipo

La distribución de responsabilidades planificada se describe en [`docs/11_EQUIPO_Y_GESTION.md`](docs/11_EQUIPO_Y_GESTION.md). No se debe presentar esa planificación como prueba de autoría: la contribución real requiere commits, PR, revisiones o entregables atribuibles.
