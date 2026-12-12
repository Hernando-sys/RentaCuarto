# 17 · Auditoría integral y resultado de consolidación 1.1.0

**Corte:** 11/12/2026. **Artefacto inspeccionado:** `RentaCuarto_v1.1.0_corregido.zip`. **Versión configurada:** `versionName=1.1.0`, `versionCode=4`. **Grupo:** 6.  

> **Alcance temporal:** este informe corresponde al cierre anterior 1.1.0 y se conserva como antecedente. La auditoría vigente de la copia recibida (commit `16beb980d9a2ad025af53cbeee97cebb5b21b531`) es `docs/18_AUDITORIA_CIERRE_1.2.0.md`.
**Fuentes normativas:** `docs/referencias/RentaCuarto_Proyecto_UML.docx`, matrices RF/RN/RNF/RN y Product Backlog.

## 1. Alcance y método

Se inspeccionó el código Kotlin, pantallas Compose, ViewModels, repositorios, entidades, DAO, Room, migraciones, manifiesto, reglas de backup, pruebas, Gradle, README y documentación del paquete. Se contrastó el resultado con los 22 RF, 18 RN y 16 RNF del UML, sin reescribir sus definiciones para ajustarlas a la implementación.

La copia ZIP no contiene `.git`. Para separar el estado de fuente de la historia compartida, se consultó el repositorio público `Hernando-sys/RentaCuarto` y sus ramas, commits y Pull Requests mediante GitHub. El historial remoto no demuestra cambios locales no publicados ni autoría por archivo.

## 2. Hallazgos y correcciones técnicas

| ID | Hallazgo o riesgo | Corrección / estado en el paquete 1.1.0 | Evidencia pendiente |
|---|---|---|---|
| F01 | El panel podía incluir habitaciones de propiedades archivadas en el total global. | `InicioScreen` calcula habitaciones visibles desde IDs de propiedades activas y contratos vigentes para la fecha. | Regresión instrumentada y prueba manual de archivar/reactivar. |
| F02 | Backup Android estaba permitido con reglas vacías. | `allowBackup=false`; XML legacy y Android 12+ excluyen datos de la app, incluido device-transfer. | Probar comportamiento efectivo en API 24 y Android 12+. |
| F03 | El historial de snapshots Room estaba incompleto. | Se localizó `app/schemas/com.rentacuarto.data.local.RentaCuartoDatabase/4.json`; migraciones 1→2→3→4 declaradas. | No se encontraron snapshots v1–v3; KSP no se pudo reejecutar en este cierre. |
| F04 | El panel de alertas solo identificaba fin pactado próximo. | `AlertasScreen` consulta también deuda vencida, con fecha de referencia y navegación al contrato. | Ejecutar límites de umbral, deuda parcial y navegación en Android. |
| F05 | Solo se compartía el estado de cuenta. | Se añadió constancia individual de abono efectivo con `ACTION_SEND`; la salida excluye DNI/teléfono innecesarios. | Probar chooser, texto con acentos y receptores disponibles. |
| F06 | La evolución estaba limitada a seis meses fijos y no comparaba resultado. | Se permite rango mensual inclusivo y gráfico de gastos/resultado, incluidos negativos. | Revisión visual, accesibilidad y datos límite. |
| F07 | Deuda histórica no reconstruía cambios anteriores de cargos. | Se separan pagos/devoluciones por fecha de corte y se documenta que el importe de cargos es su versión actual. | Decidir con docente/equipo si se aprueba versionado temporal; no está en el UML actual de diez tablas. |
| F08 | La liquidación de garantía podía perder consistencia si se modificaban cargos posteriormente. | Se bloquea editar/anular cargos una vez devuelto/aplicado cualquier importe de garantía; las operaciones quedan en transacción. | Ejecutar regresión sobre liquidación parcial y total. |
| F09 | Al finalizar un contrato podían persistir como exigibles rentas posteriores a su fin real. | Se marcan `rentas.anulada=1` sin borrarlas y se recalculan aplicaciones FIFO dentro de la transacción de cierre. | Probar múltiples periodos, abonos previos y fecha límite con Room. |
| F10 | Se admitían fechas futuras en abonos. | Cobros, correcciones y devoluciones rechazan fechas futuras; devolución no puede ser anterior al cobro. | Ejecutar validaciones en JUnit/Android. |
| F11 | La migración v3→v4 debía mantener aplicaciones que referían a abonos existentes. | Se reconstruye `aplicaciones_abono` y después `abonos`, preservando IDs y claves foráneas; se agrega `abono_referencia_id`. | Abrir base histórica con Room en emulador; la simulación SQLite no sustituye Room. |
| F12 | Consultas asíncronas podían publicar resultados fuera de orden al cambiar rápidamente la selección. | Se cancelan trabajos previos de alertas/informes/revisión de cierre. `GastosViewModel` cancela consultas antes de mutar y refrescar el resultado. | Test de concurrencia con cambios rápidos de selección/operación. |
| F13 | Repetición de envíos económicos podía iniciar operaciones superpuestas. | `ViewModelOperaciones` usa `Mutex.tryLock` y ejecución inmediata para descartar dobles envíos mientras una operación está activa. | Pruebas instrumentadas de taps repetidos y rollback. |

