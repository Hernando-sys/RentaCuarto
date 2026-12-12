# 03 · Arquitectura técnica implementada · versión 1.1.0

## 1. Vista general

RentaCuarto utiliza una arquitectura Android de un solo módulo, con interfaz Compose, ViewModels, repositorios, DAO y persistencia Room/SQLite. La capa de reglas de negocio está implementada principalmente en repositorios y funciones de cálculo; no existe un paquete independiente de casos de uso en el árbol de código inspeccionado.

```mermaid
flowchart TD
    U[Propietario / Administrador] --> UI[Jetpack Compose / Material 3]
    UI --> NAV[Navigation Compose]
    NAV --> VM[ViewModels / StateFlow]
    VM --> REP[Repositories y reglas de negocio]
    REP --> DAO[DAO Room / consultas SQL]
    DAO --> DB[(Room / SQLite local)]
    DB --> DAO --> REP --> VM --> UI
```

El diagrama representa la estructura observada. No debe agregarse una capa «Use Cases» a la documentación como si ya existiera: el UML la propone conceptualmente, pero el código actual concentra esas operaciones en `data/repository/`.

## 2. Componentes reales

| Componente | Ubicación | Responsabilidad observada |
|---|---|---|
| Punto de entrada | `MainActivity.kt` | Configura la actividad y la raíz Compose. |
| Navegación | `navigation/Routes.kt`, `navigation/AppNavigation.kt` | Define rutas, `NavHost`, callbacks y creación/compartición manual de ViewModels/repositorios. |
| UI principal | `ui/inicio/` | Resumen de ocupación de propiedades activas; alertas de deuda vencida y contratos próximos al fin pactado. |
| UI de inmuebles | `ui/propiedades/` | Listados, formularios, detalle, habitaciones y archivado. |
| UI contractual | `ui/contratos/` | Inquilinos, contratos, edición, detalle y finalización. |
| UI económica | `ui/economia/` | Rentas, cargos, abonos, garantías, gastos e informes. |
| Componentes comunes | `ui/components/` | Campos, tarjetas, navegación y controles reutilizados. |
| Tema | `ui/theme/` | Color, tipografía y Material 3. |
| Persistencia | `data/local/entity/`, `data/local/dao/` | Diez entidades y diez DAO Room; abonos pueden referenciar su cobro original cuando son devoluciones; rentas conservan indicador de anulación. |
| Base y migraciones | `data/local/RentaCuartoDatabase.kt` | Room v4, singleton y migraciones incrementales 1→2, 2→3 y 3→4. |
| Reglas y consultas | `data/repository/` | Validaciones, cálculos, operaciones transaccionales y consultas. |
| Utilidades | `util/` | Conversión monetaria, fechas y periodos. |

## 3. ViewModels observados

- `PropiedadesViewModel`: estado y operaciones de propiedades.
- `HabitacionesViewModel`: habitaciones y ocupación observada.
- `InquilinosViewModel`: consulta y mantenimiento de inquilinos.
- `ContratosViewModel`: contratos, registro, edición y finalización.
- `EconomiaViewModels.kt`: `CobrosViewModel`, `GastosViewModel`, `ConsultasViewModel` y `ViewModelOperaciones`.

Los ViewModels exponen flujos/estado a Compose y ejecutan tareas con corrutinas. `ViewModelOperaciones` centraliza mensajes, estado ocupado, exclusión mutua mediante `Mutex` y manejo de cancelaciones/errores. Las consultas de informe, alertas y aviso de cierre cancelan trabajos anteriores; `GastosViewModel` invalida una consulta pendiente antes de modificar gastos para evitar publicar un resumen obsoleto. Algunas consultas concretas capturan excepciones y dejan el resultado vacío/nulo; debe verificarse que el usuario reciba feedback suficiente en todos los casos.

## 4. Repositorios y responsabilidades

| Archivo | Responsabilidad |
|---|---|
| `PropiedadesRepository.kt` | Alta, edición, archivo/reactivación y consultas de propiedades. |
| `InquilinosRepository.kt` | Persistencia y validación de inquilinos. |
| `ContratosRepository.kt` | Registro, conflicto contractual y finalización transaccional. |
| `CalculosCobros.kt` y `ReconciliadorCobros.kt` | Cálculos puros FIFO y redistribución transaccional reutilizada por cobros, devoluciones, cargos y cierre. |
| `CobrosRepository.kt` | Rentas, cargos, abonos, devoluciones, correcciones, anulaciones, distribución FIFO y garantía; fecha futura de cobro rechazada y modificación de cargos bloqueada tras liquidar la garantía. |
| `GastosRepository.kt` | Registro/anulación de gastos y resultado mensual. |
| `ConsultasRepository.kt` | Ocupación por fecha, estado de cuenta con devoluciones, deuda por corte, movimientos por origen e historial. |

No se observan llamadas a API, Firebase ni servicio remoto en el flujo principal. Los importes y consultas económicas se derivan de Room.

## 5. Flujos representativos

### Alta de contrato

