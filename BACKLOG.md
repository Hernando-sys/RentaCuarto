# Product Backlog definitivo — RentaCuarto 1.1.0 / cierre documental 1.2.0

**Proyecto:** Desarrollo de Sistemas Móviles · UNMSM · FISI · **Grupo 6**  
**Corte documental:** 11/12/2026  
**Fuente de alcance:** `docs/referencias/RentaCuarto_Proyecto_UML.docx`  
**Base de código:** `RentaCuarto-main.zip`, contrastado con el commit `16beb980d9a2ad025af53cbeee97cebb5b21b531` (`main`) y el árbol Git `33d1c90cc7db1adb95ca031a37746f6df4ef3739`. El ZIP de cierre 1.2.0 es una copia derivada; no se ha creado un commit ni se han subido los cambios a GitHub.

> Este backlog consolida el producto, el cierre técnico y la evidencia disponible. Los estados «implementado estáticamente» se refieren a código y conexiones localizadas; no significan que la historia haya superado QA. Las estimaciones son **retrospectivas de tamaño relativo**, reconstruidas para ordenar el alcance final; no son horas registradas, compromisos históricos ni velocidad Scrum real.

## 1. Convenciones de gestión

| Campo | Convención |
|---|---|
| Prioridad | `P0` bloqueante de integridad/privacidad; `P1` requisito núcleo; `P2` extensión del UML. Se conserva además la clasificación Núcleo/Extensión del UML. |
| Estimación | Fibonacci retrospectivo: 1, 2, 3, 5, 8 puntos. No equivale a horas ni acredita trabajo individual. |
| Sprint | Agrupación retrospectiva por dependencias para explicar el orden del producto. No afirma que esas iteraciones se ejecutaran con esas fechas o ceremonias. |
| Implementación | `Encontrada`, `Encontrada con límite documentado`, `Configurada`, `Parcial` o `Pendiente`. |
| QA | `Pendiente de ejecución`, `No medido`, `Evidencia externa no disponible` o estado concreto reproducible. No se usa «Aceptada» sin evidencia. |
| Responsable | Responsable funcional acordado para el cierre, no atribución automática de autoría histórica. |
| Revisor | Segunda revisión prevista según la matriz de revisión cruzada del UML y la distribución acordada. La asignación no implica que ya exista una aprobación. |

## 2. Resumen del producto y épicas

| Épica | Alcance | Historias | Prioridad UML | Responsable funcional |
|---|---|---|---|---|
| E01 · Administración de inmuebles | Propiedades, habitaciones y disponibilidad calculada. | PB01–PB03 | Núcleo | Huanacuni Gomez Jean Carlos |
| E02 · Personas, contratos y garantías | Inquilinos, contratos, historial y depósito en garantía. | PB04–PB07, PB18 | Núcleo + Extensión | Quispe Ñahui Alvaro Jesus |
| E03 · Rentas y cobranza | Rentas, abonos, estado de cuenta y cargos. | PB08–PB11, PB21 | Núcleo + Extensión | Quispe Carbajal Kevin Hernando |
| E04 · Panel, alertas y consultas | Ocupación, deuda, cobros, alertas y evolución histórica. | PB12–PB14, PB17, PB20 | Núcleo + Extensión | Tafur Ari Marco Alejandro |
| E05 · Gastos y evaluación económica | Gastos, resultados, constancias y gráficos. | PB15, PB16, PB19, PB22 | Núcleo + Extensión | Contreras Peña Rodrigo |
| E06 · Plataforma, calidad y entrega | Seguridad, Room, concurrencia, pruebas, CI, accesibilidad, KDoc, textos de UI y documentación. | PBT01–PBT13 | Transversal | Equipo completo; líderes indicados por tarea |

**Cobertura estática del catálogo:** 22 RF con rutas de implementación identificadas en UI/dominio/persistencia. RF13 y RF20 mantienen el límite temporal descrito en la sección 6. **QA de aceptación de los 22 RF: pendiente de ejecución Android.**

## 3. Organización retrospectiva por sprints

