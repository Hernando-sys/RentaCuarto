# 11 · Equipo, responsabilidades y colaboración

La tabla conserva la distribución **planificada** que aparece en la documentación del proyecto. No es una afirmación de autoría ni acredita que cada persona haya completado el módulo asignado.

| Área planificada | RF | Responsabilidad |
|---|---|---|
| Inmuebles y habitaciones | RF01–RF03 | Propiedades, habitaciones, disponibilidad, integridad y pruebas de archivo. |
| Inquilinos, contratos y garantías | RF04–RF07, RF18 | Datos de inquilinos, vigencia, cierre contractual y garantía. |
| Rentas, cargos y abonos | RF08–RF11, RF21 | Generación de rentas, FIFO, cargos, correcciones y estados de cuenta. |
| Panel y consultas | RF12–RF14, RF17, RF20 | Ocupación, deuda, cobros, alertas e históricos. |
| Gastos y evaluación económica | RF15–RF16, RF19, RF22 | Gastos, resultados, compartir y gráficos comparativos. |

La asignación nominal del grupo se conserva en el material académico del equipo y debe confirmarse antes de incluir nombres como responsables reales del backlog.

## Cómo acreditar contribuciones

Para cada integrante reunir:

- Commits propios relacionados con una historia o corrección.
- PR abiertos/cerrados y archivos modificados.
- Revisiones de PR y comentarios técnicos.
- Issues, pruebas ejecutadas, evidencias y documentos elaborados.
- Actas o acuerdos del equipo cuando el trabajo no se refleja en Git.

No atribuir porcentajes de participación únicamente por número de commits. Un commit compartido, squash merge o trabajo fuera de Git puede requerir evidencia complementaria.

## Flujo de trabajo

1. Seleccionar historia PB y abrir issue/tarea.
2. Confirmar responsable, criterio de aceptación y alcance.
3. Crear rama desde `main` y mantener cambios acotados.
4. Ejecutar las pruebas pertinentes y guardar resultados.
5. Abrir PR con RF/RN/RNF, pruebas y evidencias.
6. Solicitar revisión de otro integrante.
7. Corregir comentarios, integrar y actualizar trazabilidad.

## Revisión cruzada

Las tareas que afecten contratos, rentas, abonos, garantías o gastos requieren una segunda revisión. La asignación de revisor se registra en el PR; no se presume por el plan.

## Cronograma

El UML utiliza periodos relativos T1–T10. No se transforman en fechas calendario sin confirmar fechas reales con el equipo/docente.
