# 03 · Arquitectura técnica implementada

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
| UI principal | `ui/inicio/` | Resumen de ocupación y alertas de contratos próximos al fin pactado. |
| UI de inmuebles | `ui/propiedades/` | Listados, formularios, detalle, habitaciones y archivado. |
| UI contractual | `ui/contratos/` | Inquilinos, contratos, edición, detalle y finalización. |
| UI económica | `ui/economia/` | Rentas, cargos, abonos, garantías, gastos e informes. |
| Componentes comunes | `ui/components/` | Campos, tarjetas, navegación y controles reutilizados. |
| Tema | `ui/theme/` | Color, tipografía y Material 3. |
| Persistencia | `data/local/entity/`, `data/local/dao/` | Diez entidades y diez DAO Room. |
| Base y migraciones | `data/local/RentaCuartoDatabase.kt` | Room v3, singleton y migraciones 1→2 y 2→3. |
| Reglas y consultas | `data/repository/` | Validaciones, cálculos, operaciones transaccionales y consultas. |
| Utilidades | `util/` | Conversión monetaria, fechas y periodos. |

## 3. ViewModels observados

- `PropiedadesViewModel`: estado y operaciones de propiedades.
- `HabitacionesViewModel`: habitaciones y ocupación observada.
- `InquilinosViewModel`: consulta y mantenimiento de inquilinos.
- `ContratosViewModel`: contratos, registro, edición y finalización.
- `EconomiaViewModels.kt`: `CobrosViewModel`, `GastosViewModel`, `ConsultasViewModel` y `ViewModelOperaciones`.

Los ViewModels exponen flujos/estado a Compose y ejecutan tareas con corrutinas. `ViewModelOperaciones` centraliza mensajes, estado ocupado, ejecución y manejo de errores para operaciones económicas. Algunas consultas concretas capturan excepciones y dejan el resultado vacío/nulo; debe verificarse que el usuario reciba feedback suficiente en todos los casos.

## 4. Repositorios y responsabilidades

| Archivo | Responsabilidad |
|---|---|
| `PropiedadesRepository.kt` | Alta, edición, archivo/reactivación y consultas de propiedades. |
| `InquilinosRepository.kt` | Persistencia y validación de inquilinos. |
| `ContratosRepository.kt` | Registro, conflicto contractual y finalización transaccional. |
| `CalculosCobros.kt` | Funciones de cálculo puro: distribución FIFO, saldo y estado. |
| `CobrosRepository.kt` | Rentas, cargos, abonos, correcciones, anulaciones, distribución y garantía. |
| `GastosRepository.kt` | Registro/anulación de gastos y resultado mensual. |
| `ConsultasRepository.kt` | Ocupación, estado de cuenta, deuda vencida, cobros e historial. |

No se observan llamadas a API, Firebase ni servicio remoto en el flujo principal. Los importes y consultas económicas se derivan de Room.

## 5. Flujos representativos

### Alta de contrato

`ContratoFormScreen` → `ContratosViewModel` → `ContratosRepository.registrar` → validación de habitación, propiedad, inquilino, fechas y conflicto → inserción del contrato y, si aplica, creación del registro de garantía pactada dentro de una transacción.

La garantía pactada se registra con recibido igual a cero; el alta no implica movimiento de dinero.

### Generación de renta

`CobrosScreen` → `CobrosViewModel.generarRenta` → `CobrosRepository.generarRenta` → validar periodo y vigencia → buscar contrato-periodo → devolver la renta existente o insertar una nueva → redistribuir abonos en la transacción.

La generación es **bajo demanda**, no un proceso automático mensual.

### Registro de abono

`CobrosScreen` → `CobrosViewModel.registrarAbono` → `CobrosRepository.registrarAbono` → validar contrato, fecha, medio e importe → registrar origen EFECTIVO → distribuir a rentas antiguas mediante FIFO y persistir aplicaciones dentro de transacción.

### Resultado mensual

`InformesScreen` → `ConsultasViewModel` / `GastosViewModel` → `ConsultasRepository` y `GastosRepository` → consultas DAO. El resultado operativo excluye movimientos internos de origen GARANTIA.

## 6. Persistencia y configuración

- Room/SQLite local; diez entidades y diez DAO.
- Versión de esquema Room 3.
- Migraciones declaradas `MIGRACION_1_2` y `MIGRACION_2_3`.
- `exportSchema = false` en la clase de base actual; se requiere habilitar exportación y versionar los JSON de esquema para respaldar formalmente las migraciones.
- No se utiliza `fallbackToDestructiveMigration()`.
- La instancia de base se mantiene mediante singleton.

## 7. Decisiones y límites

1. Ocupación y saldos se calculan desde contratos y movimientos, no son atributos persistidos independientes.
2. Dinero se maneja como `Long` en céntimos; las conversiones de UI pasan por `DineroUtils`.
3. Fechas se almacenan en formato ISO y se usan tipos `java.time`, con desugaring habilitado.
4. Operaciones compuestas se agrupan en `RoomDatabase.withTransaction`.
5. Debug agrega datos ficticios en un almacenamiento separado del identificador Release.
6. No hay inicio de sesión ni autorización multiusuario porque el producto es local y de un único operador.
7. Las consultas históricas utilizan movimientos actuales con sus fechas; no equivalen a una auditoría temporal completa de cada versión de cargos/gastos.
8. Las garantías guardan totales agregados, no una línea de tiempo individual de recepciones/devoluciones.
9. La creación manual de ViewModels/repositorios desde navegación funciona, pero puede volverse difícil de mantener si aumenta el número de módulos. No se debe introducir DI sin necesidad demostrada.

## 8. Seguridad pendiente de corrección

El `AndroidManifest.xml` inspeccionado contiene `android:allowBackup="true"`. Los XML asociados no excluyen explícitamente las bases/datos sensibles. Por tanto, la arquitectura no debe describirse como «backup desactivado». Resolverlo como PBT02 y registrar una prueba de comportamiento en Android.

## 9. Dependencias

Las versiones se mantienen en `gradle/libs.versions.toml`; el módulo y SDK en `app/build.gradle.kts`; wrapper en `gradle/wrapper/`. No duplicar números de versiones en esta guía, salvo minSdk 24 y compile/target SDK 37 observados en la configuración.
