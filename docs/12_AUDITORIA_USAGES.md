# 12 · Auditoría de referencias y funciones sin uso — v1.0.0

## Principio

El indicador de Android Studio **usages** es una referencia estática, no una prueba absoluta de inutilidad. Los DAO son implementados por Room mediante código generado; las pruebas instrumentadas consumen métodos aunque no exista una pantalla. No se crean llamadas ficticias para alterar este número.

## Conexiones de producción realizadas

| Método / clase | Consumidor real | Destino |
|---|---|---|
| `CobrosRepository.listarRentas`, `listarCargos`, `listarAbonos`, `listarAplicaciones`, `listarAplicacionesContrato`, `observarGarantia` | `CobrosViewModel` | `CobrosScreen`, `RentaEconomica`, `GarantiasScreen` |
| `generarRenta`, `registrarCargo`, `editarCargo`, `anularCargo` | `CobrosViewModel` | Formularios y acciones por renta |
| `registrarAbono`, `corregirAbono`, `anularAbono` | `CobrosViewModel` | Formulario, diálogo de corrección y anulación |
| `registrarRecepcionGarantia`, `liquidarGarantia` | `CobrosViewModel` | `GarantiasScreen` |
| `GastosRepository.listar`, `guardar`, `anular`, `resultadoMensual` | `GastosViewModel` y `ConsultasViewModel` | `GastosScreen`, `InformesScreen` |
| `ConsultasRepository.ocupacion`, `estadoCuenta`, `deudasVencidas`, `abonosEfectivos` | `ConsultasViewModel` | `InformesScreen` |
| `ConsultasRepository.historialHabitacion`, `historialInquilino` | `ConsultasViewModel` | Selectores de historial en `InformesScreen` |
| `RentaCuartoDatabase.MIGRACION_1_2` | Room + prueba de migración | Actualización de esquema |
| `CalculosCobros` | `CobrosRepository`, `ConsultasRepository`, `GastosRepository` + tests | Distribución y saldos |

## Qué revisar en Android Studio

1. Sobre cualquier método seleccionar **Find Usages (Alt+F7)** y verificar si aparece desde un ViewModel, otro repositorio, una pantalla, prueba o framework.
2. Las funciones públicas de DAO anotadas con `@Query` o `@Insert` son contratos de Room, no deben borrarse por un contador visual.
3. Un método usado solo desde `androidTest` puede estar implementado a propósito para validar la lógica sin UI.
4. Si una función carece de consumidores y no forma parte de una interfaz o contrato técnico, retirar código muerto o crear una historia de trabajo concreta; no agregar llamadas dummy.
5. Tras la integración, ejecutar las pruebas del plan QA y revisar advertencias del IDE; esta auditoría de código no sustituye una inspección automática del IDE ni los resultados de ejecución.

## Excepciones documentadas

- Métodos del ciclo de vida como `MainActivity.onCreate()` y `Application.onCreate()` se invocan mediante Android, no necesariamente por una llamada Kotlin visible.
- Los símbolos de DAO y Entidades pueden estar referenciados mediante anotaciones procesadas por KSP.
- Algunas utilidades o acciones invocadas por callbacks Compose pueden mostrar contadores diferentes según el índice del IDE.

- `PropiedadesRepository.archivarPropiedad` y `reactivarPropiedad` → `PropiedadesViewModel` → `PropiedadesScreen`.
- `ConsultasRepository.avisoCierre` → `ConsultasViewModel` → `FinalizarContratoScreen`.
- `PeriodosUtils.ultimosSeis` → `ConsultasViewModel` → `InformesScreen`.
