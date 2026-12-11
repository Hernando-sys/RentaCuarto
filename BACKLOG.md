# Product Backlog — RentaCuarto

Este backlog organiza el producto objetivo y las brechas observadas. No es un registro de trabajo ya realizado ni una atribución de autoría. Los estados de implementación se basan en inspección estática; toda historia requiere QA antes de pasar a «Aceptada».

## Convenciones

- **Prioridad de producto:** `Núcleo` o `Extensión`, conservando la clasificación del UML. Las tareas transversales usan `P0` (bloqueante), `P1` (alta) o `P2` (mejora).
- **Estado de implementación:** `Encontrada`, `Parcial`, `No encontrada` o `No verificable estáticamente`.
- **Estado QA:** todas las historias quedan `Pendiente de ejecución` hasta adjuntar resultados reproducibles.
- **Responsable:** el área indicada es la distribución planificada en `docs/11_EQUIPO_Y_GESTION.md`; el responsable real y la autoría se confirman con el equipo y el historial de Git.
- **Estimación:** `Por estimar` deliberadamente; no se inventan story points ni compromisos.

## Resumen de producto

| ID | Historia / requisito | Prioridad UML | Estado estático | QA |
|---|---|---|---|---|
| PB01 | Gestionar propiedades (RF01) | Núcleo | Encontrada, revisar resumen de archivadas | Pendiente |
| PB02 | Gestionar habitaciones (RF02) | Núcleo | Encontrada | Pendiente |
| PB03 | Consultar disponibilidad puntual (RF03) | Núcleo | Parcial | Pendiente |
| PB04 | Gestionar inquilinos (RF04) | Núcleo | Encontrada | Pendiente |
| PB05 | Registrar contrato (RF05) | Núcleo | Parcial: agenda futura conservadora | Pendiente |
| PB06 | Finalizar contrato (RF06) | Núcleo | Encontrada, revisar escenarios de cierre | Pendiente |
| PB07 | Consultar historial contractual (RF07) | Núcleo | Encontrada | Pendiente |
| PB08 | Generar rentas mensuales (RF08) | Núcleo | Encontrada bajo demanda | Pendiente |
| PB09 | Gestionar abonos (RF09) | Núcleo | Encontrada | Pendiente |
| PB10 | Consultar renta individual (RF10) | Núcleo | Encontrada | Pendiente |
| PB11 | Consultar estado de cuenta (RF11) | Núcleo | Encontrada | Pendiente |
| PB12 | Consultar ocupación consolidada (RF12) | Núcleo | Encontrada; corregir resumen global | Pendiente |
| PB13 | Consultar deuda vencida (RF13) | Núcleo | Parcial: no es fotografía histórica inmutable | Pendiente |
| PB14 | Consultar cobros del mes (RF14) | Núcleo | Parcial: verificar devoluciones por separado | Pendiente |
| PB15 | Gestionar gastos (RF15) | Núcleo | Encontrada | Pendiente |
| PB16 | Consultar resultado mensual (RF16) | Núcleo | Parcial: verificar desglose por categorías | Pendiente |
| PB17 | Consultar alertas (RF17) | Extensión | Parcial: pantalla de fin pactado; falta alerta de vencimientos | Pendiente |
| PB18 | Gestionar garantía (RF18) | Extensión | Encontrada con totales agregados | Pendiente |
| PB19 | Compartir estado de cuenta (RF19) | Extensión | Parcial: estado de cuenta, no constancia individual de abono | Pendiente |
| PB20 | Consultar evolución histórica (RF20) | Extensión | Parcial: seis meses, sin historial temporal inmutable | Pendiente |
| PB21 | Gestionar cargos por servicio (RF21) | Extensión | Encontrada | Pendiente |
| PB22 | Consultar gráficos comparativos (RF22) | Extensión | Parcial: barras de cobros/gastos, falta comparar resultado y periodos elegidos | Pendiente |

## Historias de usuario

