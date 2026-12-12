# 11 · Equipo, responsabilidades y gestión colaborativa

**Proyecto:** RentaCuarto · **Grupo oficial:** Grupo 6 · **Curso:** Desarrollo de Sistemas Móviles · UNMSM/FISI.  
**Fuente nominal y de distribución:** `docs/referencias/RentaCuarto_Proyecto_UML.docx`.  
**Criterio:** los roles siguientes son responsabilidades funcionales acordadas para organizar la entrega y el cierre. No equivalen, por sí solos, a autoría histórica demostrada.

## 1. Integrantes y responsabilidad funcional

| Integrante | Área funcional acordada | Requisitos principales | Entregables de referencia |
|---|---|---|---|
| **Huanacuni Gomez Jean Carlos** | Arquitectura, propiedades, habitaciones, integración y persistencia. | RF01, RF02, RF03 | `ui/propiedades/`, `PropiedadesRepository`, `RentaCuartoDatabase`, entidades/DAO, configuración Android y migraciones. |
| **Quispe Ñahui Alvaro Jesus** | Inquilinos, contratos, historial contractual y garantías. | RF04, RF05, RF06, RF07, RF18 | `ui/contratos/`, `ContratosRepository`, `ContratoDao`, `GarantiaEntity`, `GarantiasScreen`. |
| **Quispe Carbajal Kevin Hernando** | Rentas, cobros, abonos, estados de cuenta y cargos por servicio. | RF08, RF09, RF10, RF11, RF21 | `CobrosRepository`, `ReconciliadorCobros`, `CalculosCobros`, DAO económicos y `CobrosScreen`. |
| **Tafur Ari Marco Alejandro** | Panel principal, ocupación, consultas, alertas y evolución histórica. | RF12, RF13, RF14, RF17, RF20 | `InicioScreen`, `AlertasScreen`, `ConsultasRepository`, `ConsultasViewModel`, `InformesScreen`. |
| **Contreras Peña Rodrigo** | Gastos, resultados económicos, constancias y gráficos comparativos. | RF15, RF16, RF19, RF22 | `GastosRepository`, `GastosScreen`, `GraficoComparativoEconomico`, compartir constancias e informes económicos. |

## 2. Responsabilidades transversales

La integración, pruebas de regresión, documentación y demostración final corresponden al equipo completo; los líderes/revisores se rotan por dominio para que ninguna operación financiera o contractual dependa de una sola revisión.

| Actividad transversal | Responsable principal | Revisión secundaria / participación |
|---|---|---|
| Arquitectura, persistencia, Room y migraciones | Huanacuni Gomez Jean Carlos | Quispe Carbajal Kevin Hernando revisa modelo económico; Quispe Ñahui Alvaro Jesus revisa relaciones contractuales. |
| Integración entre módulos y navegación | Huanacuni Gomez Jean Carlos | Los cuatro responsables funcionales validan su flujo desde UI hasta Room. |
| Contratos, fechas y garantías | Quispe Ñahui Alvaro Jesus | Quispe Carbajal Kevin Hernando revisa afectación financiera. |
| FIFO, cargos, abonos, devoluciones y saldos | Quispe Carbajal Kevin Hernando | Quispe Ñahui Alvaro Jesus revisa reglas y cierres. |
| Ocupación, consultas, alertas y rangos | Tafur Ari Marco Alejandro | Contreras Peña Rodrigo revisa resultados y presentación. |
| Gastos, resultado, constancias y comparativos | Contreras Peña Rodrigo | Tafur Ari Marco Alejandro revisa consultas y filtros. |
| Pruebas de regresión por módulo | Responsable funcional de cada módulo | Revisor de la tabla anterior; el equipo participa en pruebas integrales. |
| Revisión de seguridad, privacidad y datos de prueba | Huanacuni Gomez Jean Carlos | Todo el equipo revisa que no se expongan datos reales. |
| Documentación, demo y checklist de entrega | Equipo completo | Coordinación documental: Huanacuni Gomez Jean Carlos; revisión final por los cinco. |