| Sprint de consolidación | Objetivo | Historias / tareas | Entregable verificable |
|---|---|---|---|
| S0 · Fundamentos y persistencia | Proteger datos y establecer la base técnica. | PB01–PB03; PBT01, PBT03, PBT04. | Gestión de inmuebles, disponibilidad por fecha, respaldo configurado, Room v4 y control de estados de consulta. |
| S1 · Personas y contratación | Completar la vida contractual y sus condiciones. | PB04–PB07, PB18; PBT02, PBT06. | Inquilinos, contratos, historial, finalización y liquidación de garantía. |
| S2 · Cobranza | Asegurar obligación, abono, cargos y conciliación. | PB08–PB11, PB21; PBT02, PBT06. | FIFO, movimientos de cobro/devolución/garantía y estado de cuenta. |
| S3 · Consulta y resultado | Entregar indicadores, alertas, históricos y comparativos. | PB12–PB17, PB19–PB20, PB22. | Ocupación, deuda, alertas, resultados por categoría, compartir y rango mensual. |
| S4 · Aseguramiento y entrega académica | Cerrar evidencias externas y empaquetar una versión evaluable. | PBT05, PBT07–PBT11. | CI, ejecución Android, mediciones RNF, documentación y Release después de QA. |

La secuencia anterior es una **reconstrucción lógica**. El ZIP no contiene actas, fechas de sprint ni tablero Jira que acrediten estas iteraciones como eventos históricos.

## 4. Historias de usuario — backlog de producto

### E01 · Administración de inmuebles

| ID | Historia de usuario / aceptación | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Código de referencia | Implementación / QA |
|---|---|---|---:|---:|---|---|---|---|
| PB01 | Como propietario, quiero crear, editar, consultar, archivar y reactivar propiedades sin perder sus dependencias históricas. **Aceptación:** alta/edición conserva relaciones; archivado oculta solo de vistas activas; reactivación restaura listado; consolidado no cuenta sus habitaciones. | RF01 · RN01 · RNF04, RNF11, RNF12 | P1 · Núcleo | 3 | Huanacuni Gomez Jean Carlos / Quispe Ñahui Alvaro Jesus | S0 | `PropiedadesScreen`, `PropiedadesViewModel`, `PropiedadesRepository`, `PropiedadDao`, `PropiedadEntity.activa`, `InicioScreen` | Encontrada; defecto de resumen corregido. QA pendiente. |
| PB02 | Como propietario, quiero mantener habitaciones por propiedad y conservar las que tengan contratos históricos. **Aceptación:** propiedad activa obligatoria; código duplicado rechazado; el borrado se restringe si hay contratos; ocupación deriva de contratos. | RF02 · RN01, RN02 · RNF04, RNF11, RNF12 | P1 · Núcleo | 3 | Huanacuni Gomez Jean Carlos / Quispe Ñahui Alvaro Jesus | S0 | `HabitacionFormScreen`, `ActualizarHabitacionScreen`, `HabitacionesViewModel`, `HabitacionDao`, `HabitacionEntity` | Encontrada. QA de restricciones/FK pendiente. |
| PB03 | Como propietario, quiero consultar la disponibilidad de una habitación en una fecha seleccionada. **Aceptación:** inicio ocupa; fin real libera en la fecha definida por la consulta; contratos futuros se consideran solo dentro de su intervalo; la fecha elegida se usa en el formulario. | RF03 · RN01, RN02 · RNF01, RNF09, RNF11 | P1 · Núcleo | 5 | Huanacuni Gomez Jean Carlos / Quispe Ñahui Alvaro Jesus | S0 | `ContratoDao.habitacionesOcupadas`, `PropiedadesRepository.habitacionesOcupadas`, `HabitacionesViewModel.idsOcupadasEn`, `ContratoFormScreen` | Encontrada. Pruebas de límites y disponibilidad futura pendientes. |

### E02 · Personas, contratos y garantías