### PB01 — Gestionar propiedades
- **Historia:** Como propietario, quiero crear, actualizar, consultar y desactivar propiedades para administrar inmuebles sin romper su historial dependiente.
- **Trazabilidad:** RF01 · RN01 · RNF04, RNF11, RNF12.
- **Área responsable planificada:** Inmuebles.
- **Código observado:** `PropiedadesScreen.kt`, `PropiedadesViewModel.kt`, `PropiedadesRepository.kt`, `PropiedadDao.kt`; entidad `PropiedadEntity.activa` y migración 2→3.
- **Criterios de aceptación:** (1) Una propiedad nueva aparece en el listado activo. (2) Editar datos no altera habitaciones, contratos ni gastos asociados. (3) Archivar oculta de las vistas activas sin borrar relaciones históricas. (4) Reactivar devuelve la propiedad al listado. (5) Las consultas globales excluyen correctamente las habitaciones archivadas.
- **Tareas:** verificar CRUD; probar archivo/reactivación; corregir el resumen de Inicio para filtrar por propiedades activas; documentar restricciones de borrado.
- **Dependencias:** ninguna. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB02 — Gestionar habitaciones
- **Historia:** Como propietario, quiero crear, editar y consultar habitaciones por propiedad, preservando las que tienen contratos históricos.
- **Trazabilidad:** RF02 · RN01, RN02 · RNF04, RNF11, RNF12.
- **Área responsable planificada:** Inmuebles.
- **Código observado:** `HabitacionFormScreen.kt`, `ActualizarHabitacionScreen.kt`, `HabitacionesViewModel.kt`, `HabitacionDao.kt`.
- **Criterios de aceptación:** (1) La habitación queda asociada a una propiedad válida. (2) Se rechaza un código duplicado dentro de la misma propiedad. (3) No se elimina físicamente una habitación que afecte contratos históricos. (4) La ocupación se calcula desde contratos, no desde un campo fijo.
- **Tareas:** comprobar validaciones; probar restricciones FK/RESTRICT; revisar estado vacío y mensajes.
- **Dependencias:** PB01. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB03 — Consultar disponibilidad puntual
- **Historia:** Como propietario, quiero conocer si una habitación está disponible en una fecha específica para decidir si puedo alquilarla.
- **Trazabilidad:** RF03 · RN01, RN02 · RNF01, RNF09, RNF11.
- **Área responsable planificada:** Inmuebles.
- **Código observado:** `ContratoDao.habitacionesOcupadas` y consultas de ocupación; la pantalla de informes admite fecha de corte.
- **Criterios de aceptación:** (1) La ocupación se calcula a partir de intervalos contractuales. (2) La consulta recibe la fecha elegida y no depende únicamente de hoy. (3) Se prueban fecha de inicio, fecha de fin real y fechas inmediatamente anteriores/posteriores. (4) Los contratos futuros no solapados no bloquean disponibilidad fuera de su intervalo.
- **Tareas:** revisar semántica de límites de intervalo; validar consulta DAO; completar selector de fecha en el flujo de disponibilidad si no existe.
- **Dependencias:** PB02, PB05, PB06. **Estado:** parcial. **Estimación:** por estimar.

### PB04 — Gestionar inquilinos
- **Historia:** Como propietario, quiero registrar, actualizar, buscar y consultar inquilinos por DNI, nombre y teléfono.
- **Trazabilidad:** RF04 · RN02, RN03 · RNF04, RNF07, RNF10.
- **Área responsable planificada:** Inquilinos y contratos.
- **Código observado:** `InquilinosScreen.kt`, `InquilinosViewModel.kt`, `InquilinosRepository.kt`, `InquilinoDao.kt`.
- **Criterios de aceptación:** (1) DNI duplicado se rechaza. (2) La búsqueda encuentra coincidencias por DNI, nombre y teléfono. (3) Editar un inquilino conserva sus contratos relacionados. (4) Los mensajes de validación no exponen SQL ni trazas técnicas.
- **Tareas:** verificar normalización de DNI/teléfono; comprobar búsqueda; probar edición con contratos existentes.
- **Dependencias:** ninguna. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB05 — Registrar contrato
- **Historia:** Como propietario, quiero asociar una habitación disponible con un inquilino y registrar renta, inicio, fin pactado, primer vencimiento, garantía y adelantos pactados.
- **Trazabilidad:** RF05 · RN02, RN04, RN14 · RNF01, RNF04, RNF09, RNF10, RNF11, RNF12.
- **Área responsable planificada:** Inquilinos y contratos.
- **Código observado:** `ContratoFormScreen.kt`, `ContratosViewModel.kt`, `ContratosRepository.kt`, `ContratoDao.kt`.
- **Criterios de aceptación:** (1) Rechazar habitación inexistente o propiedad archivada. (2) Rechazar inquilino inexistente. (3) Rechazar fechas e importes inválidos. (4) Rechazar intervalos incompatibles según la regla aprobada. (5) Guardar contrato y garantía pactada en una única transacción; el alta no supone recepción de garantía. (6) Admitir contratos futuros no solapados si así lo confirma la regla de negocio.
- **Tareas:** definir semántica de intervalos inclusivos/exclusivos; revisar bloqueo conservador de contratos sin fin real; probar concurrencia y atomicidad.
- **Dependencias:** PB02, PB03, PB04. **Estado:** parcial por política conservadora de agenda. **Estimación:** por estimar.

