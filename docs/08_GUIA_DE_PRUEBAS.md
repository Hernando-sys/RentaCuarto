# 08 · Plan de pruebas y evidencias

Este documento define procedimientos; **no reporta resultados aprobados**. La ejecución debe registrarse con fecha, dispositivo/API, responsable, resultado observado y evidencia.

## 1. Pruebas unitarias locales

```bash
./gradlew testDebugUnitTest
```

Archivos observados:
- `CalculosCobrosTest.kt`
- `CalculosEconomicosAdicionalTest.kt`
- `CategoriasGastoTest.kt`
- `DineroUtilsTest.kt`
- `PeriodosUtilsTest.kt`
- `ReglasContratoTest.kt`

Comprobar salida Gradle y reportes generados; registrar tests aprobados/fallidos/saltados.

## 2. Pruebas instrumentadas

```bash
./gradlew connectedDebugAndroidTest
```

Archivos observados:
- `EconomiaRegresionTest.kt`
- `InterfazBasicaTest.kt`
- `MigracionV1aV4Test.kt` (incluye migración v1→v4 y preservación de abonos/aplicaciones existentes al migrar v3→v4)
- `PropiedadesArchivoTest.kt`
- `RentaCuartoDatabaseTest.kt`
- `ValidacionesNegocioTest.kt`

Las pruebas instrumentadas necesitan emulador/teléfono conectado. La existencia de las clases no equivale a ejecución. El workflow `.github/workflows/android-ci.yml` automatiza build, unitarios e instrumentados en un emulador API 35 cuando se ejecute en GitHub Actions.

## 3. Criterios de aceptación del UML

| ID | RF | Escenario | Resultado esperado |
|---|---|---|---|
| CA01 | RF05 | Registrar contrato válido en habitación libre; repetir con solape. | Primero se registra; el solapamiento se rechaza. |
| CA02 | RF06 | Registrar fin real válido. | Contrato finaliza, habitación se libera y el historial permanece. |
| CA03 | RF08 | Generar dos veces mismo periodo. | Una sola renta contrato-periodo. |
| CA04 | RF09 | Abono parcial y corrección. | FIFO y aplicaciones recalculadas. |
| CA05 | RF11 | Consultar estado de cuenta. | Base, cargos, abonos, vencimientos y saldo concilian. |
| CA06 | RF15 | Registrar gasto válido e importe inválido. | Válido visible; inválido no se guarda. |
| CA07 | RF16 | Incluir abono EFECTIVO y aplicación GARANTIA. | Resultado excluye GARANTIA. |
| CA08 | RF18 | Liquidar más de lo recibido. | Operación rechazada. |
| CA09 | RF21 | Modificar cargo con abonos existentes. | Exigible y aplicaciones coherentes. |
| CA10 | RF01–RF22 | Cerrar/reabrir y ejecutar procesos núcleo offline. | Persistencia y operación sin red. |

## 4. Pruebas funcionales manuales

| ID | Acción | Resultado esperado |
|---|---|---|
| M01 | Crear propiedad, dos habitaciones y reiniciar app. | Datos persisten. |
| M02 | Registrar habitación con código duplicado en la misma propiedad. | Alta rechazada con mensaje claro. |
| M03 | Registrar inquilino; buscar por DNI, nombre y teléfono; editar. | Resultado correcto y relaciones conservadas. |
| M04 | Registrar contrato; intentar uno solapado. | Segundo registro rechazado. |
| M05 | Finalizar contrato con deuda/garantía y sin ellos. | Fecha real, advertencias e historial coherentes. |
| M06 | Archivar propiedad con habitaciones y contratos; reactivar. | Datos históricos se conservan; listados activos se filtran bien. |
| M07 | Generar renta repetida y en límites de fin real. | No hay duplicados ni periodos fuera de regla. |
| M08 | Abonos parciales, excedentes, corrección y anulación. | FIFO, saldo a favor y trazabilidad correctos. |
| M09 | Registrar/editar/anular cargo después de un pago. | Exigible y aplicaciones correctos. |
| M10 | Recibir garantía en partes y liquidar. | Pactado, recibido, devolución y aplicación no se exceden. |
| M11 | Registrar/editar/anular gasto. | El resumen excluye anulados y concilia. |
| M12 | Consultar ocupación, deuda, cobros, resultado, estado de cuenta y evolución. | Filtros y totales coinciden con registros fuente. |
| M13 | Compartir estado de cuenta desde Android. | Chooser nativo comparte texto correcto y sin datos innecesarios. |
| M14 | Repetir procesos principales en modo avión y reiniciar app. | Sin pérdida de datos ni dependencia de red. |
| M15 | Instalar/ejecutar en API 24 y otra API superior. | Sin cierres inesperados ni errores de compatibilidad. |
| M16 | Registrar, corregir y devolver un abono; intentar devolver más del original. | Devolución enlazada, acumulado limitado, FIFO actualizado y exceso rechazado. |
| M17 | Cambiar rápidamente filtros de informes y abrir avisos de cierre de distintos contratos. | Solo se presenta el resultado de la solicitud más reciente; no se muestra estado obsoleto. |
| M18 | Finalizar contrato y revisar rentas posteriores. | Rentas posteriores al fin real quedan anuladas y conservadas; no incrementan deuda. |