| ID | Historia de usuario / aceptación | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Código de referencia | Implementación / QA |
|---|---|---|---:|---:|---|---|---|---|
| PB04 | Como propietario, quiero registrar, editar, buscar y consultar inquilinos por DNI, nombre y teléfono. **Aceptación:** DNI único; búsqueda por campos definidos; edición conserva contratos; errores comprensibles. | RF04 · RN02, RN03 · RNF04, RNF07, RNF10 | P1 · Núcleo | 3 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1 | `InquilinosScreen`, `InquilinosViewModel`, `InquilinosRepository`, `InquilinoDao` | Encontrada. QA de búsqueda/duplicidad pendiente. |
| PB05 | Como propietario, quiero registrar un contrato para una habitación disponible e inquilino válido, con condiciones económicas y fechas pactadas. **Aceptación:** validación transaccional; rechaza solapamiento; garantía pactada no significa recibida; fin pactado no libera la habitación; se permite nuevo inicio después de fin real confirmado. | RF05 · RN02, RN04, RN14 · RNF01, RN04, RN09, RN10, RN11, RN12 | P0 · Núcleo | 8 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1 | `ContratoFormScreen`, `ContratosViewModel`, `ContratosRepository.registrar`, `ContratoDao` | Encontrada. La restricción conservadora sigue RN04; QA de intervalos pendiente. |
| PB06 | Como propietario, quiero finalizar un contrato con fecha real, conservar su historial y recalcular sus obligaciones. **Aceptación:** fecha real válida/no futura; no altera fin pactado; anula sin borrar rentas con vencimiento posterior; redistribuye abonos dentro de transacción; informa deuda/garantía. | RF06 · RN04, RN06, RN15, RN18 · RNF04, RNF09, RNF10, RNF12, RNF13 | P0 · Núcleo | 5 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1 | `FinalizarContratoScreen`, `ContratosRepository.finalizar`, `RentaDao`, `ReconciliadorCobros`, `ConsultasRepository.avisoCierre` | Encontrada. Regresión instrumentada añadida; ejecución pendiente. |
| PB07 | Como propietario, quiero consultar contratos vigentes y pasados por habitación o inquilino. **Aceptación:** filtros devuelven contratos relacionados, conservan fechas/condiciones y presentan estado vacío. | RF07 · RN02, RN04, RN07 · RNF04, RNF10 | P1 · Núcleo | 3 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1 | `ContratoDao.historialHabitacion`, `historialInquilino`, `ConsultasRepository`, `InformesScreen` | Encontrada. QA de filtros e historial pendiente. |
| PB18 | Como propietario, quiero registrar lo pactado/recibido de garantía y liquidar solo lo disponible entre devolución y aplicación a deuda. **Aceptación:** recepción no excede pacto; liquidación requiere fin real; devolución + aplicación no supera recibido; garantía se separa de efectivo; no se alteran cargos luego de liquidar. | RF18 · RN14, RN15, RN18 · RNF08, RN09, RN11, RN12 | P2 · Extensión | 5 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1 | `GarantiasScreen`, `GarantiaEntity`, `GarantiaDao`, `CobrosRepository.registrarRecepcionGarantia`, `liquidarGarantia` | Encontrada con límite: se guardan totales agregados, no un libro por evento. QA pendiente. |

### E03 · Rentas y cobranza

