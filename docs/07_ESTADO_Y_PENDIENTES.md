# 07 · Estado del proyecto y pendientes técnicos

**Corte:** 11/12/2026. **Base:** ZIP `RentaCuarto-main.zip`, verificado contra el árbol Git del commit `16beb980d9a2ad025af53cbeee97cebb5b21b531` de `main`. **Versión declarada de la aplicación:** 1.1.0 (`versionCode=4`). El ZIP no contiene `.git`; el historial remoto de GitHub fue consultado por separado y se resume en `docs/11_EQUIPO_Y_GESTION.md`. La auditoría vigente de esta copia derivada es `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

## 1. Resumen del paquete de correcciones

> Este documento describe principalmente el estado técnico fuente 1.1.0. Los cambios de presentación/KDoc y las limitaciones del paquete derivado de cierre 1.2.0 se registran en `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

Se aplicaron cambios de código para las dos fases solicitadas, manteniendo Kotlin, Jetpack Compose, Material 3, ViewModels, repositorios y Room/SQLite. La base continúa con diez entidades y diez DAO; se agregaron campos a entidades existentes, sin incorporar una undécima tabla.

### Fase 1 · Estabilización

- El resumen global de Inicio considera solo habitaciones de propiedades activas; los contratos vigentes se calculan con sus fechas efectivas.
- La aplicación declara `android:allowBackup="false"` y excluye archivos, bases de datos y preferencias en las reglas de backup heredadas y actuales.
- Al confirmar `fechaFinReal`, las rentas con vencimiento posterior se marcan `anulada=1`, se conservan como antecedente y se redistribuyen las aplicaciones FIFO en la misma transacción.
- Las devoluciones quedan vinculadas al abono efectivo original. Se impide devolver más que el importe original; las devoluciones reducen el importe disponible para FIFO y aparecen como movimientos independientes.
- No se admiten abonos ni devoluciones con fecha futura.
- Después de devolver o aplicar una garantía, las modificaciones/anulaciones de cargos quedan bloqueadas para no reescribir una liquidación ya efectuada.
- Operaciones de inmuebles con validación y escritura dentro de transacciones; `ViewModelOperaciones` serializa operaciones de Finanzas y evita dobles ejecuciones; `ConsultasViewModel` cancela respuestas antiguas de cierre/alertas/informes y `GastosViewModel` invalida consultas de resultados antes de mutaciones.
- Room pasa de v3 a v4 con migración incremental; `exportSchema=true` y KSP `room.schemaLocation` quedan configurados.

### Fase 2 · Requisitos funcionales

| RF | Cobertura de código incorporada o verificada | Límite/estado de QA |
|---|---|---|
| RF03 | Disponibilidad puntual desde fecha de inicio elegida, consultada con contratos y fecha en DAO. | QA de límites de fecha pendiente. |
| RF05 | Validación transaccional de habitación, propiedad, inquilino e intervalos; se admite un inicio futuro después del fin real confirmado. | Un fin pactado no libera la habitación por RN04. QA pendiente. |
| RF12 | Consulta por propiedad/fecha y resumen global sin propiedades archivadas. | QA pendiente. |
| RF13 | Deuda por fecha de corte y propiedad; incluye pagos y devoluciones hasta el corte. | Los cargos se leen con su valor actual; no hay versiones históricas de cargos. QA pendiente. |
| RF14 | Cobros efectivos, devoluciones y aplicaciones internas de garantía se consultan y muestran por separado. | QA pendiente. |
| RF16 | Resultado operativo y desglose de gastos por categoría. | QA de conciliación pendiente. |
| RF17 | Alertas de obligaciones vencidas y contratos próximos al fin pactado. | QA de fechas/umbrales pendiente. |
| RF19 | Compartir estado de cuenta y constancia individual de abono efectivo con chooser Android. | Prueba del chooser/dispositivos pendiente. |
| RF20 | Rango mensual inclusivo elegido por el usuario; consultas por mes de ocupación y deuda. | Las ediciones antiguas de cargos/gastos no se reconstruyen. QA pendiente. |
| RF22 | Gráfico Compose comparativo de gastos y resultado por rango, incluyendo resultados negativos. | Auditoría visual y accesibilidad pendiente. |

Los RF preexistentes continúan en el código. La matriz normativa y el backlog se actualizaron; ningún RF se considera **aceptado** solo por encontrar su implementación.

