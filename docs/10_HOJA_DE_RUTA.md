# 10 · Hoja de ruta de consolidación

Esta hoja de ruta es una secuencia de dependencias, no un cronograma con fechas ni prueba de trabajo realizado. El detalle de historias está en el Product Backlog de la raíz.

| Fase | Objetivo | Historias/tareas principales | Criterio de cierre |
|---|---|---|---|
| 1 · Asegurar línea base | Alinear requisitos, documentación y estado real | PB01–PB22; `docs/06`, `docs/16`, PBT11 | Cada requisito tiene criterio, código, brecha y estado QA distinguido. |
| 2 · Corregir bloqueantes | Eliminar errores de integridad y privacidad | PBT01, PBT02, PB03, PB05 | Pruebas de archivado, intervalos y respaldo aprobadas. |
| 3 · Validar persistencia y economía | Probar migraciones y operaciones financieras | PBT03, PB08–PB18, PB21 | Room v1→v4, FIFO, devoluciones, cierre contractual, garantías, cargos y gastos conciliados. |
| 4 · Completar extensiones | Cerrar alertas, compartición, histórico y gráficos | PB17, PB19, PB20, PB22 | Criterios de aceptación ejecutados y documentados. |
| 5 · Acreditar RNF | Medir compatibilidad, rendimiento, accesibilidad y offline | PBT04–PBT07 | Matriz RNF con evidencias y resultados reproducibles. |
| 6 · Entrega | Publicar artefacto verificable | PBT08–PBT10 | APK Release instalado/probado, CI, tag, Release y acta QA. |

## Estado del paquete de correcciones (11/12/2026)

La copia fuente incorpora cambios de las fases de estabilización y completitud funcional; esto no significa que la fase QA esté cerrada. PBT01 y PBT02 tienen cambios de código; PBT03 tiene `exportSchema=true`, KSP configurado y migración v3→v4, pero faltan los snapshots JSON generados por Room. PBT04–PBT06 y PBT08–PBT10 continúan pendientes de ejecución/evidencia.

## Dependencias críticas

- Disponibilidad depende de contrato e historial.
- Rentas dependen de contrato y fecha de primer vencimiento.
- Abonos dependen de rentas, cargos y aplicaciones.
- Resultado mensual depende de abonos efectivos y gastos.
- Histórico/gráficos dependen de consultas correctas y una definición explícita de qué significa «histórico».
- Release depende de compilación, pruebas y política de privacidad.

## Regla de programación

El equipo estima y asigna fechas después de confirmar disponibilidad, dependencias y responsable real. No se reconstruyen iteraciones históricas sin commits, PR o actas que las acrediten.
