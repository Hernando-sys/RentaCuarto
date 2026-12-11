# 05 · Reglas de negocio (RN01–RN18)

La redacción de la columna «Regla» conserva el UML vigente, sección 2.3. La columna de implementación resume una inspección estática; no equivale a aprobación QA.

| ID | Regla de negocio (fuente UML) | Implementación observada | Validación pendiente |
|---|---|---|---|
| RN01 | La habitación está ocupada en una fecha si tiene contrato vigente en esa fecha; su disponibilidad es calculada. | `ContratoDao.habitacionesOcupadas`, consulta por fecha en alta contractual y resumen activo de Inicio. | Probar inicio, fin real y fechas adyacentes; el fin real usa intervalo semiabierto `[inicio, finReal)`. |
| RN02 | No puede existir más de un contrato vigente simultáneo para una habitación; un contrato tiene un solo inquilino responsable. | `ContratosRepository.registrar` con validación y alta en una transacción. | Probar solapes y un contrato futuro después de un fin real confirmado. No usar fin pactado como liberación: contradice RN04. |
| RN03 | El pagador de un abono puede ser un tercero; no cambia al responsable del contrato. | `AbonoEntity.pagador`. | Probar registro/búsqueda y presentación. |
| RN04 | La fecha de fin pactada no cierra automáticamente el contrato; solo lo hace la fecha fin real confirmada. | `ContratoEntity.fechaFinPactada/fechaFinReal`, `ContratosRepository.finalizar`. | Probar contrato pasado de fin pactado sin fin real y cierre explícito. |
| RN05 | Solo existe una renta por pareja (contrato, periodo); la generación es idempotente. | Índice único y `CobrosRepository.generarRenta`. | Ejecutar dos generaciones concurrentes y repetidas. |
| RN06 | No se genera renta cuyo vencimiento sea posterior a la fecha fin real registrada. | Validación en `generarRenta`; el cierre también marca como anuladas las rentas ya existentes con vencimiento posterior al fin real y redistribuye FIFO. | Probar vencimiento igual/posterior y conservación de antecedentes. |
| RN07 | La renta base del contrato no reescribe rentas históricas. Cambio de precio exige nuevo contrato/renovación. | La renta copia `rentaMensualCent` al generarse. | La UI/flujo de renovación sigue limitado; validar cambio de precio sin reescritura. |
| RN08 | Cada renta exigible = renta base del periodo + suma de cargos por servicio vigentes. | `CobrosRepository` y `ReconciliadorCobros`; las modificaciones a cargos se bloquean después de una liquidación de garantía. | Probar cargos antes/después de pagos y comprobar que una garantía liquidada no queda desbalanceada. |
| RN09 | Los abonos se distribuyen primero a rentas pendientes más antiguas; se conserva aplicación por renta. | `CalculosCobros.distribuir` y `AplicacionAbonoDao`. | Ejecutar FIFO con varias rentas, pagos parciales y excedentes. |
| RN10 | Saldo del contrato = total exigible - total de abonos imputables; un valor negativo representa saldo a favor. | `CalculosCobros.saldoContrato`. | Conciliar saldos con estado de cuenta. |
| RN11 | Estado de renta: PAGADA si saldo de renta es cero; VENCIDA después del vencimiento con saldo positivo; PENDIENTE en caso contrario. | `CalculosCobros.estadoRenta`. | Probar fechas iguales al vencimiento, zona local y saldo cero. |
| RN12 | Las rentas adelantadas se registran como condición pactada; no se genera automáticamente su cobro en esta versión. | `ContratoEntity.numeroRentasAdelantadas`. | Comprobar que no se creen abonos/rentas ficticias al registrar el contrato. |
| RN13 | Los gastos de inmueble se clasifican: servicios básicos, impuestos/arbitrios, mantenimiento, limpieza, equipamiento y otros. | `GastosRepository` y controles económicos. | Comprobar catálogo completo y valores inválidos. |
| RN14 | El depósito pactado puede diferir del monto recibido; no se asume recepción de dinero por registrar contrato. | `GarantiaEntity`; recibido inicia en cero. | Probar pacto sin recepción, recepción parcial y exceso. |
| RN15 | El depósito recibido permanece separado de los cobros de rentas; al aplicarse a deuda se crea movimiento interno de origen GARANTIA. | `CobrosRepository.liquidarGarantia` y `AbonoEntity.origen`. | Conciliar informes y cobros efectivos excluyendo GARANTIA; bloquear modificaciones de cargo posteriores a disponer de la garantía. |
| RN16 | Resultado económico mensual operativo = abonos efectivos recibidos durante el mes - gastos del mismo mes. No incluye la aplicación interna de garantías ni equivale a rentabilidad contable. | `GastosRepository.resultadoMensual`: informa por separado cobros efectivos y devoluciones; el resultado neto descuenta las devoluciones realizadas en el periodo y los gastos. Las aplicaciones `GARANTIA` no son cobros efectivos ni se suman. | Conciliar cobros, devoluciones y gastos por periodo/propiedad, incluyendo meses con devoluciones superiores a los cobros del mismo mes y resultados negativos. |
| RN17 | Los importes de abono no admiten montos negativos o cero; correcciones deben recomponer la distribución sin destruir trazabilidad. | `CobrosRepository.registrarAbono`, `corregirAbono`, `anularAbono`, `registrarDevolucion`. Se rechazan abonos con fecha futura; las devoluciones referencian el original y reducen el efectivo disponible. | Probar fechas futuras, devoluciones acumuladas, correcciones/anulaciones y consistencia FIFO. |
| RN18 | Una operación compuesta de cierre, aplicación de abonos o cargos debe preservar consistencia de registros mediante transacciones. | `RoomDatabase.withTransaction` en repositorios, incluida la reconciliación FIFO y el cierre contractual. | Probar fallo intermedio y comprobar rollback/integridad en emulador. |