| ID | Historia de usuario / aceptación | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Código de referencia | Implementación / QA |
|---|---|---|---:|---:|---|---|---|---|
| PB08 | Como propietario, quiero generar la renta mensual de un contrato sin duplicar contrato-periodo ni exceder fin real. **Aceptación:** idempotencia; primer periodo válido; vencimiento no posterior al fin real; abonos previos se redistribuyen al crear la renta. | RF08 · RN05, RN06, RN07 · RNF08, RNF09, RNF11, RNF12, RNF13 | P1 · Núcleo | 5 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S2 | `CobrosScreen`, `CobrosViewModel.generarRenta`, `CobrosRepository.generarRenta`, `RentaDao` | Encontrada bajo demanda; no existe programación automática. QA pendiente. |
| PB09 | Como propietario, quiero registrar, consultar, corregir, anular y devolver abonos, manteniendo FIFO y trazabilidad. **Aceptación:** importes positivos; fechas no futuras; tercero pagador permitido; excedente a favor; corrección/anulación no destruye original; devolución enlaza al abono y acumulada ≤ original; aplicaciones se recalculan. | RF09 · RN03, RN09, RN10, RN17, RN18 · RNF06, RN08, RN09, RN12, RN13 | P0 · Núcleo | 8 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S2 | `CobrosScreen`, `CobrosViewModel`, `CobrosRepository`, `ReconciliadorCobros`, `CalculosCobros`, `AbonoDao`, `AplicacionAbonoDao` | Encontrada. Regresiones ampliadas; QA Android pendiente. |
| PB10 | Como propietario, quiero consultar una renta con su base, cargos, vencimiento, aplicaciones y saldo. **Aceptación:** cargos anulados no incrementan exigible; saldo/estado concilian con aplicaciones; renta anulada se identifica como no exigible. | RF10 · RN08, RN10, RN11 · RNF08, RN09, RN11 | P1 · Núcleo | 3 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S2 | `CobrosScreen`, `RentaEconomica`, `CobrosViewModel`, `CalculosCobros.estadoRenta` | Encontrada. Conciliación funcional pendiente. |
| PB11 | Como propietario, quiero consultar movimientos cronológicos del contrato, el saldo acumulado y el saldo a favor/deuda. **Aceptación:** rentas/cargos/abonos/devoluciones/garantía aparecen diferenciados; orden determinista; total conciliable. | RF11 · RN08, RN09, RN10, RN11, RN15 · RNF08, RN09, RN11, RN12 | P1 · Núcleo | 5 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S2 | `ConsultasRepository.estadoCuenta`, `MovimientoCuenta`, `InformesScreen` | Encontrada. QA de conciliación pendiente. |
| PB21 | Como propietario, quiero registrar, corregir y anular cargos vinculados a una renta recalculando el exigible y FIFO. **Aceptación:** importe válido; cargo de renta anulada/cerrada bloqueado; cambio redistribuye aplicaciones; liquidación de garantía protege los importes históricos. | RF21 · RN08, RN09, RN17, RN18 · RNF08, RN09, RN11, RN12 | P2 · Extensión | 5 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S2 | `CobrosScreen`, `CobrosRepository.registrarCargo/editarCargo/anularCargo`, `CargoServicioDao`, `ReconciliadorCobros` | Encontrada. Regresión económica pendiente de ejecución. |

### E04 · Panel, alertas y consultas

| ID | Historia de usuario / aceptación | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Código de referencia | Implementación / QA |
|---|---|---|---:|---:|---|---|---|---|
| PB12 | Como propietario, quiero conocer ocupación y disponibilidad por inmueble y en consolidado activo. **Aceptación:** ocupadas + libres = total; propiedad archivada excluida en panel activo; porcentaje no divide entre cero. | RF12 · RN01, RN02 · RNF01, RNF03, RNF04, RNF09, RNF11 | P1 · Núcleo | 5 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S3 | `ConsultasRepository.ocupacion`, `ConsultasViewModel`, `InicioScreen`, `InformesScreen` | Encontrada; resumen global corregido. QA pendiente. |
| PB13 | Como propietario, quiero consultar contratos con deuda vencida a una fecha de corte y por propiedad. **Aceptación:** solo vencimientos anteriores al corte; pagos/devoluciones se consideran por fecha; pagos se aplican FIFO; solo saldos positivos se listan. | RF13 · RN08, RN09, RN11 · RNF03, RNF08, RNF09, RNF11 | P1 · Núcleo | 5 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S3 | `ConsultasRepository.deudasVencidas`, `AbonoDao`, `InformesScreen`, `AlertasScreen` | Encontrada con límite temporal: no reconstruye versiones antiguas de cargos editados. QA pendiente. |
| PB14 | Como propietario, quiero consultar cobros mensuales separados por efectivo, devoluciones y aplicaciones de garantía. **Aceptación:** filtra por propiedad/mes; efectivo se informa como ingreso; devolución se resta y se lista separada; garantía no cuenta como ingreso; detalle y total concilian. | RF14 · RN15, RN16 · RNF03, RNF08, RNF09, RNF11 | P1 · Núcleo | 5 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S3 | `ConsultasRepository.movimientosCobro`, `abonosEfectivos`, `AbonoDao`, `InformesScreen` | Encontrada. Conciliación por periodo pendiente. |
| PB17 | Como propietario, quiero recibir alertas de deuda vencida y contratos próximos a fin pactado. **Aceptación:** umbrales 7/15/30/60 días; excluir contratos finalizados; deuda con saldo positivo; fecha de referencia y navegación claras. | RF17 · RN04, RN11 · RNF03, RNF09, RNF10 | P2 · Extensión | 3 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S3 | `AlertasScreen`, `ConsultasViewModel.cargarDeudasAlerta`, `ConsultasRepository.deudasVencidas` | Encontrada. QA de umbrales y navegación pendiente. |
| PB20 | Como propietario, quiero consultar ocupación/deuda y evolución mensual dentro de un rango seleccionado. **Aceptación:** rango inclusivo válido; meses sin datos se representan; se distingue fecha de movimiento de foto de ocupación; límite de edición retroactiva visible. | RF20 · RN01, RN08, RN10 · RNF03, RNF04, RNF09, RNF11 | P2 · Extensión | 8 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S3 | `PeriodosUtils.rango`, `ConsultasViewModel.consultar`, `ConsultasRepository`, `InformesScreen` | Encontrada con límite: cargos/gastos editados no tienen historial de versiones. QA pendiente. |