### PB06 — Finalizar contrato
- **Historia:** Como propietario, quiero registrar el fin real de un contrato, preservar su historial y recalcular disponibilidad, recibiendo advertencias sobre deuda o garantía pendiente.
- **Trazabilidad:** RF06 · RN04, RN15, RN18 · RNF04, RNF09, RNF10, RNF12, RNF13.
- **Área responsable planificada:** Inquilinos y contratos.
- **Código observado:** `FinalizarContratoScreen.kt`, `ContratosRepository.kt`, `ConsultasRepository.avisoCierre`.
- **Criterios de aceptación:** (1) La fecha real válida cierra el contrato. (2) No se sobrescribe fin pactado. (3) Se conserva el historial. (4) La habitación se libera según la semántica de fechas acordada. (5) Se informa deuda y garantía sin liquidar. (6) Rechazar una segunda finalización incompatible.
- **Tareas:** probar cierre con deuda/cero deuda/garantía recibida/no recibida; validar fechas límite; verificar disponibilidad posterior.
- **Dependencias:** PB05, PB08, PB09, PB18. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB07 — Consultar historial contractual
- **Historia:** Como propietario, quiero consultar contratos pasados y vigentes por habitación o inquilino con sus fechas y condiciones.
- **Trazabilidad:** RF07 · RN02, RN04, RN07 · RNF04, RNF10.
- **Área responsable planificada:** Inquilinos y contratos.
- **Código observado:** `ContratoDao` y selectores de historial en `InformesScreen.kt`.
- **Criterios de aceptación:** (1) Mostrar contratos vigentes y pasados del criterio seleccionado. (2) Mantener asociación con habitación e inquilino. (3) Mostrar condiciones históricas, no los valores actuales de otro contrato. (4) Mostrar estado vacío cuando no hay resultados.
- **Tareas:** verificar campos mostrados y filtros; probar habitaciones/inquilinos con múltiples contratos.
- **Dependencias:** PB02, PB04, PB05, PB06. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB08 — Generar rentas mensuales
- **Historia:** Como propietario, quiero generar las obligaciones mensuales aplicables sin duplicar un contrato-periodo ni crear rentas posteriores al fin real.
- **Trazabilidad:** RF08 · RN05, RN06, RN07 · RNF08, RNF09, RNF11, RNF12, RNF13.
- **Área responsable planificada:** Rentas y cobros.
- **Código observado:** `CobrosScreen.kt`, `CobrosViewModel.generarRenta`, `CobrosRepository.generarRenta`, `RentaDao`.
- **Criterios de aceptación:** (1) Generar el mismo periodo dos veces deja una renta. (2) Rechazar periodos anteriores al primer vencimiento. (3) No generar vencimientos posteriores al fin real. (4) Conservar la renta base histórica del periodo. (5) Si existen abonos previos, redistribuirlos correctamente al generarse la renta.
- **Tareas:** probar idempotencia, periodos cortos/largos, febrero y límites de contrato; verificar índice UNIQUE.
- **Dependencias:** PB05, PB06. **Estado:** implementación encontrada bajo demanda; QA pendiente. **Estimación:** por estimar.

