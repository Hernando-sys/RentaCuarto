# 16 · Requisitos no funcionales y trazabilidad RNF01–RNF16

## Fuente

Las especificaciones de esta matriz conservan la sección 3 del documento `docs/referencias/RentaCuarto_Proyecto_UML.docx`. El UML indica expresamente que son **metas de diseño y criterios de evaluación, no resultados medidos**.

Los 16 RNF no son todos requisitos de ejecución. RNF14 define la arquitectura técnica; RNF15 define gestión de versiones; RNF16 define herramientas y artefactos de gestión. No deben probarse como si fueran tiempos de respuesta de la aplicación.

## Matriz completa

| ID | Aspecto | Especificación original | Evidencia / criterio de aceptación | Estado de evidencia al corte |
|---|---|---|---|---|
| RNF01 | Compatibilidad | Android 7.0 / API 24 o superior; probar API 24 y otra versión superior. | `minSdk=24`; instalar y ejecutar flujos críticos en API 24 y otra API superior, registrar dispositivo/imagen. | **Configurado; pruebas no acreditadas.** |
| RNF02 | Dispositivo de referencia | Teléfono/emulador con RAM de 3 GB y resolución 720 × 1280 px como escenario de pruebas. | Registrar modelo/emulador, RAM, resolución, API y configuración; ejecutar medidas de rendimiento en ese escenario. | **No acreditado.** |
| RNF03 | Rendimiento de panel | Para 10 propiedades, 100 habitaciones y 24 meses de datos, objetivo ≤2 s en 95 % de 30 aperturas del panel en el equipo de referencia. | Dataset documentado; 30 aperturas, indicar frío/caliente, mediana, p95 y máximo; p95 ≤2 s. | **No medido.** |
| RNF04 | Persistencia | 100 % de registros confirmados mantienen su contenido tras cerrar y reabrir la app; BD local SQLite mediante Room. | Crear/editar registros de cada módulo, cerrar proceso, reabrir e inspeccionar persistencia/relaciones; revisar migración v3→v4 sin perder abonos/aplicaciones. | **Room v4 y migraciones implementados; ejecución Android no acreditada.** |
| RNF05 | Conectividad | Todos los procesos del núcleo pueden utilizarse en modo avión; la versión inicial no exige inicio de sesión. | Activar modo avión y ejecutar flujos núcleo; verificar ausencia de dependencias de red y de login requerido. | **Arquitectura local; prueba manual pendiente.** |
| RNF06 | Usabilidad | Registrar un abono desde una pantalla del contrato, con máximo objetivo de 5 interacciones principales excluyendo tecleo. | Cronometrar/contar desde el contexto de contrato; registrar pasos y capturas; ≤5 interacciones principales. | **No medido; revisar flujo real de navegación.** |
| RNF07 | Accesibilidad | Controles táctiles principales ≥48 × 48 dp; fuente de contenido de referencia ≥16 sp; etiquetas para lectores de pantalla. | Auditoría Compose/Accessibility Scanner y TalkBack; medir objetivos de tamaño y verificar contentDescription/semántica. | **No auditado integralmente.** |
| RNF08 | Moneda | Almacenar soles como enteros en céntimos (`Long`) y presentar montos con dos decimales. | Revisar entidades/repositorios/utilidades; casos de conversión, redondeo, límite y conciliación. | **Diseño implementado; pruebas incluidas, no ejecutadas.** |
| RNF09 | Fechas | Persistir fechas ISO `AAAA-MM-DD`, trabajar con `LocalDate` y habilitar core library desugaring en API 24 y 25. | Revisar persistencia, validación y `coreLibraryDesugaring`; probar API 24/25, cambios de mes/año y fechas inválidas. | **Configuración y utilidades encontradas; QA pendiente.** |
| RNF10 | Idioma | Interfaz de usuario en español; mensajes de error comprensibles en formularios críticos. | Revisar todas las pantallas/formularios y errores; no exponer SQL, stacktrace ni texto técnico al usuario. | **Parcial; requiere auditoría de UI.** |
| RNF11 | Integridad | 0 rentas duplicadas por pareja contrato-periodo y 0 contratos vigentes superpuestos por habitación en casos de prueba. | Índice único de rentas y pruebas de solape; incluir agenda futura y límites de fecha conforme a RN04 (solo fin real libera). | **Restricciones implementadas; pruebas de regresión añadidas pero no ejecutadas.** |
| RNF12 | Operaciones atómicas | Guardar contrataciones/cargos/abonos y sus relaciones dentro de transacciones que eviten actualizaciones parciales. | Revisar `withTransaction`; simular fallo en cada paso y comprobar rollback y consistencia. | **Transacciones en repositorios; prueba instrumentada de rollback pendiente.** |
| RNF13 | Pruebas | Pruebas unitarias de generación de rentas, saldos, abonos, garantía y resultado; pruebas funcionales con ≥2 dispositivos/configuraciones. | Ejecutar tests unitarios e instrumentados, repetir flujos en dos dispositivos/configuraciones y guardar logs/evidencias. | **Pruebas ampliadas para migración v1→v4, devolución, cierre y fechas futuras; resultados Android no acreditados.** |
| RNF14 | Arquitectura propuesta | Kotlin + Jetpack Compose + Material 3 + ViewModel + repositorios + Room/DAO. IntelliJ IDEA como entorno principal; Android Studio para SDK y emulación. | Comparar estructura real de dependencias/código con stack; registrar IDE/JDK usado por el equipo. | **Stack principal encontrado; entorno real del equipo por acreditar.** |
| RNF15 | Gestión de versiones | GitHub con rama por funcionalidad y pull request revisado por otro integrante. | Ramas por tarea; PR enlaza RF y pruebas; revisión de otro integrante visible en GitHub. | **Evidencia parcial en historial; verificar revisión cruzada de todas las tareas.** |
| RNF16 | Herramientas de gestión | Prototipos en Figma, tareas en Jira o tablero acordado, documentos en Word; diagramas en UML y BPMN. | Enlazar prototipos, tablero/actas, documentos Word y diagramas UML/BPMN acordados por el curso. | **UML y documentos Word encontrados; evidencia Figma/Jira/tablero/BPMN por completar o confirmar.** |