La asignación de revisión recoge la matriz del UML en lo que aplica a ER/Room, contratos/garantías, rentas/cargos/abonos, panel/reportes y gastos/resultados. Una revisión queda acreditada únicamente cuando exista review, comentario, acta o evidencia fechada.

## 3. Historial Git y contribuciones verificables

Consulta de la API pública del repositorio `Hernando-sys/RentaCuarto` el 11/12/2026. El ZIP entregado no contiene `.git`, pero su árbol Git calculado coincide exactamente con el árbol del commit más reciente de `main` (`33d1c90cc7db1adb95ca031a37746f6df4ef3739`). La copia de cierre derivada incluye cambios locales posteriores y no se ha publicado como commit.

### Ramas visibles

| Rama | HEAD consultado | Observación |
|---|---|---|
| `main` | `16beb98` | HEAD consultado; `Actualizar archivos y recursos de RentaCuarto` (autor textual `Marco Tafur`, login `marcoalejandrotafurari-wq`). |
| `chore/limpieza-repositorio` | `657bd39` | Rama de normalización, integrada mediante PR #1. |

No aparecen ramas permanentes por cada módulo en el listado consultado.

### Commits visibles (15)

Fechas tomadas de los metadatos de GitHub en UTC. El campo «autor» reproduce el nombre de autor del commit; el login reproduce la cuenta enlazada por GitHub.

| SHA corto | Fecha UTC | Autor del commit | Login | Mensaje |
|---|---|---|---|---|
| `16beb98` | 11/12/2026 18:57 | Marco Tafur | `marcoalejandrotafurari-wq` | `Actualizar archivos y recursos de RentaCuarto` |
| `7f43dd3` | 11/12/2026 06:00 | Jean Carlos | `jeanhg` | `verificacion de requisitos` |
| `533b163` | 11/12/2026 04:47 | Jean Carlos | `jeanhg` | `Documentacio historica` |
| `803fe2c` | 11/12/2026 04:16 | Jean Carlos | `jeanhg` | `Documentacion actualizada` |
| `4b24d39` | 07/12/2026 00:11 | Jean Carlos | `jeanhg` | `documentacion` |
| `76eb18b` | 07/12/2026 00:02 | Jean Carlos | `jeanhg` | `feat: completar RentaCuarto v1.0.0` |
| `18163ac` | 23/11/2026 05:50 | Jean Carlos | `jeanhg` | `chore: actualizar nombre del proyecto a RentaCuarto` |
| `6ecd2a0` | 23/11/2026 05:41 | jeanhg | `jeanhg` | `Merge pull request #1 from Hernando-sys/chore/limpieza-repositorio` |
| `657bd39` | 23/11/2026 05:39 | Jean Carlos | `jeanhg` | `chore: normalizar configuracion` |
| `10fdd16` | 23/11/2026 04:59 | Jean Carlos | `jeanhg` | `feat: integrar modelo de datos completo y actualizar documentación del proyecto` |
| `1b3b6a1` | 23/11/2026 04:05 | Jean Carlos | `jeanhg` | `Implementacion pantalla 12` |
| `9b2bc45` | 18/10/2026 01:04 | kevin | `Hernando-sys` | `docs(diseño): corrige etiquetas del diagrama de Gantt` |
| `1b9ece4` | 18/10/2026 00:25 | kevin | `Hernando-sys` | `docs: agrega documento de diseño, glosario y diagramas` |
| `03300a8` | 18/10/2026 00:25 | kevin | `Hernando-sys` | `chore: agrega mapeo de Git del IDE` |
| `f778efb` | 06/10/2026 00:22 | kevin | `Hernando-sys` | `chore: proyecto inicial y documento de diseño` |

Resumen de identidades observadas: diez commits están vinculados a `jeanhg` (incluido el merge); cuatro commits presentan autor textual `kevin` bajo el login `Hernando-sys`; un commit está vinculado a `marcoalejandrotafurari-wq` con autor textual `Marco Tafur`. No se asigna el alias `kevin` a Quispe Carbajal Kevin Hernando sin confirmación expresa del equipo. El nombre/login de un commit es evidencia de metadatos Git, no validación de la contribución funcional ni de revisión académica. La evidencia tampoco permite distribuir autoría de los commits entre cinco personas por área funcional.