## 5. Escenarios límite obligatorios

- Contratos: mismo día de inicio/fin, contrato futuro, solape parcial, uno contenido dentro de otro, contrato sin fin real, fin real igual al vencimiento.
- Rentas: primer periodo, febrero, año bisiesto, generación duplicada, periodo previo al primer vencimiento, vencimiento posterior al fin real.
- Abonos: importe cero/negativo, pago parcial, excedente, tercero pagador, varios periodos, corrección/anulación repetida y error intermedio transaccional.
- Cargos: importe cero/negativo, tipo vacío, cargo luego de pago, edición/anulación de cargo ya aplicado.
- Garantía: pacto sin recepción, recepciones parciales, exceder lo pactado, liquidar antes del fin real, devolver/aplicar más de lo recibido, liquidación repetida.
- Gastos: categorías permitidas, fecha inválida, monto cero/negativo, anulación repetida y mes sin movimientos.
- Consultas: fecha de corte anterior/igual/posterior a vencimiento, propiedades archivadas, sin habitaciones, sin contratos, saldo negativo y cargo modificado retroactivamente.

## 6. Regresiones añadidas en el paquete de correcciones

| ID | Clase/caso | Qué demuestra al ejecutarse |
|---|---|---|
| R01 | `ValidacionesNegocioTest.disponibilidadPuntualRespetaInicioYFinReal` | Una habitación está ocupada antes del fin real y libre desde el fin real confirmado. |
| R02 | `ValidacionesNegocioTest.permiteNuevoContratoFuturoTrasCierreRealConfirmado` | Se admite un nuevo inicio futuro después de cerrar realmente el contrato anterior. |
| R03 | `ValidacionesNegocioTest.abonoConFechaFuturaSeRechaza` | No se registra un abono con fecha posterior a hoy. |
| R04 | `EconomiaRegresionTest.devolucionReduceElAbonoDisponibleYSumaDeudaSinImportesNegativos` | La devolución referencia al cobro, reduce asignaciones FIFO y no supera el importe original. |
| R05 | `EconomiaRegresionTest.cerrarContratoAnulaRentasPosterioresYRedistribuyeAbonos` | Al cerrar se anulan rentas posteriores sin borrarlas y se recalculan aplicaciones. |
| R06 | `EconomiaRegresionTest.garantiaPactadaNoEsCobroYLiquidacionRespetaMontoRecibido` | No se pueden modificar cargos después de liquidar la garantía. |
| R07 | `MigracionV1aV4Test.migrarArchivoV1ConservaContratosYCreaGarantiaPactada` | Se registra la cadena de migraciones v1→v4 y aparecen las nuevas columnas. |
| R08 | `PeriodosUtilsTest.rangoIncluyeAmbosExtremos` | El rango mensual incluye ambos extremos y mantiene orden cronológico. |
| R09 | `MigracionV1aV4Test.migrarDesdeV3ConservaCobrosAplicacionesYPermiteDevolucion` | La migración v3→v4 conserva abonos y aplicaciones; la nueva relación de devolución respeta las claves foráneas. |
| R10 | `CategoriasGastoTest` | La UI y el Repository utilizan el mismo catálogo RN13 con seis categorías únicas y rechazan valores externos. |

La migración v3→v4 se simuló adicionalmente con SQLite en el entorno de trabajo: se comprobó conservación de un abono y su aplicación, FK válida y rechazo de una referencia inexistente. Esta simulación no sustituye ejecutar Room en Android.

## 7. Requisitos no funcionales

Usar `docs/16_TRAZABILIDAD_RNF.md` como matriz principal. Como mínimo:
- RNF01: API 24 y otra superior.
- RNF02/RNF03: dispositivo de 3 GB y 720×1280; 10 propiedades, 100 habitaciones, 24 meses y 30 aperturas; medir mediana, p95 y máximo.
- RNF04/RNF05: persistencia y modo avión.
- RNF06/RNF07: cinco interacciones principales para abono; controles 48×48 dp; texto 16 sp y lectores de pantalla.
- RNF08/RNF09: dinero Long en céntimos y fechas ISO en API 24/25.
- RNF11/RNF12: duplicados/solapes y atomicidad.
- RNF13: pruebas en al menos dos dispositivos/configuraciones.

## 8. Registro de evidencias

| Fecha | ID | Dispositivo/API | Build/commit | Entrada | Resultado esperado | Resultado observado | Evidencia | Responsable funcional |
|---|---|---|---|---|---|---|---|---|
| Sin ejecución acreditada | M01–M18 / CA01–CA10 / R01–R10 | Requiere Android API 24+ y segundo dispositivo/API | Build/commit externo pendiente | Casos de esta guía | Según cada criterio | No ejecutado en el entorno de edición | A adjuntar desde Android Studio/Actions | Responsables y revisores según `docs/11_EQUIPO_Y_GESTION.md` |

No marcar `Aprobado` sin log/captura/resultados exportados. Si falla, registrar incidencia, commit correctivo y repetir el caso y su regresión.