### E05 · Gastos y evaluación económica

| ID | Historia de usuario / aceptación | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Código de referencia | Implementación / QA |
|---|---|---|---:|---:|---|---|---|---|
| PB15 | Como propietario, quiero registrar, editar, consultar y anular gastos por propiedad, fecha y categoría. **Aceptación:** catálogo de seis categorías; importe positivo; anulación lógica; gasto anulado excluido de los informes. | RF15 · RN13, RN18 · RNF04, RN08, RN09, RN10, RN12, RN13 | P1 · Núcleo | 5 | Contreras Peña Rodrigo / Tafur Ari Marco Alejandro | S3 | `GastosScreen`, `GastosViewModel`, `GastosRepository`, `GastoDao` | Encontrada. QA por categoría/anulación pendiente. |
| PB16 | Como propietario, quiero consultar cobros netos menos gastos con desglose por categorías. **Aceptación:** resultado = cobros efectivos brutos − devoluciones del periodo − gastos; garantía excluida; anulados excluidos; suma de categorías concilia. | RF16 · RN15, RN16 · RNF03, RNF08, RNF09, RNF12 | P1 · Núcleo | 5 | Contreras Peña Rodrigo / Tafur Ari Marco Alejandro | S3 | `GastosRepository.resultadoMensual`, `CalculosCobros.resultadoOperativo`, `GastosScreen`, `InformesScreen` | Encontrada; QA financiera pendiente. |
| PB19 | Como propietario, quiero compartir estado de cuenta y constancia individual de abono desde Android. **Aceptación:** usa chooser nativo; incluye datos necesarios del movimiento; no incluye DNI/teléfono innecesarios; distingue devolución y garantía de abono efectivo. | RF19 · RN03, RN10, RN17 · RNF07, RNF10, RNF13 | P2 · Extensión | 3 | Contreras Peña Rodrigo / Tafur Ari Marco Alejandro | S3 | `InformesScreen`, `CobrosScreen`, `Intent.ACTION_SEND` | Encontrada. Prueba de chooser/dispositivos pendiente. |
| PB22 | Como propietario, quiero comparar visualmente gastos y resultados entre meses de un rango. **Aceptación:** rango seleccionado; valores positivos/negativos; ejes/totales comprensibles; datos derivados de movimientos Room, sin muestras ficticias en Release. | RF22 · RN16 · RNF03, RNF07, RNF08 | P2 · Extensión | 5 | Contreras Peña Rodrigo / Tafur Ari Marco Alejandro | S3 | `GraficoComparativoEconomico.kt`, `ConsultasViewModel`, `InformesScreen` | Encontrada. Validación visual/accesibilidad y datos límite pendiente. |

**Total de estimación retrospectiva de producto:** 105 puntos. No es una medición de velocidad del grupo ni una estimación de horas persona.

## 5. Trabajo técnico transversal