## 2. Cambios de Room y migraciones

- Room v4, diez entidades, diez DAO.
- v1→v2: tablas económicas y relaciones.
- v2→v3: columna `propiedades.activa`.
- v3→v4: columna `rentas.anulada`; `abonos.abono_referencia_id` con FK autoreferenciada; reconstrucción de `aplicaciones_abono` para preservar la FK hacia abonos mientras se amplía la tabla.
- No se utiliza migración destructiva.
- La exportación de esquemas está habilitada y KSP apunta a `app/schemas`. El snapshot `4.json` de Room v4 está presente. No se incluyen snapshots históricos v1–v3 y no fue posible regenerar/validar KSP en el entorno de este cierre.

## 3. Validaciones realizadas y no realizadas

### Realizadas en este entorno

- Integridad del ZIP original: extracción sin errores.
- Contraste documental con el UML incluido y las matrices RF/RN/RNF.
- Inspección estática de las clases modificadas y sus llamadas UI → ViewModel → Repository → DAO/Room.
- Simulación Python/SQLite de la migración 3→4: se comprobó que un abono preexistente y su aplicación se conservan, que la referencia autoreferenciada acepta el cobro original y rechaza un ID inexistente, y que `PRAGMA foreign_key_check` no reporta inconsistencias.
- Comprobación XML bien formado de manifiesto y recursos, más revisión de `allowBackup=false` y de exclusiones.
- Se añadieron o ampliaron pruebas unitarias e instrumentadas para rango mensual, disponibilidad, contratos futuros no solapados tras cierre real, abonos futuros, devoluciones, cierre contractual, garantía y migración v1→v4.

### No ejecutadas / no acreditadas

- `assembleDebug`, `assembleRelease`, `testDebugUnitTest`, `connectedDebugAndroidTest` y KSP no se pudieron ejecutar.
- No se instaló la app en API 24 ni en otra versión Android.
- No se probó Auto Backup/device transfer sobre dispositivos físicos o emuladores.
- No se midió RNF03 (30 aperturas, p95) ni se completó auditoría RNF07/TalkBack.
- No se pudo comprobar visualmente cada flujo Compose en runtime.

**Causa:** el entorno no tiene Android SDK; el wrapper Gradle intentó descargar Gradle 9.6, pero la resolución DNS de `services.gradle.org` falló. No se inventan resultados de compilación o pruebas.

## 4. Pendientes reales

1. Ejecutar KSP/Gradle en un entorno con JDK, Android SDK 37 y acceso a la distribución Gradle; generar y versionar los snapshots históricos que falten (v1–v3), y regenerar/comparar el snapshot v4 mediante KSP en un entorno Gradle/Android.
2. Ejecutar la suite unitaria e instrumentada completa, resolver cualquier fallo y guardar reportes.
3. Validar migración real con datos representativos Room v1/v2/v3 a v4; la simulación SQLite no reemplaza `Room`/SQLite en Android.
4. Probar API 24 y una API superior, backup/transfer, modo avión, accesibilidad y rendimiento del dispositivo de referencia RNF02/RNF03/RNF07/RNF13.
5. Confirmar si se requiere historial inmutable de cambios en cargos/gastos y bitácora detallada por evento para garantías. El modelo UML vigente usa diez entidades y no ofrece esas versiones; no se añadió una tabla no aprobada.
6. Ejecutar el workflow `Android CI` en GitHub y resolver cualquier fallo; la definición YAML se incluye en este paquete, pero no se dispone de un run completado de GitHub Actions.
7. Preparar APK/Release solo después de QA.
8. La política actual deshabilita el respaldo automático. Si el producto requiere restauración o traslado de datos, definir un mecanismo explícito y protegido como alcance aparte.

## 5. Estado de aceptación

La inspección estática localiza implementación para los flujos RF01–RF22, con las limitaciones de datos históricos descritas. El workflow CI está configurado pero no ejecutado. La cobertura **22/22 no equivale a aceptación**: los criterios de aceptación y RNF medibles siguen pendientes de ejecución en un entorno Android. Ver `docs/06_TRAZABILIDAD_RF.md`, `docs/16_TRAZABILIDAD_RNF.md`, `BACKLOG.md` y `docs/17_AUDITORIA_INTEGRAL.md`.
