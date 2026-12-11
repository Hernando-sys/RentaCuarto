# 17 · Auditoría integral y resultado de las correcciones

**Corte:** 11/12/2026. **Fuente:** `RentaCuarto_v1.0.0.zip` y documentos originales incluidos. **Versión de la aplicación:** 1.0.0 (no se incrementó el versionName porque no se generó ni validó un Release).

## 1. Alcance

Se contrastó el código de la copia ZIP con:

- `docs/referencias/RentaCuarto_Proyecto_UML.docx` (fuente académica de 22 RF, 18 RN y 16 RNF).
- `docs/06_TRAZABILIDAD_RF.md`, `docs/05_REGLAS_DE_NEGOCIO.md`, `docs/16_TRAZABILIDAD_RNF.md`.
- `BACKLOG.md` y la auditoría previa de este documento.
- Código Kotlin, entidades, DAO, repositorios, ViewModels, pantallas Compose, manifiesto, reglas de respaldo y pruebas presentes.

El ZIP no incluía `.git`; por ello no se atribuyen commits, ramas, PR o autorías. La corrección se realizó sobre la copia local y se entrega como proyecto fuente comprimido.

## 2. Hallazgos originales y resolución en código

| ID | Hallazgo | Cambio aplicado | Estado de verificación |
|---|---|---|---|
| F01 | Inicio contaba habitaciones de propiedades archivadas en el total global. | El resumen usa IDs de propiedades activas y contratos vigentes por intervalo. | Inspección estática; prueba de dispositivo pendiente. |
| F02 | `allowBackup=true` y reglas XML vacías. | `allowBackup=false`; exclusiones para archivos, DB, preferencias y transferencias. | XML/manifiesto inspeccionados; prueba Android pendiente. |
| F03 | `exportSchema=false`. | `exportSchema=true` y KSP `room.schemaLocation`. | Configurado; JSON generado por Room pendiente. |
| F04 | RF17 solo alertaba por fin pactado. | Alertas de deuda vencida al corte y de fin pactado con umbrales. | Código/UI conectado; QA pendiente. |
| F05 | RF19 compartía estado de cuenta, no constancia individual. | Constancia individual de abono efectivo mediante `ACTION_SEND`. | Código/UI conectado; chooser pendiente. |
| F06 | RF20/RF22 limitados a seis meses fijos y barras de cobros/gastos. | Rango mensual seleccionado, ocupación/deuda por mes y gráfico de gastos/resultado. | Código/UI conectado; UX y QA pendientes. |
| F07 | Deuda histórica usaba importes actuales de cargos. | Corte de cobros/devoluciones mejorado y limitación declarada. | No existe historial de versiones de cargos en el modelo UML. |
| F08 | Correcciones económicas podían afectar liquidación de garantía. | Edición/anulación de cargo bloqueada después de devolver/aplicar garantía. | Regresión instrumentada añadida, sin ejecución. |
| F09 | Cierre real no corregía rentas ya generadas con vencimientos posteriores. | Se marcan `anulada` sin borrar y se recalculan aplicaciones en la transacción de cierre. | Regresión instrumentada añadida, sin ejecución. |
| F10 | Abonos podían registrar fecha futura. | Validación de fecha no futura para cobros y devoluciones. | Regresión instrumentada añadida, sin ejecución. |
| F11 | Migración de abonos podía fallar si aplicaciones existentes referían a la tabla original. | Migración v3→v4 reconstruye `aplicaciones_abono` y `abonos` en orden que preserva claves foráneas. | Simulación SQLite pasó; prueba Room pendiente. |

## 3. Resumen funcional

- RF01–RF22 tienen rutas de código identificadas para los flujos especificados en la matriz actualizada.
- RF03 consulta disponibilidad para una fecha seleccionada y aplica intervalos contractuales.
- RF05 valida habitación/propiedad/inquilino e intervalos dentro de transacción. Conforme a RN04, un fin pactado no libera la habitación: un contrato previo sin fin real continúa bloqueando un nuevo inicio que se solape. Un inicio futuro posterior a un fin real confirmado se admite.
- RF12 corrige el consolidado global de propiedades activas.
- RF13 calcula deuda por fecha de corte y propiedad, usando cobros y devoluciones registrados hasta esa fecha.
- RF14 separa efectivo, devoluciones y aplicaciones de garantía.
- RF16 muestra gastos por categoría; el resultado operativo descuenta devoluciones del periodo y gastos de los cobros efectivos brutos, sin sumar movimientos internos de garantía.
- RF17 incorpora alertas de deuda vencida y fin pactado próximo.
- RF19 comparte el estado de cuenta y la constancia individual de abono.
- RF20 permite seleccionar rango mensual inclusivo y consulta ocupación/deuda por periodo.
- RF22 compara gráficamente gastos y resultado, incluidos valores negativos.