### Pull Request consultada

| PR | Título | Estado | Autor | Rama origen → destino | Commits / archivos | Fechas |
|---|---|---|---|---|---|---|
| [#1](https://github.com/Hernando-sys/RentaCuarto/pull/1) | `chore: normalizar configuracion` | Cerrada y fusionada | `jeanhg` | `chore/limpieza-repositorio` → `main` | 1 commit / 25 archivos | Creada y fusionada el 23/11/2026 |

La consulta de reviews de PR #1 devolvió una lista vacía. No se afirma que haya existido una revisión formal por otro integrante. La consulta de ejecuciones y estados realizada en el cierre anterior para el HEAD `7f43dd3` no devolvió workflow runs ni checks. El workflow `.github/workflows/android-ci.yml` incluido en esta copia de cierre no se ha ejecutado ni publicado en GitHub desde este entorno.

### Interpretación de contribuciones

El historial respalda actividad registrada en dos identidades Git. No demuestra que solo esas personas trabajaran en el producto; las contribuciones sin commit pueden existir en análisis, diseño, pruebas manuales, prototipos o trabajo no versionado. Para acreditarlas se necesitan artefactos, capturas, actas o validación individual. La responsabilidad funcional acordada de la sección 1 no equivale a autoría histórica.

## 4. Herramientas y artefactos de gestión

| Artefacto | Evidencia localizada | Estado |
|---|---|---|
| UML académico y figuras | `RentaCuarto_Proyecto_UML.docx`, `Indicaciones_Proyecto_Curso.docx`, `docs/diagramas/` | UML y 18 PNG disponibles; las fuentes Graphviz `.dot` mencionadas por documentación anterior no están en el ZIP recibido. Ver `docs/diagramas/README.md`. |
| Git/GitHub | Historial, dos ramas y PR #1 fusionada | Disponible parcialmente; no hay reviews registradas para la PR consultada. |
| Jira / tablero ágil | No se incluyó exportación, enlace ni captura en el ZIP. | No acreditado; no se afirma que se hayan usado o que existan tareas. |
| Figma / prototipos | No se incluyó archivo ni enlace. | No acreditado. |
| BPMN | No se encontró archivo BPMN fuente. | No acreditado; se conservan los diagramas UML existentes. |
| Documentación Word / Markdown | UML, indicaciones del curso y documentación del repositorio | Disponible. |

No se crean evidencias sustitutas. Si el equipo conserva enlaces/capturas de Jira, Figma o BPMN fuera del repositorio, deben añadirse al paquete de entrega y referenciarse desde aquí.

## 5. Flujo de colaboración recomendado para el cierre

1. Relacionar cada cambio con PB/RF y registrar criterios de aceptación.
2. Trabajar en rama por tarea cuando se retome el repositorio; conservar `main` como línea integrada.
3. Abrir PR con referencias RF/RN/RNF, migraciones si aplican y tests realmente ejecutados.
4. Asignar al revisor secundario según las tablas funcional y transversal.
5. Registrar resultado de revisión y CI; corregir antes de integrar.
6. Actualizar matriz y backlog después de obtener evidencia, no antes.
7. En demo, usar datos ficticios y mostrar flujos completos por el equipo.

## 6. Cronograma y estimaciones

El UML utiliza periodos relativos T1–T10; no se transforman en fechas calendario sin actas o plan real. `BACKLOG.md` organiza sprints retrospectivos y story points relativos para ordenar la entrega, no para reconstruir iteraciones históricas o atribuir horas/persona.

## 7. Condición de cierre de contribución

La responsabilidad funcional de la sección 1 es el acuerdo de distribución. La autoría efectiva se documenta por commits/PR revisadas y por evidencia adicional del trabajo no versionado. Ningún porcentaje de contribución, revisión o test se declara sin evidencia verificable.