| ID | Tarea técnica / entregable | Trazabilidad | Prioridad | SP retrospectivos | Responsable / revisor | Sprint | Estado de implementación | Validación / cierre pendiente |
|---|---|---|---:|---:|---|---|---|---|
| PBT01 | Ocupación de inmuebles archivados y política de backup/transferencia Android. | RF01, RF12 · RNF04, RNF05 | P0 | 3 | Huanacuni Gomez Jean Carlos / Quispe Ñahui Alvaro Jesus | S0 | Código y XML actualizados. | Probar Android Auto Backup/Device Transfer y archivo/reactivación en dispositivo. |
| PBT02 | Integridad financiera después de fin real y liquidación de garantía; devoluciones enlazadas y reconciliación FIFO. | RF06, RF09, RF14, RF18, RF21 · RN06, RN08–RN10, RN15, RN17, RN18 | P0 | 8 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S1–S2 | Reglas/transacciones implementadas; rentas posteriores anuladas sin borrado; cargo protegido tras liquidación. | Ejecutar todos los escenarios de devolución, liquidación parcial/total, corrección y fallo intermedio. |
| PBT03 | Exportación de esquema Room y migración incremental v1→v4. | RNF04, RNF11–RNF13 | P0 | 8 | Huanacuni Gomez Jean Carlos / Quispe Carbajal Kevin Hernando | S0 | `exportSchema=true`, KSP `room.schemaLocation`, migración v3→v4, snapshot `4.json` versionado y prueba instrumentada añadida. | Ejecutar KSP/Room, versionar JSON reales, abrir base previa con Room y comprobar datos/FK en emulador. |
| PBT04 | Concurrencia y estado de pantalla: evitar dobles operaciones y respuestas de consultas fuera de orden. | RNF11, RNF12 | P1 | 3 | Huanacuni Gomez Jean Carlos / Tafur Ari Marco Alejandro | S0 | `Mutex` en operaciones económicas; cancelación de consultas de informe/alerta/resultado; cancelación de revisión de cierre; se añadió cancelación antes de mutaciones de gastos. | Pruebas de taps repetidos, consultas rápidas seguidas y cambio de selección durante consultas. |
| PBT05 | CI Android para build y tests unitarios en push/PR. | RNF13, RNF15 | P1 | 3 | Huanacuni Gomez Jean Carlos / Quispe Ñahui Alvaro Jesus | S4 | Se incorporó `.github/workflows/android-ci.yml` con jobs de build/unitarios e instrumentadas; sin ejecución acreditada. | Primer run de Actions pendiente; confirmar instalación efectiva de SDK 37, Gradle 9.6.0, AGP 9.5.3 y JDK 25 en runner. |
| PBT06 | Ejecutar y ampliar regresión unitaria/instrumentada de dominio, Room y migraciones. | RNF11, RNF12, RNF13 | P1 | 5 | Quispe Ñahui Alvaro Jesus / Quispe Carbajal Kevin Hernando | S1–S4 | Archivos de prueba presentes y ampliados. | Ejecutar `testDebugUnitTest` y `connectedDebugAndroidTest`; registrar fallos, logs y APIs. |
| PBT07 | Medición de rendimiento del panel con dataset RNF02/RNF03. | RNF02, RNF03 | P1 | 5 | Tafur Ari Marco Alejandro / Contreras Peña Rodrigo | S4 | Procedimiento y dataset definidos en QA. | No medido: 10 propiedades, 100 habitaciones, 24 meses, 30 aperturas, p95 ≤2 s en equipo 3 GB/720×1280. |
| PBT08 | Auditoría de accesibilidad, usabilidad y mensajes de UI. | RNF06, RNF07, RNF10 | P1 | 5 | Contreras Peña Rodrigo / Tafur Ari Marco Alejandro | S4 | Compose/Material3 y textos español existentes; no equivale a auditoría. | Contar ≤5 interacciones para registrar abono, medir 48×48 dp, fuente 16 sp, TalkBack y errores comprensibles. |
| PBT09 | Definir límite del histórico financiero y documentar decisión sobre versionado de cargos/gastos y bitácora detallada de garantía. | RF13, RF18, RF20 · RNF04, RNF11, RNF12 | P2 | 3 | Quispe Carbajal Kevin Hernando / Quispe Ñahui Alvaro Jesus | S4 | Limitación documentada; no se amplió el modelo de diez entidades fuera del alcance aprobado. | La necesidad de snapshots/versionado requiere acuerdo docente/equipo antes de cambiar UML/modelo. |
| PBT10 | Evidencia de gestión colaborativa: PR revisadas, Figma, Jira/tablero y BPMN si el curso los exige. | RNF15, RNF16 | P1 | 3 | Equipo completo · coordinación documental: Huanacuni Gomez Jean Carlos | S4 | Se verificó GitHub al 11/12/2026: 15 commits visibles, 2 ramas, 1 PR fusionada; no hay reviews registradas para PR #1. No hay evidencia Jira/Figma/BPMN dentro del ZIP. | Adjuntar export/URL/capturas y asociar evidencia a integrantes; no inventar actividades. |
| PBT11 | Sincronizar documentación, diagramas, guía de entrega y preparar release con versión 1.1.0. | RF01–RF22 · RNF14–RNF16 | P1 | 5 | Huanacuni Gomez Jean Carlos / Equipo completo | S4 | Documentación y diagramas Room v4 actualizados; versión de app incrementada a 1.1.0. | Ejecutar build Release, instalar, comprobar ausencia de datos de demo y publicar tag/Release solo tras QA. |
| PBT12 | Unificar catálogo de categorías de gasto y retirar utilidades heredadas sin consumidor de producción. | RF15 · RN13 · RNF10, RNF12 | P1 | 2 | Contreras Peña Rodrigo / Quispe Carbajal Kevin Hernando | S3 | Catálogo único `CategoriasGasto` compartido por UI y Repository; se retiró `ultimosSeis`, reemplazado por consulta de rango y tests actualizados. | Compilar y ejecutar `CategoriasGastoTest` y `PeriodosUtilsTest` con Gradle en CI. |
| PBT13 | Documentar funciones Kotlin y depurar textos de interfaz que exponían detalles internos. | RNF10, RNF14 | P1 | 3 | Huanacuni Gomez Jean Carlos / Contreras Peña Rodrigo | S4 | KDoc añadido a 314/320 declaraciones; seis overrides de framework excluidos con justificación. Textos de UI revisados para retirar referencias técnicas e IDs internos localizados. | Revisión funcional por el equipo, comprobación de textos en emulador y validación de compilación pendientes. La asignación refleja responsabilidades acordadas, no autoría demostrada. |