**Limitación de modelo:** cargos y gastos se editan sobre su fila actual. Las consultas por corte/rango no pueden reconstruir versiones anteriores de esas ediciones. La garantía conserva totales agregados; no se añadió una bitácora de cada evento porque el UML define diez entidades y esa extensión requiere aprobación.

## 4. Reglas de negocio y seguridad financiera

Los cambios mantienen los importes como `Long` en céntimos y las operaciones compuestas dentro de transacciones. Las devoluciones se almacenan con importe positivo y origen `DEVOLUCION`, enlazadas al abono efectivo original; el reconciliador FIFO resta las devoluciones de la disponibilidad del cobro. La suma devuelta no puede exceder el pago original. Las devoluciones y aplicaciones `GARANTIA` se muestran por separado y no se suman como cobro efectivo. El resultado operativo mensual resta las devoluciones por fecha de devolución y los gastos a los cobros efectivos brutos.

Al cerrar un contrato, las rentas con vencimiento posterior a `fechaFinReal` se anulan sin borrarse y se redistribuyen las aplicaciones. Una liquidación de garantía protege los cargos del contrato frente a futuras ediciones/anulaciones para evitar reescribir la base económica de una liquidación ya efectuada.

La política elegida desactiva los respaldos automáticos de Android y excluye datos de la app de las reglas de extracción. Es una decisión de privacidad con una consecuencia: Android no restaura automáticamente los datos locales. Un proceso explícito de exportación/importación no forma parte de esta entrega.

## 5. Pruebas y evidencia

### Verificaciones realizadas

- ZIP íntegro y extraído sin errores.
- Revisión estática de rutas de datos y UI.
- XML bien formado en manifiesto y recursos de backup.
- Simulación Python/SQLite de la migración 3→4 con un abono y una aplicación preexistentes; se conservaron las filas, se comprobaron FKs y `PRAGMA foreign_key_check` quedó limpio.
- Se añadieron regresiones para disponibilidad, contrato futuro tras cierre, abono con fecha futura, devoluciones, anulaciones de rentas posteriores al cierre, protección de garantía y rango de periodos.

### Verificaciones no ejecutadas

No se pudo ejecutar Gradle, KSP, pruebas unitarias JUnit ni pruebas instrumentadas Android. El entorno carece de Android SDK y Gradle Wrapper no pudo descargar Gradle 9.6 debido a un error de resolución DNS. Tampoco se midieron RNF02/RNF03 ni se auditó RNF07 con TalkBack/Accessibility Scanner. No se declara `assembleDebug`, `assembleRelease` ni ningún test como aprobado.

## 6. Estado RNF

- RNF01: minSdk/API configurados; prueba de instalación pendiente.
- RNF02–RNF03: dispositivo de referencia y p95 no medidos.
- RNF04: Room local y migraciones; persistencia real post-reinicio pendiente.
- RNF05: arquitectura local sin requisito de red; modo avión pendiente de prueba.
- RNF06–RNF07: flujo y accesibilidad no medidos/auditados integralmente.
- RNF08–RNF09: Long en céntimos, fechas ISO y desugaring identificados; QA pendiente.
- RNF10: revisar la totalidad de mensajes/estados de UI.
- RNF11–RNF12: índices, transacciones y pruebas añadidas; ejecución pendiente.
- RNF13: archivos unitarios/instrumentados ampliados; resultados de dos dispositivos no acreditados.
- RNF14: arquitectura Kotlin/Compose/Material3/ViewModel/Repository/Room encontrada.
- RNF15–RNF16: prácticas y artefactos del equipo no se pueden inferir desde un ZIP sin historial Git ni evidencias de tablero/PR.

## 7. Próximos pasos obligatorios

1. Abrir el proyecto con Android Studio/Gradle compatible, ejecutar `kspDebugKotlin`, generar y versionar los JSON de Room.
2. Ejecutar `testDebugUnitTest`, `connectedDebugAndroidTest`, `assembleDebug` y `assembleRelease`; corregir cualquier fallo real.
3. Probar la migración con Room en un emulador y con datos representativos; la simulación SQL aquí realizada no es un sustituto.
4. Probar API 24 y otra API, modo avión, respaldo/transferencia, accesibilidad y rendimiento.
5. Confirmar con el equipo/docente si se requiere historial de versiones de cargos/gastos o bitácora detallada de garantía, antes de ampliar el modelo UML.
6. Actualizar el estado de aceptación de cada RF/RNF solo con logs, entorno, fecha y evidencia reproducible.

La matriz RF/RNF y `BACKLOG.md` son el estado vigente. Ningún resultado de QA se da por aprobado en este documento.