## 3. Cobertura funcional resultante

La inspección estática localiza rutas implementadas para **RF01–RF22 (22/22)** a través de pantallas, ViewModels, repositorios y Room. El detalle requisito por requisito está en `docs/06_TRAZABILIDAD_RF.md` y `BACKLOG.md`.

Los límites de alcance documentados son:

- **RF05/RN04:** un fin pactado no libera una habitación. Solo un fin real confirmado cambia disponibilidad; un contrato anterior sin fin real continúa bloqueando el solapamiento. Un nuevo contrato futuro se admite después del cierre real confirmado.
- **RF13/RF20:** el corte histórico filtra pagos y devoluciones por sus fechas, pero cargos y gastos se editan sobre su fila actual. No se reconstruye el importe anterior de una edición retroactiva.
- **RF18:** la garantía mantiene totales agregados pactado/recibido/devuelto/aplicado. No hay libro auxiliar por cada recepción o devolución con fecha/medio.
- **RF08/RN12:** las rentas se generan bajo demanda; no existe un proceso automático mensual ni se cobran automáticamente las rentas adelantadas pactadas.

La cobertura estática no constituye aceptación funcional. La aceptación requiere ejecutar criterios y adjuntar evidencia reproducible.

## 4. Integridad financiera y reglas de negocio

Los importes permanecen en `Long`/céntimos y las operaciones compuestas se ejecutan con `RoomDatabase.withTransaction`.

- La devolución es un movimiento `DEVOLUCION` de importe positivo, autoreferenciado al abono original por `abono_referencia_id`. Las devoluciones acumuladas no pueden exceder el importe original.
- `ReconciliadorCobros` descuenta las devoluciones del importe disponible del pago original y redistribuye FIFO a rentas no anuladas.
- El estado de cuenta muestra pagos, aplicaciones de garantía y devoluciones como movimientos diferenciados.
- El resultado mensual resta devoluciones por fecha de devolución y gastos a cobros efectivos brutos; `GARANTIA` no se trata como ingreso efectivo.
- Al finalizar un contrato se anulan obligaciones con vencimiento posterior a `fechaFinReal`, sin eliminar registros existentes.
- Después de disponer de la garantía, los cargos del contrato no se editan ni anulan. Una devolución de un cobro efectivo puede reabrir deuda; no se permite reescribir el historial de una garantía ya dispuesta.

Las definiciones originales RN01–RN18 permanecen sin cambios en `docs/05_REGLAS_DE_NEGOCIO.md`. Se conservan sus límites y criterios de aceptación.

## 5. Backlog, equipo y gestión académica

- El UML fuente confirma **Grupo 6** y contiene los cinco integrantes; `docs/11_EQUIPO_Y_GESTION.md` y `BACKLOG.md` formalizan la responsabilidad funcional, revisión cruzada, tareas transversales y estimaciones retrospectivas.
- Los story points son estimaciones de tamaño relativas reconstruidas para organizar el cierre; no equivalen a horas ni prueban aportación individual.
- GitHub mostraba 14 commits visibles: 10 asociados a `jeanhg` (incluido el merge) y cuatro con el autor textual `kevin` bajo la cuenta `Hernando-sys`. No se atribuye `kevin` a un nombre completo sin confirmación.
- Ramas visibles: `main` y `chore/limpieza-repositorio`.
- PR #1, `chore: normalizar configuracion`, fue fusionada a `main` el 23/11/2026; contiene un commit y 25 archivos. La consulta de reviews devolvió una lista vacía.
- No se localizó evidencia de Jira, Figma ni BPMN en el ZIP. No se inventan capturas, reuniones, revisiones ni tareas externas.

## 6. Duplicación y código sin consumidor

Se centralizaron las seis categorías RN13 en `CategoriasGasto`, compartidas por `GastosScreen` y `GastosRepository`. Se eliminó `PeriodosUtils.ultimosSeis()`, que no tenía consumidor de producción tras la incorporación del rango configurable; `PeriodosUtils.rango()` permanece como utilidad utilizada por informes. Los métodos DAO consumidos por pruebas de Room se conservaron y no se clasifican como código muerto. La auditoría de referencias está en `docs/12_AUDITORIA_USAGES.md`.