### PB09 — Gestionar abonos
- **Historia:** Como propietario, quiero registrar, consultar, corregir y anular abonos con fecha, medio, importe y pagador opcional, recalculando FIFO y saldos.
- **Trazabilidad:** RF09 · RN03, RN09, RN10, RN17, RN18 · RNF06, RNF08, RNF09, RNF10, RNF12, RNF13.
- **Área responsable planificada:** Rentas y cobros.
- **Código observado:** `CobrosScreen.kt`, `CobrosRepository.kt`, `CalculosCobros.kt`, `AbonoDao.kt`, `AplicacionAbonoDao.kt`.
- **Criterios de aceptación:** (1) Rechazar importe cero/negativo y medios internos para cobro efectivo. (2) Aceptar pagador tercero. (3) Aplicar FIFO. (4) Excedente queda como saldo a favor. (5) Corregir conservando movimiento previo anulado. (6) Anular y redistribuir en transacción. (7) No permitir duplicar aplicaciones para la misma pareja abono-renta.
- **Tareas:** probar pagos parciales, excedentes, varios periodos, correcciones, anulaciones y operaciones repetidas.
- **Dependencias:** PB08, PB21. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB10 — Consultar renta individual
- **Historia:** Como propietario, quiero visualizar para una renta su monto base, cargos, aplicaciones, vencimiento y estado calculado.
- **Trazabilidad:** RF10 · RN08, RN10, RN11 · RNF08, RNF09, RNF10, RNF11.
- **Área responsable planificada:** Rentas y cobros.
- **Código observado:** `CobrosScreen.kt` y Composable `RentaEconomica`.
- **Criterios de aceptación:** (1) Mostrar base y cargos vigentes. (2) Mostrar aplicaciones. (3) Mostrar vencimiento. (4) Calcular saldo y estado según regla RN11. (5) Los cargos anulados no aumentan el exigible.
- **Tareas:** validar presentación y conciliación contra DAO; probar renta pendiente, vencida y pagada.
- **Dependencias:** PB08, PB09, PB21. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB11 — Consultar estado de cuenta
- **Historia:** Como propietario, quiero ver movimientos cronológicos del contrato, saldo acumulado, deuda o crédito a favor.
- **Trazabilidad:** RF11 · RN08, RN09, RN10, RN11, RN15 · RNF08, RNF09, RNF11, RNF12.
- **Área responsable planificada:** Rentas y cobros.
- **Código observado:** `ConsultasRepository.estadoCuenta`, `ConsultasViewModel`, `InformesScreen.kt`.
- **Criterios de aceptación:** (1) Incluir rentas, cargos y abonos pertinentes. (2) Ordenar movimientos de manera determinista. (3) Calcular saldo acumulado conciliable con movimientos. (4) Diferenciar abonos EFECTIVO y aplicaciones GARANTIA. (5) Mostrar saldo a favor cuando corresponda.
- **Tareas:** definir desempate por fecha/referencia; contrastar sumas con datos de prueba.
- **Dependencias:** PB08, PB09, PB21. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB12 — Consultar ocupación consolidada
- **Historia:** Como propietario, quiero conocer habitaciones ocupadas, libres y porcentaje por propiedad para una fecha elegida.
- **Trazabilidad:** RF12 · RN01, RN02 · RNF01, RNF03, RNF04, RNF09, RNF11.
- **Área responsable planificada:** Panel e informes.
- **Código observado:** `ConsultasRepository.ocupacion`, `ConsultasViewModel`, `InformesScreen.kt`, `InicioScreen.kt`.
- **Criterios de aceptación:** (1) La consulta por propiedad y fecha entrega totales coherentes. (2) La suma ocupadas + disponibles = total. (3) Propiedades archivadas no se incluyen en el consolidado activo. (4) El porcentaje con total cero se presenta sin división por cero.
- **Tareas:** corregir el filtro del resumen global; validar fechas y propiedades archivadas/reactivadas.
- **Dependencias:** PB01, PB02, PB05, PB06. **Estado:** implementación encontrada con defecto potencial en resumen global; QA pendiente. **Estimación:** por estimar.

### PB13 — Consultar deuda vencida
- **Historia:** Como propietario, quiero filtrar contratos con rentas vencidas y calcular deuda vencida a una fecha elegida.
- **Trazabilidad:** RF13 · RN08, RN09, RN11 · RNF03, RNF08, RNF09, RNF11.
- **Área responsable planificada:** Panel e informes.
- **Código observado:** `ConsultasRepository.deudasVencidas` y `InformesScreen.kt`.
- **Criterios de aceptación:** (1) Solo incluir rentas vencidas a la fecha de corte. (2) Restar abonos asignados conforme a FIFO. (3) Excluir rentas pagadas. (4) Mostrar deuda por contrato. (5) Documentar que la consulta no reconstruye versiones históricas de cargos ya editados.
- **Tareas:** probar fechas de vencimiento, abonos parciales y correcciones retroactivas; decidir si el producto exige auditoría temporal.
- **Dependencias:** PB08, PB09, PB21. **Estado:** parcial por límite histórico. **Estimación:** por estimar.