`ContratoFormScreen` → `ContratosViewModel` → `ContratosRepository.registrar` → validación de habitación, propiedad, inquilino, fechas y conflicto → inserción del contrato y, si aplica, creación del registro de garantía pactada dentro de una transacción.

La garantía pactada se registra con recibido igual a cero; el alta no implica movimiento de dinero.

### Generación de renta

`CobrosScreen` → `CobrosViewModel.generarRenta` → `CobrosRepository.generarRenta` → validar periodo y vigencia → buscar contrato-periodo → devolver la renta existente o insertar una nueva → redistribuir abonos en la transacción.

La generación es **bajo demanda**, no un proceso automático mensual. Al finalizar el contrato, las rentas con vencimiento posterior al fin real se marcan anuladas sin borrarlas y se redistribuyen las aplicaciones dentro de la misma transacción.

### Registro de abono

`CobrosScreen` → `CobrosViewModel.registrarAbono` → `CobrosRepository.registrarAbono` → validar contrato, fecha, medio e importe → registrar origen EFECTIVO → distribuir a rentas antiguas mediante FIFO. Las devoluciones se registran como movimientos `DEVOLUCION` con referencia al abono original y reducen su importe disponible; la redistribución y las relaciones se mantienen dentro de transacciones.

### Resultado mensual

`InformesScreen` → `ConsultasViewModel` / `GastosViewModel` → `ConsultasRepository` y `GastosRepository` → consultas DAO. El resultado operativo excluye movimientos internos de origen GARANTIA.

## 6. Persistencia y configuración

- Room/SQLite local; diez entidades y diez DAO.
- Versión de esquema Room 4.
- Migraciones declaradas `MIGRACION_1_2`, `MIGRACION_2_3` y `MIGRACION_3_4`. La migración 3→4 añade el estado anulada a rentas y reconstruye abonos/aplicaciones para incorporar la referencia de devolución sin perder relaciones existentes.
- `exportSchema = true` y KSP configura `room.schemaLocation` en `app/schemas`. El paquete contiene `app/schemas/com.rentacuarto.data.local.RentaCuartoDatabase/4.json`, correspondiente a Room v4. No contiene snapshots históricos v1–v3; en este cierre no se pudo ejecutar KSP para regenerar o comparar el archivo.
- No se utiliza `fallbackToDestructiveMigration()`.
- La instancia de base se mantiene mediante singleton.

## 7. Decisiones y límites

1. Ocupación y saldos se calculan desde contratos y movimientos, no son atributos persistidos independientes.
2. Dinero se maneja como `Long` en céntimos; las conversiones de UI pasan por `DineroUtils`.
3. Fechas se almacenan en formato ISO y se usan tipos `java.time`, con desugaring habilitado.
4. Operaciones compuestas se agrupan en `RoomDatabase.withTransaction`.
5. Debug agrega datos ficticios en un almacenamiento separado del identificador Release.
6. No hay inicio de sesión ni autorización multiusuario porque el producto es local y de un único operador.
7. Las consultas históricas filtran movimientos por fecha, pero los cargos/gastos se editan sobre el registro actual; no se reconstruyen versiones anteriores de cada edición.
8. Las garantías guardan totales agregados, no una bitácora por cada recepción/devolución. Después de una devolución o aplicación de garantía, los cargos del contrato quedan protegidos contra edición/anulación para no alterar una liquidación ya realizada.
9. El rango de informes es mensual e inclusivo; el gráfico compara gastos y resultado operativo, distinguiendo resultado negativo.
10. La creación manual de ViewModels/repositorios desde navegación funciona, pero puede volverse difícil de mantener si aumenta el número de módulos. No se introduce DI sin necesidad demostrada.

## 8. Política de respaldo y protección de datos

`AndroidManifest.xml` declara `android:allowBackup="false"`. `backup_rules.xml` y `data_extraction_rules.xml` excluyen los dominios de datos de la aplicación para Android anterior y posterior a API 31, incluida la transferencia directa entre dispositivos. No se declara un flujo multiplataforma: el proyecto no tiene una app iOS compañera ni los identificadores requeridos para configurarlo. Esto desactiva el respaldo/restauración automática del sistema; también implica que los datos locales no se recuperan automáticamente al reinstalar o migrar de dispositivo. La política requiere prueba real en Android y, si el producto necesita recuperación, una exportación/importación explícita protegida deberá diseñarse como alcance separado.

## 9. Dependencias

Las versiones se mantienen en `gradle/libs.versions.toml`; el módulo y SDK en `app/build.gradle.kts`; wrapper en `gradle/wrapper/`. No duplicar números de versiones de dependencias en esta guía; minSdk 24 y compile/target SDK 37 están definidos en `app/build.gradle.kts`. El workflow de build/unitarios/instrumentadas está definido en `.github/workflows/android-ci.yml`, pero aún no tiene una ejecución acreditada. La compilación y las pruebas Android no se acreditan en este paquete por falta de Android SDK, adb y distribución Gradle 9.6 en el entorno de edición.
