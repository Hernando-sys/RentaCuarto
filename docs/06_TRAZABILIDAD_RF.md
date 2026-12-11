# 06 · Requisitos funcionales y trazabilidad RF01–RF22

## Fuente y criterio

Las descripciones funcionales que siguen conservan el catálogo depurado de la sección 2.2 del archivo `docs/referencias/RentaCuarto_Proyecto_UML.docx`. El repositorio tiene 22 RF; no utilizar matrices anteriores de 23 RF.

**Importante:** «Implementación encontrada» significa que se identificaron archivos y flujos estáticos. No equivale a «probado» ni «aceptado». Ningún RF está acreditado como aprobado mientras no se adjunten pruebas ejecutadas.

Estados de implementación:
- **Encontrada:** hay pantalla/capa de datos relevante en el árbol inspeccionado.
- **Parcial:** existe parte del comportamiento, pero falta un componente del criterio original o hay una limitación conocida.
- **No encontrada:** no se localizó implementación suficiente.
- **QA pendiente:** aplica a todos los RF de este corte.

## Matriz de trazabilidad

| RF | Proceso | Comportamiento verificable del UML | Módulo / prioridad | Código relacionado observado | Estado estático / brecha principal |
|---|---|---|---|---|---|
| RF01 | Gestionar propiedades | Crear, actualizar, consultar y desactivar propiedades sin historial dependiente inconsistente. | A / Núcleo | `ui/propiedades/`, `PropiedadesRepository`, `PropiedadDao`, `PropiedadEntity.activa` | **Encontrada.** Corregir resumen global para excluir habitaciones de archivadas. |
| RF02 | Gestionar habitaciones | Crear, editar y consultar habitaciones de una propiedad; impedir baja que afecte contratos históricos. | A / Núcleo | `ui/propiedades/`, `HabitacionDao`, `HabitacionEntity` | **Encontrada.** Probar duplicados y restricciones de borrado. |
| RF03 | Consultar disponibilidad puntual | Determinar si una habitación puede alquilarse en una fecha a partir de contratos, sin guardar un estado fijo. | A / Núcleo | `ContratoDao`, `ConsultasRepository.ocupacion` | **Parcial.** Acreditar selector/consulta de disponibilidad por fecha y límites de intervalo. |
| RF04 | Gestionar inquilinos | Registrar, actualizar, buscar y consultar inquilinos por DNI, nombre y teléfono. | B / Núcleo | `ui/contratos/`, `InquilinosRepository`, `InquilinoDao` | **Encontrada.** QA de búsqueda, duplicidad y edición pendiente. |
| RF05 | Registrar contrato | Asociar habitación disponible e inquilino; registrar renta, inicio, fin pactado, primer vencimiento, garantía y adelantos pactados. | B / Núcleo | `ContratoFormScreen`, `ContratosRepository`, `ContratoDao` | **Parcial.** La política conservadora puede impedir agendar contratos futuros no solapados. |
| RF06 | Finalizar contrato | Registrar fecha fin real, preservar historial y recalcular disponibilidad; advertir de deuda/garantía pendiente. | B / Núcleo | `FinalizarContratoScreen`, `ContratosRepository`, `ConsultasRepository.avisoCierre` | **Encontrada.** Ejecutar casos con deuda, garantía y sin saldos. |
| RF07 | Consultar historial contractual | Consultar contratos pasados y vigentes por habitación o inquilino, con sus fechas y condiciones. | B / Núcleo | `ContratoDao`, `ConsultasRepository.historialHabitacion/historialInquilino`, `InformesScreen` | **Encontrada.** Verificar integridad y contenido de cada filtro. |
| RF08 | Generar rentas mensuales | Crear obligaciones de contratos aplicables al periodo sin duplicar contrato-periodo ni superar fecha fin real. | C / Núcleo | `CobrosScreen`, `CobrosViewModel`, `CobrosRepository`, `RentaDao` | **Encontrada bajo demanda.** No existe programador automático; QA pendiente. |
| RF09 | Gestionar abonos | Registrar, corregir/anular y consultar abonos con fecha, medio, importe y pagador opcional; recalcular aplicaciones y saldos. | C / Núcleo | `CobrosScreen`, `CobrosRepository`, `CalculosCobros`, `AbonoDao`, `AplicacionAbonoDao` | **Encontrada.** Ejecutar FIFO, excedentes, correcciones y anulaciones. |
| RF10 | Consultar renta individual | Mostrar para una renta específica monto base, cargos, aplicaciones, vencimiento y estado calculado. | C / Núcleo | `CobrosScreen` y Composable `RentaEconomica` | **Encontrada.** Conciliar vista con datos Room. |
| RF11 | Consultar estado de cuenta | Presentar historial ordenado de rentas, cargos y abonos, saldo acumulado y deuda o saldo a favor del contrato. | C / Núcleo | `ConsultasRepository.estadoCuenta`, `InformesScreen` | **Encontrada.** Verificar orden determinista y conciliación. |
| RF12 | Consultar ocupación consolidada | Mostrar habitaciones ocupadas, libres y porcentaje de ocupación por propiedad en fecha consultada. | D / Núcleo | `ConsultasRepository.ocupacion`, `ConsultasViewModel`, `InformesScreen`, `InicioScreen` | **Parcial.** La consulta por propiedad/fecha existe; el resumen global de Inicio puede contar habitaciones archivadas. |
| RF13 | Consultar deuda vencida | Filtrar contratos con rentas vencidas y calcular la deuda vencida de cada uno a fecha elegida. | D / Núcleo | `ConsultasRepository.deudasVencidas`, `InformesScreen` | **Parcial.** La consulta usa cargos vigentes actuales; no reconstruye auditoría histórica de versiones. |
| RF14 | Consultar cobros del mes | Sumar y listar abonos efectivos por periodo/propiedad, identificando devoluciones y aplicaciones internas por separado. | D / Núcleo | `ConsultasRepository.abonosEfectivos`, `InformesScreen` | **Parcial.** Verificar que devoluciones se modelen/listen separadas y que GARANTIA no compute como efectivo. |
| RF15 | Gestionar gastos | Registrar, editar, consultar y anular gastos con fecha, categoría, descripción, monto e inmueble. | E / Núcleo | `GastosScreen`, `GastosViewModel`, `GastosRepository`, `GastoDao` | **Encontrada.** Verificar catálogo, montos y anulación. |
| RF16 | Consultar resultado económico mensual | Mostrar cobros efectivos menos gastos para propiedad y mes, con desglose por categorías. | E / Núcleo | `GastosRepository.resultadoMensual`, `InformesScreen` | **Parcial.** Se muestran totales; acreditar o completar el desglose por categorías exigido. |
| RF17 | Consultar alertas | Identificar obligaciones que vencieron y contratos próximos a fin pactado según umbrales configurados. | D / Extensión | `AlertasScreen` | **Parcial.** La pantalla encontrada alerta por fin pactado (7/15/30/60 días); no se evidencia alerta de obligaciones vencidas en esa pantalla. |
| RF18 | Gestionar garantía | Registrar importe pactado/recibido y su devolución o aplicación a deuda al cierre, evitando sobreliquidación. | B / Extensión | `GarantiasScreen`, `CobrosRepository`, `GarantiaEntity` | **Encontrada con totales agregados.** QA y límites de bitácora pendientes. |
| RF19 | Compartir estado de cuenta | Compartir estado de cuenta y constancia de abono mediante la función nativa de Android. | C / Extensión | `InformesScreen` usa `Intent.ACTION_SEND` para estado de cuenta | **Parcial.** No se encontró en esa pantalla una acción separada para compartir constancia individual de abono. |
| RF20 | Consultar evolución histórica | Consultar tendencias de ocupación y deuda por rango de fechas, distinguiendo la foto actual del histórico. | D / Extensión | `ConsultasViewModel` genera últimos seis meses; `InformesScreen` | **Parcial.** Se muestran seis meses; falta rango elegido y la consulta no reconstruye snapshots históricos inmutables. |
| RF21 | Gestionar cargos por servicio | Registrar, editar, consultar o anular cargos vinculados a renta; recalcular exigible y aplicaciones. | C / Extensión | `CobrosScreen`, `CobrosRepository`, `CargoServicioDao` | **Encontrada.** Ejecutar escenarios cargo antes/después de abonos. |
| RF22 | Consultar gráficos comparativos | Visualizar tendencias y comparaciones gráficas de gastos y resultado entre periodos seleccionados. | D/E / Extensión | `InformesScreen` presenta barras de cobros/gastos para seis meses | **Parcial.** No se acredita selección libre de periodos ni gráfico comparativo de resultado. |