### PB14 — Consultar cobros del mes
- **Historia:** Como propietario, quiero sumar y listar abonos efectivos por periodo y propiedad, distinguiendo devoluciones y aplicaciones internas.
- **Trazabilidad:** RF14 · RN15, RN16 · RNF03, RNF08, RNF09, RNF11.
- **Área responsable planificada:** Panel e informes.
- **Código observado:** `ConsultasRepository.abonosEfectivos`, `InformesScreen.kt`.
- **Criterios de aceptación:** (1) Filtrar por mes y propiedad. (2) Sumar solo el origen EFECTIVO. (3) Separar las operaciones de origen GARANTIA. (4) Definir cómo se registran y muestran devoluciones, sin contarlas como ingresos positivos. (5) Conciliar detalle y total.
- **Tareas:** confirmar soporte de devoluciones en modelo; probar mes/propiedad y origen.
- **Dependencias:** PB09, PB18. **Estado:** parcial; validar devoluciones y conciliación. **Estimación:** por estimar.

### PB15 — Gestionar gastos
- **Historia:** Como propietario, quiero registrar, editar, consultar y anular gastos de una propiedad con fecha, categoría, descripción e importe.
- **Trazabilidad:** RF15 · RN13, RN18 · RNF04, RNF08, RNF09, RNF10, RNF12, RNF13.
- **Área responsable planificada:** Gastos y resultados.
- **Código observado:** `GastosScreen.kt`, `GastosViewModel`, `GastosRepository`, `GastoDao`.
- **Criterios de aceptación:** (1) Solo permitir categorías del catálogo acordado. (2) Rechazar fecha/importe inválido. (3) Permitir consultar por propiedad y periodo. (4) Anulación conserva registro y lo excluye del cálculo. (5) Toda operación actualiza el resumen correctamente.
- **Tareas:** probar las seis categorías; revisar mensajes, confirmación y edición/anulación.
- **Dependencias:** PB01. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB16 — Consultar resultado económico mensual
- **Historia:** Como propietario, quiero ver cobros efectivos menos gastos por propiedad y mes, con desglose por categoría.
- **Trazabilidad:** RF16 · RN15, RN16 · RNF03, RNF08, RNF09, RNF12.
- **Área responsable planificada:** Gastos y resultados.
- **Código observado:** `GastosRepository.resultadoMensual`, `InformesScreen.kt`.
- **Criterios de aceptación:** (1) Resultado = abonos efectivos del mes − gastos del mes. (2) Origen GARANTIA no se cuenta como ingreso. (3) Gastos anulados se excluyen. (4) Mostrar el desglose por categorías exigido por el RF. (5) Conciliar subtotales con total.
- **Tareas:** comprobar si existe desglose de categorías en UI; completar si falta; probar meses vacíos y resultados negativos.
- **Dependencias:** PB14, PB15. **Estado:** parcial hasta acreditar desglose y QA. **Estimación:** por estimar.

### PB17 — Consultar alertas
- **Historia:** Como propietario, quiero identificar obligaciones vencidas y contratos próximos a su fin pactado según umbrales configurados.
- **Trazabilidad:** RF17 · RN04, RN11 · RNF03, RNF09, RNF10.
- **Área responsable planificada:** Panel e informes.
- **Código observado:** `AlertasScreen.kt`; umbrales 7, 15, 30 y 60 días para fin pactado.
- **Criterios de aceptación:** (1) Filtrar contratos próximos a fin pactado según umbral. (2) Excluir contratos con fin real. (3) Identificar obligaciones vencidas con saldo positivo. (4) Permitir navegar al detalle relacionado. (5) Mostrar estado vacío y fecha de referencia clara.
- **Tareas:** incorporar o acreditar alertas de deuda vencida; probar límites de umbral y contrato finalizado.
- **Dependencias:** PB06, PB08, PB13. **Estado:** parcial: pantalla encontrada para fin pactado; no se evidencia alerta de obligaciones vencidas en `AlertasScreen`. **Estimación:** por estimar.