## Criterios de aceptación del UML

| Criterio | RF | Criterio verificable |
|---|---|---|
| CA01 | RF05 | Dada una habitación sin contrato vigente, al confirmar un contrato válido queda registrado y visible. Si hay solapamiento, no se crea. |
| CA02 | RF06 | Registrar fin real válida finaliza el contrato; la habitación aparece disponible y el historial se conserva. |
| CA03 | RF08 | Generar dos veces el mismo periodo deja una sola renta por contrato-periodo. |
| CA04 | RF09 | Abono parcial reduce primero la renta pendiente más antigua; al corregirlo se recalculan las aplicaciones. |
| CA05 | RF11 | El estado de cuenta refleja renta base, cargos, abonos, vencimientos y saldo, con conciliación con movimientos almacenados. |
| CA06 | RF15 | Al registrar gasto válido aparece en la propiedad y en el resumen mensual; no se guarda si el importe es inválido. |
| CA07 | RF16 | La vista económica excluye movimientos de origen GARANTIA; concuerda con sumas de cobros efectivos menos gastos. |
| CA08 | RF18 | No se permite liquidar importe superior al depósito recibido disponible. |
| CA09 | RF21 | Cambio de cargo actualiza exigible y redistribuye abonos, manteniendo rentas históricas y consistencia. |
| CA10 | RF01–RF22 | Al cerrar y reabrir la app persisten los registros confirmados; las consultas nucleares operan en modo avión. |

## Ejemplo reproducible

Una renta base de S/ 500,00 más un cargo vigente de S/ 30,00 produce S/ 530,00 exigibles. Abonos de S/ 200,00 y S/ 330,00 deben quedar aplicados sin exceder el importe ni duplicar la asignación. El saldo final es cero y la renta queda `PAGADA`.

Una garantía de S/ 500,00 pactados y S/ 300,00 recibidos no permite devolver S/ 350,00. Una aplicación interna de S/ 100,00 debe identificarse con origen `GARANTIA` y no incrementar el cobro efectivo.

Si los cobros efectivos son S/ 1 000,00 y los gastos S/ 270,00, sin devoluciones, el resultado operativo es S/ 730,00. Si en ese mismo mes se devuelven S/ 100,00, el resultado neto operativo es S/ 630,00. La devolución se muestra como movimiento separado, no como cobro efectivo positivo.

## Límites y decisiones de implementación

- La validación contractual usa la fecha fin real como único límite de ocupación. Un contrato sin fin real confirmado sigue vigente aunque haya pasado su fin pactado; no se reserva una nueva ocupación detrás de él porque hacerlo infringiría RN04 y podría producir dos contratos vigentes. Un contrato nuevo con inicio futuro sí se admite después de que el anterior haya sido finalizado realmente.
- Las consultas de deuda por fecha consideran rentas, cobros y devoluciones con fechas hasta el corte; los importes de cargos se leen de su versión actual. No existe reconstrucción de versiones históricas de cargos/gastos porque el modelo UML de diez entidades no dispone de bitácora temporal.
- La garantía almacena totales agregados, no cada recepción/devolución con fecha y medio. Después de una devolución o aplicación, editar/anular cargos queda bloqueado para evitar que una liquidación ya realizada pierda consistencia. Una rectificación financiera posterior a liquidar requiere un procedimiento de reversión/ajuste que no se ha inventado.
- El registro de rentas es bajo demanda; RN12 no implica cobro automático de rentas adelantadas.
- Los abonos y devoluciones solo admiten fechas no futuras. Las devoluciones se registran como movimiento enlazado al abono de origen y no se permiten sobredevoluciones. En el resultado operativo se descuentan por fecha de devolución, sin alterar el total de abonos efectivos brutos reportado.