## Relaciones derivadas con reglas y RNF

La relación siguiente es una matriz de trazabilidad elaborada para ayudar a probar los requisitos; no sustituye las referencias explícitas del UML si se actualiza la especificación.

| RF | RN asociadas principales | RNF asociadas principales |
|---|---|---|
| RF01 | RN01 | RNF04, RNF11, RNF12 |
| RF02 | RN01, RN02 | RNF04, RNF11, RNF12 |
| RF03 | RN01, RN02 | RNF01, RNF09, RNF11 |
| RF04 | RN02, RN03 | RNF04, RNF07, RNF10 |
| RF05 | RN02, RN04, RN14 | RNF01, RNF04, RNF09, RNF11, RNF12 |
| RF06 | RN04, RN15, RN18 | RNF04, RNF09, RNF12, RNF13 |
| RF07 | RN02, RN04, RN07 | RNF04, RNF10 |
| RF08 | RN05, RN06, RN07 | RNF08, RNF09, RNF11, RNF12, RNF13 |
| RF09 | RN03, RN09, RN10, RN17, RN18 | RNF06, RNF08, RNF09, RNF12, RNF13 |
| RF10 | RN08, RN10, RN11 | RNF08, RNF09, RNF11 |
| RF11 | RN08, RN09, RN10, RN11, RN15 | RNF08, RNF09, RNF11, RNF12 |
| RF12 | RN01, RN02 | RNF01, RNF03, RNF04, RNF09, RNF11 |
| RF13 | RN08, RN09, RN11 | RNF03, RNF08, RNF09, RNF11 |
| RF14 | RN15, RN16 | RNF03, RNF08, RNF09, RNF11 |
| RF15 | RN13, RN18 | RNF04, RNF08, RNF09, RNF10, RNF12, RNF13 |
| RF16 | RN15, RN16 | RNF03, RNF08, RNF09, RNF12 |
| RF17 | RN04, RN11 | RNF03, RNF09, RNF10 |
| RF18 | RN14, RN15, RN18 | RNF08, RNF09, RNF11, RNF12 |
| RF19 | RN03, RN10, RN17 | RNF07, RNF10, RNF13 |
| RF20 | RN01, RN08, RN10 | RNF03, RNF04, RNF09, RNF11 |
| RF21 | RN08, RN09, RN17, RN18 | RNF08, RNF09, RNF11, RNF12 |
| RF22 | RN16 | RNF03, RNF07, RNF08 |

## Objetivos del proyecto

| Objetivo | RF asociados según UML |
|---|---|
| OE01 · Disponibilidad y coherencia contractual | RF01–RF03, RF05, RF06, RF12 |
| OE02 · Obligaciones mensuales | RF05, RF08, RF10, RF21 |
| OE03 · Cobranza y evaluación | RF09–RF11, RF13–RF14, RF17, RF19–RF20 |
| OE04 · Historial contractual | RF04–RF07, RF18 |
| OE05 · Evaluación económica | RF14–RF16, RF22 |

## Criterios de aceptación CA01–CA10

Los criterios CA01–CA10 se reproducen en `docs/05_REGLAS_DE_NEGOCIO.md` para evitar duplicar versiones. Deben ejecutarse y registrarse; no se consideran aprobados por existir en documentación.

## Regla de actualización

Cambiar estado solo cuando se adjunte: archivo/ruta de implementación, criterio probado, resultado observado, entorno, fecha y evidencia. Si el código cumple y el documento antiguo no, corregir documentación; si la implementación falla el criterio fuente, abrir historia de código; si el requisito fuente es ambiguo, registrar una decisión de cambio aprobada por el equipo/docente antes de reescribirlo.