### PB18 — Gestionar garantía
- **Historia:** Como propietario, quiero registrar lo pactado y recibido y liquidar una garantía mediante devolución y/o aplicación a deuda sin superar lo recibido.
- **Trazabilidad:** RF18 · RN14, RN15, RN18 · RNF08, RN09, RN11, RN12.
- **Área responsable planificada:** Inquilinos y contratos.
- **Código observado:** `GarantiasScreen.kt`, `CobrosRepository.registrarRecepcionGarantia`, `liquidarGarantia`, `GarantiaEntity`.
- **Criterios de aceptación:** (1) Crear el pacto no implica recepción. (2) La recepción acumulada no supera el pactado. (3) Liquidar exige contrato finalizado. (4) Devolución + aplicación no supera el recibido. (5) Aplicación genera origen GARANTIA, excluido de ingresos efectivos.
- **Tareas:** probar recepción parcial, liquidación parcial, doble liquidación y deuda mayor/menor al recibido; mantener documentada la limitación de totales agregados.
- **Dependencias:** PB05, PB06, PB13. **Estado:** implementación encontrada con historial agregado; QA pendiente. **Estimación:** por estimar.

### PB19 — Compartir estado de cuenta
- **Historia:** Como propietario, quiero compartir el estado de cuenta y la constancia de un abono mediante la función nativa de Android.
- **Trazabilidad:** RF19 · RN03, RN10, RN17 · RNF07, RNF10, RNF13.
- **Área responsable planificada:** Gastos, resultados y compartir.
- **Código observado:** `InformesScreen.kt` usa `Intent.ACTION_SEND` para texto del estado de cuenta.
- **Criterios de aceptación:** (1) Compartir estado de cuenta con contrato y fecha de consulta. (2) Compartir constancia individual de abono con fecha, importe, medio y referencia. (3) No incluir DNI/teléfono innecesario. (4) Mostrar chooser nativo y gestionar ausencia de receptor. (5) Probar texto largo y acentos.
- **Tareas:** implementar o comprobar constancia individual de abono; revisar datos personales incluidos.
- **Dependencias:** PB09, PB11. **Estado:** parcial: estático acredita estado de cuenta, no constancia individual. **Estimación:** por estimar.

### PB20 — Consultar evolución histórica
- **Historia:** Como propietario, quiero consultar tendencias de ocupación y deuda por rango de fechas, distinguiendo una fotografía actual de un histórico.
- **Trazabilidad:** RF20 · RN01, RN08, RN10 · RNF03, RNF04, RNF09, RNF11.
- **Área responsable planificada:** Panel e informes.
- **Código observado:** `ConsultasViewModel` construye seis periodos y `InformesScreen.kt` los presenta.
- **Criterios de aceptación:** (1) Seleccionar rango de fechas. (2) Mostrar tendencias de ocupación y deuda requeridas. (3) Definir si el histórico se calcula desde movimientos actuales o snapshots; no etiquetar como reconstrucción histórica lo que no lo sea. (4) Validar cambios retroactivos y fechas sin movimientos.
- **Tareas:** formalizar semántica histórica; definir almacenamiento de snapshots/eventos solo si el alcance lo exige; ampliar filtros si procede.
- **Dependencias:** PB12, PB13, PB14, PB16. **Estado:** parcial. **Estimación:** por estimar.

### PB21 — Gestionar cargos por servicio
- **Historia:** Como propietario, quiero registrar, editar, consultar y anular cargos asociados a una renta, recalculando exigible y aplicaciones.
- **Trazabilidad:** RF21 · RN08, RN09, RN17, RN18 · RNF08, RNF09, RNF11, RNF12.
- **Área responsable planificada:** Rentas y cobros.
- **Código observado:** `CobrosScreen.kt`, `CobrosRepository.registrarCargo`, `editarCargo`, `anularCargo`.
- **Criterios de aceptación:** (1) Rechazar tipo vacío e importe no positivo. (2) Cargo vinculado a renta existente. (3) Editar/anular actualiza exigible. (4) Recalcular FIFO sin romper consistencia. (5) El cargo anulado deja de participar en cálculo.
- **Tareas:** probar cargo antes/después de pagos; verificar anulación y re-distribución; definir necesidad de historial de cambios.
- **Dependencias:** PB08, PB09, PB10. **Estado:** implementación encontrada; QA pendiente. **Estimación:** por estimar.