**Total de estimación retrospectiva de trabajo transversal:** 56 puntos. **Suma de backlog de producto + transversal: 161 puntos.** No representa el esfuerzo individual efectivamente invertido.

## 6. Responsabilidades acordadas y revisión cruzada

La asignación funcional sigue el reparto del Grupo 6 y los módulos RF del UML. Los cinco integrantes participan de la integración, pruebas de regresión y demo; la revisión cruzada se distribuye así:

| Responsable funcional | Requisitos | Revisor secundario | Revisión transversal |
|---|---|---|---|
| Huanacuni Gomez Jean Carlos | RF01–RF03; arquitectura, persistencia e integración | Quispe Ñahui Alvaro Jesus | Quispe Carbajal Kevin Hernando revisa ER/Room/migraciones. |
| Quispe Ñahui Alvaro Jesus | RF04–RF07, RF18; inquilinos, contratos e historial | Quispe Carbajal Kevin Hernando | Revisa validaciones contractuales y pruebas de integridad. |
| Quispe Carbajal Kevin Hernando | RF08–RF11, RF21; rentas, cobranza y cargos | Quispe Ñahui Alvaro Jesus | Revisa FIFO, devoluciones, saldos y consistencia económica. |
| Tafur Ari Marco Alejandro | RF12–RF14, RF17, RF20; panel, alertas y consultas | Contreras Peña Rodrigo | Revisa consultas, indicadores, fechas y rangos. |
| Contreras Peña Rodrigo | RF15, RF16, RF19, RF22; gastos, resultados y compartir | Tafur Ari Marco Alejandro | Revisa categorías, resultado, constancias y gráficos. |

