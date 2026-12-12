# 10 · Hoja de ruta y sprints retrospectivos de cierre

Esta hoja de ruta presenta una secuencia retrospectiva de consolidación por dependencias, no un cronograma histórico ni prueba de ejecución de ceremonias Scrum. El detalle de responsables, reviewers y estimaciones relativas está en `BACKLOG.md`.

| Fase | Objetivo | Historias/tareas principales | Criterio de cierre |
|---|---|---|---|
| 1 · Asegurar línea base | Alinear requisitos, documentación y estado real | PB01–PB22; `docs/06`, `docs/16`, PBT11 | Cada requisito tiene criterio, código, brecha y estado QA distinguido. |
| 2 · Corregir bloqueantes | Eliminar errores de integridad y privacidad | PBT01, PBT02, PB03, PB05 | Pruebas de archivado, intervalos y respaldo aprobadas. |
| 3 · Validar persistencia y economía | Probar migraciones y operaciones financieras | PBT03, PB08–PB18, PB21 | Room v1→v4, FIFO, devoluciones, cierre contractual, garantías, cargos y gastos conciliados. |
| 4 · Completar extensiones | Cerrar alertas, compartición, histórico y gráficos | PB17, PB19, PB20, PB22 | Criterios de aceptación ejecutados y documentados. |
| 5 · Acreditar RNF | Medir compatibilidad, rendimiento, accesibilidad y offline | PBT06–PBT08 | Matriz RNF con evidencias y resultados reproducibles. |
| 6 · Entrega | Publicar artefacto verificable | PBT05, PBT10–PBT11 | APK Release instalado/probado, CI, tag, Release y acta QA. |

## Estado del paquete 1.1.0 (11/12/2026)

La rama fuente incluye los cambios principales de estabilización y cobertura de RF, corrección de cancelación de estados obsoletos, versión Android 1.1.0, workflow CI incorporado en `.github/workflows/android-ci.yml` (sin run acreditado), backlog definitivo y documentación/diagramas Room v4. La compilación, KSP, tests Android, mediciones y primer run de CI siguen pendientes de ejecución externa; no se marca el cierre de QA.

## Dependencias críticas

- Disponibilidad depende de contrato e historial.
- Rentas dependen de contrato y fecha de primer vencimiento.
- Abonos dependen de rentas, cargos y aplicaciones.
- Resultado mensual depende de abonos efectivos y gastos.
- Histórico/gráficos dependen de consultas correctas y una definición explícita de qué significa «histórico».
- Release depende de compilación, pruebas y política de privacidad.

## Regla de programación

El equipo estima y asigna fechas después de confirmar disponibilidad, dependencias y responsable real. No se reconstruyen iteraciones históricas sin commits, PR o actas que las acrediten.