### PB22 — Consultar gráficos comparativos
- **Historia:** Como propietario, quiero comparar gráficamente gastos y resultado entre periodos seleccionados.
- **Trazabilidad:** RF22 · RN16 · RNF03, RNF07, RNF08.
- **Área responsable planificada:** Gastos, resultados y compartir.
- **Código observado:** `InformesScreen.kt` presenta barras Compose de cobros y gastos para seis meses; no se observa selector de rango ni comparación explícita de resultado como gráfico.
- **Criterios de aceptación:** (1) Seleccionar periodos a comparar. (2) Graficar gastos y resultado con escala y etiquetas comprensibles. (3) Diferenciar valores cero y negativos. (4) Accesibilidad mediante texto/descripcion alternativa. (5) Conciliar valores del gráfico con el informe tabular.
- **Tareas:** acordar visualización; implementar comparador de periodos; probar datos negativos, vacíos y accesibilidad.
- **Dependencias:** PB15, PB16, PB20. **Estado:** parcial. **Estimación:** por estimar.

## Trabajo transversal de calidad

| ID | Tarea | Prioridad | Relación | Entregable / aceptación | Estado |
|---|---|---|---|---|---|
| PBT01 | Corregir resumen global para excluir habitaciones de propiedades archivadas | P0 | PB01, PB12; RN01; RNF11 | Prueba de regresión con propiedad activa y archivada | Pendiente |
| PBT02 | Definir y aplicar política de respaldo Android | P0 | RNF04, RNF05; SECURITY.md | Manifiesto/XML coherentes y prueba de extracción/restauración; hasta entonces no usar datos reales | Pendiente |
| PBT03 | Habilitar `exportSchema` y versionar esquemas Room | P1 | RNF04, RNF11, RNF12, RNF13 | JSON de esquemas y prueba formal de migración v1→v3 | Pendiente |
| PBT04 | Ejecutar build Debug/Release, tests unitarios e instrumentados | P0 | Todos; RNF01, RNF04, RNF13 | Logs verificables y tabla de resultados | Pendiente |
| PBT05 | Medir rendimiento p95 conforme RNF03 | P1 | PB12, PB20, PB22 | Dataset y 30 mediciones; p95 ≤2 s o plan de corrección | Pendiente |
| PBT06 | Auditar accesibilidad y formularios | P1 | PB04–PB22; RNF06, RNF07, RNF10 | Controles ≥48 dp, contenido ≥16 sp, etiquetas y flujo de abono ≤5 interacciones principales | Pendiente |
| PBT07 | Revisar deuda histórica y política de auditoría de cargos/gastos/garantías | P1 | PB13–PB20; RNF11, RNF12 | Decisión de alcance documentada; sin presentar consultas actuales como libro temporal | Pendiente |
| PBT08 | Añadir CI de compilación y pruebas | P1 | RNF13, RNF15 | Workflow que compile y ejecute tests en PR | Pendiente |
| PBT09 | Acreditar herramientas de gestión y revisión cruzada | P2 | RNF15, RNF16 | PR revisados, tablero acordado, artefactos Figma/UML/BPMN/Word según curso | Pendiente |
| PBT10 | Preparar APK Release y GitHub Release después de QA | P1 | RNF01, RNF13, RNF15 | APK instalado/probado, tag y notas de versión | Pendiente |
| PBT11 | Consolidar documentación y archivar beta antigua | P1 | Todos | Índice sin referencias rotas; fuentes originales preservadas | En este paquete |

## Definition of Ready

Una historia está lista para desarrollo cuando tiene RF/RN/RNF identificados, alcance delimitado, criterios comprobables, dependencias conocidas y responsable confirmado por el equipo.

## Definition of Done

Una historia solo puede pasar a **Aceptada** cuando:

1. Los criterios de aceptación se ejecutan y pasan.
2. El cambio tiene pruebas automatizadas o manuales apropiadas.
3. No hay regresiones relevantes en requisitos relacionados.
4. La documentación y la matriz de trazabilidad se actualizan.
5. La evidencia registra fecha, entorno, responsable y resultado.
6. Un integrante distinto revisa el PR cuando la tarea afecta reglas de contrato o dinero.

## Historial del backlog

| Versión | Cambio |
|---|---|
| 1.0 | Consolidación inicial a partir del UML vigente, inspección estática del código y documentos del repositorio. No reconstruye iteraciones pasadas ni inventa estimaciones. |