La matriz reproduce responsabilidades y revisión acordadas. No se usa para inferir la autoría de commits ni para certificar revisiones que no aparecen registradas.

## 7. Evidencia histórica de GitHub (consulta al 11/12/2026)

| Elemento | Evidencia visible | Lectura válida |
|---|---|---|
| Ramas | `main` y `chore/limpieza-repositorio` | Dos ramas visibles al momento de consulta. No consta una rama permanente por cada módulo. |
| Commits | 15 commits visibles en el historial consultado | 10 asociados al login `jeanhg` (incluido merge), 4 con autor textual `kevin` bajo la cuenta `Hernando-sys` y 1 con autor `Marco Tafur` / login `marcoalejandrotafurari-wq`. El alias `kevin` no se atribuye a una persona sin confirmación. |
| Pull requests | PR #1 `chore: normalizar configuracion`, fusionada el 23/11/2026; 1 commit, 25 archivos | Existe un flujo de PR usado al menos una vez. |
| Reviews | La consulta de reviews de PR #1 devolvió una lista vacía | No hay revisión formal visible para esa PR. |
| ZIP entregado | No incluye directorio `.git` | El paquete permite revisar el estado fuente, pero no reconstruir commits locales ni autoría de cada archivo. |

Los commits visibles se concentran en dos identidades Git; las responsabilidades funcionales de los cinco integrantes se documentan como acuerdo de organización del cierre. No hay evidencia suficiente para atribuir porcentajes, commits, PR o módulos implementados a cada integrante. El trabajo fuera de Git requeriría actas, archivos, capturas o validación individual adicional.

## 8. Definition of Ready (DoR)

Una historia está lista para tomarse cuando tiene identificador y RF/RN/RNF relacionados, actor/valor, criterios verificables, prioridad, tamaño relativo, dependencias, responsable funcional y revisor acordados, y una referencia de código o componente objetivo.

## 9. Definition of Done (DoD)

Una historia puede marcarse **Implementada** cuando su flujo está conectado UI → ViewModel → Repository → DAO/Room, las reglas originales se respetan, los casos límite están tratados, no hay placeholders/datos ficticios en Release, la documentación está sincronizada y se añade regresión pertinente. Para marcarla **Aceptada**, además debe ejecutarse la prueba correspondiente, adjuntar log/evidencia con commit/build, dispositivo/API y fecha, pasar revisión cruzada y no tener defectos bloqueantes abiertos. Los RNF cuantitativos solo se cierran con medición real.

## 10. Estado de cierre del backlog

El paquete de cierre documental 1.2.0 amplía PBT05 y añade PBT13. La versión Android continúa en `1.1.0` (`versionCode=4`) porque no se ejecutaron Gradle/KSP/tests ni se generó un APK. El reporte del corte actual está en `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

- **RF:** 22/22 con implementación estática localizada; QA de aceptación Android pendiente.
- **RN:** 18/18 conservadas como fuente; pruebas de escenarios límite pendientes de ejecución.
- **RNF:** 16/16 mantenidos. Stack y configuración tienen evidencia estática; RNF02/RNF03, RNF06/RNF07, RNF13 y artefactos RNF15/RNF16 requieren evidencia externa o ejecución.
- **Pendientes que sí pueden cerrarse en el paquete:** versionado de aplicación 1.1.0, backlog, roles funcionales, notas de historial Git verificable, CI configurado, documentación y diagramas Room v4, corrección de cancelación de consultas desactualizadas.
- **Pendientes externos:** ejecutar Gradle/KSP/JUnit/Android instrumentation, medir rendimiento/accesibilidad, validar backup real, completar evidencia Jira/Figma/BPMN si existe y ejecutar revisión cruzada acreditada.

## 11. Historial de actualización

| Versión | Cambio |
|---|---|
| 1.0.0 | Base funcional con diez entidades Room y documentación inicial. |
| 1.1.0 | Consolidación del backlog, responsables Grupo 6, estimaciones retrospectivas, evidencia Git separada de responsabilidades, tareas transversales, catálogo de gastos centralizado, limpieza de utilidad sin uso en producción, límites QA y diagramas Room v4. |