## Interpretación correcta

- **Configurado** no significa probado.
- **Código identificado** no significa criterio aceptado.
- **RNF02/RNF03** requieren medición en el escenario establecido; no se demuestran leyendo código.
- **RNF07** requiere inspección de todos los controles y prueba de accesibilidad; no basta con utilizar Material 3.
- **RNF13** requiere resultados de dos configuraciones/dispositivos; la presencia de archivos `.kt` no basta.
- **RNF14–RNF16** son criterios de arquitectura y proceso documental/colaborativo, no funcionalidades de UI.

## Registro de mediciones

| ID RNF | Fecha | Dispositivo/API | Datos de prueba | Método | Resultado | Evidencia | Responsable |
|---|---|---|---|---|---|---|---|
| RNF01 | Pendiente | — | — | Instalación/ejecución | No ejecutado | — | Por asignar |
| RNF02 | Pendiente | — | — | Inspección del dispositivo | No ejecutado | — | Por asignar |
| RNF03 | Pendiente | — | 10 propiedades / 100 habitaciones / 24 meses | 30 aperturas; p95 | No medido | — | Por asignar |
| RNF04–RNF16 | Pendiente | Según cada criterio | Según cada criterio | Ver matriz | Pendiente | — | Por asignar |

## Decisión documental

No se cambió la definición original de los RNF para acomodarla al estado actual. La matriz separa el requisito fuente, la forma de demostrarlo y el estado de evidencia. Los incumplimientos se convierten en tareas de `BACKLOG.md`.
