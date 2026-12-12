# Documentación de RentaCuarto

La especificación académica define el producto objetivo; las matrices de trazabilidad contrastan ese objetivo con código y pruebas. No son intercambiables.

## Lectura recomendada

| Orden | Documento | Propósito |
|---|---|---|
| 1 | [`../README.md`](../README.md) | Presentación, estado real y ejecución rápida. |
| 2 | [`../BACKLOG.md`](../BACKLOG.md) | Product Backlog definitivo: 22 historias, épicas, sprints retrospectivos, estimaciones, responsables y tareas técnicas. |
| 3 | [`01_DESCRIPCION_Y_ALCANCE.md`](01_DESCRIPCION_Y_ALCANCE.md) | Problema, actor, objetivos, alcance y límites. |
| 4 | [`02_INSTALACION.md`](02_INSTALACION.md) | Entorno, instalación, variantes y comandos. |
| 5 | [`03_ARQUITECTURA.md`](03_ARQUITECTURA.md) | Arquitectura realmente implementada. |
| 6 | [`04_MODELO_DE_DATOS.md`](04_MODELO_DE_DATOS.md) | Diez entidades, relaciones y migraciones Room v1→v4. |
| 7 | [`05_REGLAS_DE_NEGOCIO.md`](05_REGLAS_DE_NEGOCIO.md) | RN01–RN18 y CA01–CA10. |
| 8 | [`06_TRAZABILIDAD_RF.md`](06_TRAZABILIDAD_RF.md) | Texto fuente y estado de RF01–RF22. |
| 9 | [`16_TRAZABILIDAD_RNF.md`](16_TRAZABILIDAD_RNF.md) | Texto fuente y medición RNF01–RNF16. |
| 10 | [`07_ESTADO_Y_PENDIENTES.md`](07_ESTADO_Y_PENDIENTES.md) | Hallazgos y estado de la rama inspeccionada. |
| 11 | [`08_GUIA_DE_PRUEBAS.md`](08_GUIA_DE_PRUEBAS.md) | Tests, CA, manuales y escenarios límite. |
| 12 | [`09_GUIA_DESARROLLADORES.md`](09_GUIA_DESARROLLADORES.md) | Flujo de código, migraciones y contribución. |
| 13 | [`10_HOJA_DE_RUTA.md`](10_HOJA_DE_RUTA.md) | Fases y dependencias; el detalle está en backlog. |
| 14 | [`11_EQUIPO_Y_GESTION.md`](11_EQUIPO_Y_GESTION.md) | Responsabilidad funcional del Grupo 6, revisión cruzada y evidencia Git disponible. |
| 15 | [`12_AUDITORIA_USAGES.md`](12_AUDITORIA_USAGES.md) | Procedimiento de referencias y código sin uso. |
| 16 | [`17_AUDITORIA_INTEGRAL.md`](17_AUDITORIA_INTEGRAL.md) | Auditoría del cierre anterior 1.1.0; referencia histórica. |
| 17 | [`15_ENTREGA_FINAL_Y_VALIDACION.md`](15_ENTREGA_FINAL_Y_VALIDACION.md) | Procedimiento de entrega y registro QA del paquete 1.1.0. |
| 18 | [`18_AUDITORIA_CIERRE_1.2.0.md`](18_AUDITORIA_CIERRE_1.2.0.md) | Auditoría vigente de la copia recibida, cambios del cierre, validaciones reales y pendientes. |

## Fuentes académicas y diagramas

- [Documento UML vigente](referencias/RentaCuarto_Proyecto_UML.docx): especificación de 22 RF, 18 reglas, 16 RNF y modelo de datos.
- [Indicaciones del curso](referencias/Indicaciones_Proyecto_Curso.docx): instrucciones generales.
- [Índice de 18 figuras UML](diagramas/README.md): son modelos objetivo, no evidencia de ejecución.

## Documentos históricos

Las guías de v0.9 Beta y pruebas beta se conservan en [`historico/`](historico/README.md). No son fuente vigente para estados de la aplicación ni sustituyen el plan QA actual.

## Documentos raíz complementarios

- [`CONTEXT.md`](../CONTEXT.md): glosario del dominio.
- [`CONTRIBUTING.md`](../CONTRIBUTING.md): normas de contribución.
- [`SECURITY.md`](../SECURITY.md): tratamiento de datos personales y respaldos.
- [`CHANGELOG.md`](../CHANGELOG.md): registro de cambios.
- [`INSTRUCCIONES_ENTREGA.md`](../INSTRUCCIONES_ENTREGA.md): checklist breve de entrega.