## 7. Diagramas y documentación

El cierre anterior registró cambios en diagramas derivados Room v4 (`13-modelo-clases.png`, `15-estados-renta.png`, `17-modelo-entidad-relacion.png` y `07-actividad-abonos.png`). Sin embargo, las fuentes Graphviz que se mencionaban no están presentes en el ZIP de `main` recibido; el estado verificable de este paquete es PNG + UML DOCX, sin fuentes `.dot` editables. La auditoría 1.2.0 corrige esta discrepancia en `docs/diagramas/README.md`.

## 8. Validaciones realizadas en el entorno de edición

| Validación | Resultado | Alcance |
|---|---|---|
| Integridad del ZIP / extracción | Correcta | El paquete fuente se extrajo sin error. |
| Contraste UML–código–matrices | Realizado | Inspección estática de los RF/RN/RNF y capas de la app. |
| XML de Manifest/backup | Bien formado | La política real de backup requiere prueba en Android. |
| Simulación Python/SQLite de migración 3→4 | Correcta | Preservación de un abono/aplicación y chequeo de FK; no equivale a migración Room. |
| Diagramas DOT | Generados | Se regeneraron las cuatro PNG modificadas desde fuentes DOT; inspección visual estática y render local. |
| Kotlin JVM puro | Correcto | Compilación y ejecución de smoke tests con `kotlinc` 1.9.0 para FIFO, estados, resultado neto, categorías, rangos, fechas e importes. No equivale a Gradle/JUnit del proyecto. |
| XML / YAML / shell | Correcto | Registro de validación heredado del cierre 1.1.0. En la copia ZIP de `main` recibida para el cierre 1.2.0 no existía `.github/workflows/android-ci.yml`; se añadió en esta revisión y su análisis sintáctico se registró en `docs/18_AUDITORIA_CIERRE_1.2.0.md`. |
| GitHub | Consultado | 2 ramas, 14 commits, PR #1 fusionada, sin reviews registradas ni checks/workflow runs en el HEAD consultado. |
| Workflow CI | Configurado | No hay ejecución de Actions acreditada desde este paquete. |

## 9. Validaciones no ejecutadas / limitaciones del entorno

No se ejecutaron `./gradlew clean assembleDebug`, `assembleRelease`, `testDebugUnitTest`, `connectedDebugAndroidTest` ni KSP. Se reparó el wrapper `gradlew` (LF y permiso ejecutable), pero el intento `./gradlew --version` no pudo descargar Gradle 9.6.0 por `UnknownHostException: services.gradle.org`. El entorno de edición carece de Android SDK, `adb` y una distribución Gradle 9.6 instalada. Tampoco se dispone de emulador/dispositivo para pruebas manuales.

Por esta razón:

- No se declara compilación Android exitosa, APK generado, tests aprobados ni cobertura porcentual.
- No se generan a mano JSON de Room; deben exportarse con KSP.
- RNF01, RNF04, RNF05, RNF09, RNF11 y RNF12 necesitan pruebas de dispositivo/Room; RNF02/RNF03 no se midieron; RNF06/RNF07/RNF10 requieren auditoría de interacción/accesibilidad; RNF13 necesita dos configuraciones; RNF15/RNF16 requieren evidencias colaborativas externas.
- En el cierre 1.1.0 se había documentado un workflow que no estaba presente en el árbol Git de la copia recibida. Se añadió una definición real de CI durante el cierre 1.2.0; su primer resultado sigue pendiente y se documenta en `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

## 10. Cierre y condiciones pendientes

El proyecto queda documentalmente consolidado como **RentaCuarto 1.1.0**, con Product Backlog definitivo y 22/22 RF con implementación estática localizada. No se certifica QA final hasta:

1. Ejecutar CI y corregir fallos de build/unit tests/instrumentadas.
2. Regenerar/comparar el snapshot Room v4 con KSP, añadir snapshots históricos si se recuperan de versiones previas y ejecutar migración real desde bases v1/v2/v3 con datos previos.
3. Probar API 24 y otra API, backup/transfer, modo avión y persistencia.
4. Medir rendimiento RNF02/RNF03 en el equipo de referencia y auditar accesibilidad/usabilidad RNF06/RNF07/RNF10.
5. Repetir pruebas en dos dispositivos/configuraciones y adjuntar evidencias de RNF13.
6. Adjuntar, si el equipo las conserva, evidencias Jira/Figma/BPMN y revisiones de PR; no están dentro del paquete.
7. Generar, instalar y revisar APK Release; crear tag/Release solo tras aprobación de QA.

El cierre de las limitaciones históricas de cargos/gastos o de la bitácora detallada de garantías requiere acuerdo de alcance con el equipo/docente antes de extender el modelo UML.
