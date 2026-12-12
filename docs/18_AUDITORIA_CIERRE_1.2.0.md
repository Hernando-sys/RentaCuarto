# 18 · Auditoría de cierre técnico y académico — paquete 1.2.0

**Fecha de auditoría:** 11/12/2026 (America/Lima).  
**Proyecto:** RentaCuarto · Desarrollo de Sistemas Móviles · UNMSM/FISI · Grupo 6.  
**Repositorio de origen:** `https://github.com/Hernando-sys/RentaCuarto`.  
**Rama y commit base:** `main` · `16beb980d9a2ad025af53cbeee97cebb5b21b531`.  
**Árbol Git esperado:** `33d1c90cc7db1adb95ca031a37746f6df4ef3739`.  
**Versión de la app:** `versionName=1.1.0`, `versionCode=4`.  
**Versión del paquete:** 1.2.0 (cierre documental y de calidad; no es una publicación Android).

> **Dictamen:** paquete fuente inspeccionado y correcciones de documentación/KDoc/presentación incorporadas; **no certificado como compilable ni como QA aprobado**. No se generó APK, no se ejecutaron pruebas Android y los cambios de esta copia no se publicaron en GitHub.

## 1. Identidad e integridad de la fuente

Se recibió `RentaCuarto-main.zip`. El archivo original pasó la comprobación de integridad ZIP y se extrajo para inspección. El árbol de archivos fue contrastado con la API pública de GitHub y coincide con el árbol del commit `16beb980d9a2ad025af53cbeee97cebb5b21b531` de `main` (`33d1c90cc7db1adb95ca031a37746f6df4ef3739`). La coincidencia identifica la fuente original, no los cambios posteriores de este paquete de cierre.

El archivo original contiene 173 archivos versionados/registrados en el árbol y no incluye `.git`. La copia de cierre es derivada: conserva la fuente base, añade y modifica archivos que se detallan en la sección 12, no tiene un commit propio y no se subió al repositorio remoto.

## 2. Alcance, método y restricción académica

Se inspeccionaron la documentación UML y las indicaciones del curso, README, Product Backlog, trazabilidad RF/RN/RNF, arquitectura, entidades, DAO, repositorios, ViewModels, pantallas Compose, navegación, Gradle, esquema/migraciones Room, pruebas, manifiesto, recursos de respaldo, workflow CI y diagramas disponibles.

La guía del curso indica que el código de la aplicación no debe generarse con agentes de IA y que estas herramientas son complementarias. En consecuencia, este cierre **no reescribe la lógica funcional, los cálculos económicos, las reglas de negocio, las entidades, los DAO ni las migraciones**. Los cambios fuente se limitan a KDoc, textos visibles de UI y aclaraciones de documentación; se agrega un workflow de CI. Las oportunidades de cambio funcional quedan como hallazgos/pendientes para que el equipo y el docente los revisen.

Los estados de implementación de las matrices son una inspección estática. La existencia de una pantalla, método o test no implica que el criterio esté aprobado.

## 3. Arquitectura y hallazgos estáticos

| Área | Evidencia localizada | Resultado y límite |
|---|---|---|
| UI | Pantallas y componentes Jetpack Compose/Material 3 organizados por módulo. | Se mantienen identidad visual, navegación y flujos; se sustituyen etiquetas técnicas e IDs expuestos en pantallas revisadas. No se certificó runtime visual. |
| Presentación | ViewModels con estado/flows y operaciones de escritura asíncronas. | Se localizaron cancelación de consultas obsoletas y bloqueo de envíos concurrentes en operaciones económicas. Las pruebas de concurrencia siguen pendientes. |
| Dominio/datos | Repositorios de inmuebles, contratos, cobros, consultas y gastos. | Reglas y cálculos están en repositorios/utilidades; no se cambió la lógica de este dominio en el cierre 1.2.0. |
| Persistencia | Room/SQLite, 10 entidades y 10 DAO; base versión 4. | Migraciones 1→2, 2→3 y 3→4 declaradas; no se observó fallback destructivo. El snapshot `4.json` está presente. Faltan snapshots históricos v1–v3 y no se pudo regenerar KSP. |
| Integridad económica | Importes representados como `Long` en céntimos; operaciones compuestas usan transacciones Room. | Se identifican rutas de FIFO, devoluciones vinculadas, conciliación, cierre contractual y garantía. Requieren ejecución de pruebas para ser aceptadas. |
| Configuración | Gradle 9.6.0, AGP 9.5.3, JDK 25 (toolchain de Gradle), compile/target SDK 37 y minSdk 24. | La configuración se inspeccionó estáticamente; no se pudo sincronizar ni compilar. |
| Datos/privacidad | `allowBackup=false` y reglas de exclusión de datos locales. | Reduce la restauración automática; no existe en esta versión un flujo explícito verificado de exportación/importación. Debe probarse en Android. |
| Dependencias/arquitectura | Kotlin, Compose, Material 3, Navigation, ViewModel, Room y KSP; navegación/instanciación manual. | No se añadió framework de inyección ni dependencias de runtime. La configuración real del IDE/JDK del equipo no está acreditada. |

### Límites de diseño que deben mantenerse visibles

- RF13 y RF20: cargos y gastos se editan sobre su fila vigente; no hay versionado temporal para reconstruir el importe previo a una edición retroactiva.
- RF18: la garantía mantiene totales agregados; no existe libro auxiliar de cada recepción/devolución con fecha y medio.
- RF08/RN12: la generación de rentas es bajo demanda; no se implementa un programador mensual ni cobros automáticos de rentas adelantadas.
- El producto es local y de un solo actor operativo; no tiene backend, sincronización ni inicio de sesión multiusuario.
- El backup automático está deshabilitado y no se incluye exportación/importación explícita de la base local.

## 4. Estado de los 22 requisitos funcionales (RF)

La fuente normativa y la descripción detallada de cada comportamiento se conservan en `docs/06_TRAZABILIDAD_RF.md`. Ningún requisito se modifica para acomodar el código.

| RF | Requisito | Estado de código en inspección estática | Aceptación QA |
|---|---|---|---|
| RF01 | Gestionar propiedades | Encontrada | Pendiente |
| RF02 | Gestionar habitaciones | Encontrada | Pendiente |
| RF03 | Consultar disponibilidad puntual | Encontrada; disponibilidad se consulta para una fecha | Pendiente |
| RF04 | Gestionar inquilinos | Encontrada | Pendiente |
| RF05 | Registrar contrato | Encontrada; aplica RN04 sobre fin real | Pendiente |
| RF06 | Finalizar contrato | Encontrada; conserva rentas y anula obligaciones posteriores al fin real | Pendiente |
| RF07 | Consultar historial contractual | Encontrada | Pendiente |
| RF08 | Generar rentas mensuales | Encontrada bajo demanda; no es automática | Pendiente |
| RF09 | Gestionar abonos | Encontrada; registro/corrección/anulación y redistribución FIFO | Pendiente |
| RF10 | Consultar renta individual | Encontrada | Pendiente |
| RF11 | Consultar estado de cuenta | Encontrada | Pendiente |
| RF12 | Consultar ocupación consolidada | Encontrada; el resumen activo excluye propiedades archivadas | Pendiente |
| RF13 | Consultar deuda vencida | Encontrada con límite de historia de cargos editados | Pendiente |
| RF14 | Consultar cobros del mes | Encontrada; distingue EFECTIVO, DEVOLUCION y GARANTIA | Pendiente |
| RF15 | Gestionar gastos | Encontrada | Pendiente |
| RF16 | Consultar resultado económico mensual | Encontrada; separa cobros efectivos, devoluciones y gastos | Pendiente |
| RF17 | Consultar alertas | Encontrada; deuda vencida y fin pactado próximo | Pendiente |
| RF18 | Gestionar garantía | Encontrada con totales agregados, sin bitácora de movimientos | Pendiente |
| RF19 | Compartir estado de cuenta | Encontrada; estado de cuenta y constancia individual | Pendiente |
| RF20 | Consultar evolución histórica | Encontrada con límite de versionado temporal de cargos/gastos | Pendiente |
| RF21 | Gestionar cargos por servicio | Encontrada | Pendiente |
| RF22 | Consultar gráficos comparativos | Encontrada; gastos y resultado por rango | Pendiente |

**Resumen RF:** 22/22 tienen rutas de implementación localizadas estáticamente; 0/22 quedan aceptados por QA en este cierre, porque no se ejecutaron las pruebas Android.

## 5. Estado de las 18 reglas de negocio (RN)

Se conserva el texto fuente RN01–RN18 en `docs/05_REGLAS_DE_NEGOCIO.md`. La inspección localizó implementación relacionada para las 18 reglas; esto no sustituye pruebas dinámicas.

| RN | Tema | Evidencia estática principal | Validación pendiente clave |
|---|---|---|---|
| RN01 | Ocupación calculada por intervalo | `ContratoDao.habitacionesOcupadas` | Inicio, fin real y fechas adyacentes |
| RN02 | Un contrato vigente por habitación | `ContratosRepository` y validación de solapamiento | Solapes concurrentes y contratos futuros |
| RN03 | Pagador tercero | `AbonoEntity.pagador` | Registro y consulta |
| RN04 | Fin real cierra contrato | `fechaFinPactada`/`fechaFinReal`; `ContratosRepository.finalizar` | Fin pactado vencido sin fin real |
| RN05 | Renta única contrato-periodo | Índice único y `generarRenta` idempotente | Repetición/concurrencia |
| RN06 | No generar renta posterior al fin real | `generarRenta` y anulación al cerrar | Fechas límite e historial |
| RN07 | Base histórica de renta | Copia de renta del contrato al generar periodo | Cambio de precio/renovación |
| RN08 | Exigible = base + cargos vigentes | `CobrosRepository` y reconciliador | Cargos previos/posteriores a pagos |
| RN09 | Aplicación FIFO | `CalculosCobros` y `ReconciliadorCobros` | Pagos parciales, excedentes y múltiples rentas |
| RN10 | Saldo y crédito a favor | `CalculosCobros.saldoContrato` | Conciliación de movimientos |
| RN11 | Estado según saldo y vencimiento | `CalculosCobros.estadoRenta` | Día del vencimiento y saldo cero |
| RN12 | Adelantos son condición pactada | Campos contractuales; sin auto-cobro | Confirmar ausencia de movimientos automáticos |
| RN13 | Seis categorías de gasto | `CategoriasGasto` y repositorio | Catálogo completo/valores inválidos |
| RN14 | Garantía pactada no implica recepción | Entidad de garantía; recibido inicia en cero | Pacto sin recepción y recepción parcial |
| RN15 | Garantía separada de cobro efectivo | Origen `GARANTIA` y consultas separadas | Conciliación de informes/liquidación |
| RN16 | Resultado operativo mensual | `GastosRepository.resultadoMensual` | Conciliar cobros, devoluciones y gastos |
| RN17 | Abonos positivos y trazables | Repositorio de cobros; devoluciones referenciadas | Devoluciones acumuladas, corrección/anulación |
| RN18 | Operaciones compuestas atómicas | `RoomDatabase.withTransaction` | Fallo intermedio y rollback real |

**Resumen RN:** 18/18 con implementación relacionada localizada; 0/18 aprobadas dinámicamente por este cierre. Los casos límite se encuentran definidos en la guía de pruebas.

## 6. Estado de los 16 requisitos no funcionales (RNF)

Se conserva la definición original y el criterio de medición de `docs/16_TRAZABILIDAD_RNF.md`.

| RNF | Criterio | Estado de evidencia de este cierre |
|---|---|---|
| RNF01 | Compatibilidad API 24+ | `minSdk=24` configurado; instalación en API 24 y superior pendiente |
| RNF02 | Dispositivo de referencia 3 GB / 720×1280 | No acreditado |
| RNF03 | p95 ≤2 s con dataset y 30 aperturas | No medido |
| RNF04 | Persistencia Room/SQLite | Room v4 y migraciones declaradas; prueba de persistencia Android pendiente |
| RNF05 | Uso sin conectividad | Arquitectura local; prueba en modo avión pendiente |
| RNF06 | Usabilidad ≤5 interacciones | No medido |
| RNF07 | Accesibilidad 48×48 dp, 16 sp y TalkBack | No auditado integralmente |
| RNF08 | Importes en céntimos como `Long` | Diseño localizado; tests fuente presentes, ejecución pendiente |
| RNF09 | Fechas ISO/LocalDate y desugaring | Configuración localizada; prueba API 24/25 pendiente |
| RNF10 | Español y errores comprensibles | Se limpiaron textos técnicos localizados; revisión completa de formularios/errores pendiente |
| RNF11 | Integridad: no duplicidad ni solapes | Índice/restricciones y tests presentes; ejecución pendiente |
| RNF12 | Transacciones atómicas | Transacciones localizadas; rollback instrumentado pendiente |
| RNF13 | Tests unitarios + dos configuraciones/dispositivos | Archivos fuente presentes; ningún test ejecutado y falta evidencia de dos configuraciones |
| RNF14 | Arquitectura Kotlin/Compose/MVVM/Room | Stack localizado; entorno real del equipo no acreditado |
| RNF15 | GitHub, ramas y PR revisada | 15 commits, 2 ramas y 1 PR fusionada; la PR consultada no tiene reviews registradas |
| RNF16 | Figma/Jira/Word/UML/BPMN | UML y DOCX presentes; evidencia Figma/Jira/BPMN no localizada |

**Resumen RNF:** 0/16 completamente acreditados como cumplidos por evidencia de ejecución en este cierre. Los criterios de proceso/documentación con evidencias parciales se describen individualmente; no se rebaja ni reescribe el umbral del UML.

## 7. Documentación de funciones Kotlin

Se añadió KDoc inmediatamente antes de las declaraciones de funciones de negocio, repositorios, DAO, ViewModels, pantallas/componentes Compose, navegación, utilidades y pruebas. Los comentarios explican la responsabilidad real del método y no alteran el contrato de ejecución.

| Ámbito | Declaraciones | Con KDoc | Excepciones |
|---|---:|---:|---|
| `app/src/main` + `app/src/debug` | 258 | 252 | 6 overrides de framework |
| Incluyendo `app/src/test` + `app/src/androidTest` | 320 | 314 | Los mismos 6 overrides |

Los seis overrides excluidos son `MainActivity.onCreate`, `AppNavigation` factory `create`, tres implementaciones de `Migration.migrate` y `AplicacionDesarrollo.onCreate`. Se omiten porque su contrato está determinado por Android/Room/AndroidX; documentarlos de nuevo no aporta semántica útil. No se encontraron otras funciones sin KDoc en el recuento estático.

## 8. Limpieza de interfaz

Se revisaron textos de pantallas financieras, informes, alertas, contratos y habitaciones. Entre los ajustes aplicados:

- Se retiraron referencias visibles a Room/SQLite, Debug y versión académica en la portada de Finanzas.
- Los selectores/listados de renta, contrato, habitación e inquilino dejan de mostrar claves internas como `#id` y muestran periodo, vencimiento, nombre, habitación o fecha cuando esos datos están disponibles.
- Los movimientos económicos usan rótulos de usuario (`Pago recibido`, `Aplicación de garantía`, `Devolución`; `Yape`, `Plin`, `Efectivo`, `Transferencia`).
- Los diálogos de anulación/corrección y las constancias evitan incluir identificadores internos de abono, contrato, cargo o gasto.
- Alertas y consultas de deuda presentan importes, fechas, inquilino y habitación en lugar de claves internas.
- Los estados de garantía explican el resumen disponible sin exponer notas de versión o nombres internos.

Se conservaron flujos, validaciones, colores y estructura visual. La revisión fue estática; queda pendiente comprobar los textos, traducciones, lectores de pantalla y disposición visual en emulador/dispositivo. Los mensajes de excepción de repositorios no se presentan como texto de UI por defecto; se requiere revisar cada estado de error durante QA.

## 9. Pruebas y validaciones

### Inventario de pruebas fuente

| Suite | Archivos | Casos `@Test` localizados | Ejecución en este cierre |
|---|---:|---:|---|
| Unitarias (`app/src/test`) | 6 | 25 | No ejecutada |
| Instrumentadas (`app/src/androidTest`) | 6 | 27 | No ejecutada |
| **Total** | **12** | **52** | **0 ejecutadas en este entorno** |

### Comandos solicitados

El entorno ejecutor tiene OpenJDK `21.0.12`, no JDK 25; `ANDROID_HOME` y `ANDROID_SDK_ROOT` no están configurados y no existe `adb`. El wrapper declara Gradle `9.6.0` y su intento de descarga termina con `java.net.UnknownHostException: services.gradle.org`.

| Comando | Resultado real |
|---|---|
| `./gradlew test` | Intentado; terminó con código 1 antes de iniciar la tarea. El wrapper no pudo descargar Gradle 9.6.0 desde `services.gradle.org` por fallo de conexión/DNS. |
| `./gradlew assembleDebug` | Intentado; terminó con código 1 antes de iniciar la tarea por la misma descarga fallida. Además no hay Android SDK local instalado. |
| `./gradlew assembleRelease` | Intentado; terminó con código 1 antes de iniciar la tarea por la misma descarga fallida. No se generó APK. |
| `./gradlew connectedDebugAndroidTest` | Intentado; terminó con código 1 en la descarga del wrapper. Independientemente, no hay Android SDK, `adb` ni emulador/dispositivo disponible. |
| KSP / exportación Room | No ejecutable sin Gradle y SDK/dependencias; no se fabricaron snapshots JSON. |

### Comprobaciones estáticas

| Comprobación | Resultado | Evidencia / límite |
|---|---|---|
| Integridad ZIP original | PASS | `unzip -t` sin errores. |
| Identidad del árbol fuente | PASS | Árbol calculado desde el ZIP: `33d1c90cc7db1adb95ca031a37746f6df4ef3739`, igual al commit remoto. |
| XML | PASS | 12 archivos XML parseados correctamente. |
| YAML CI | PASS | `.github/workflows/android-ci.yml` parsea y declara dos trabajos. Parse sintáctico no equivale a run de GitHub Actions. |
| Shell wrapper | PASS | `bash -n gradlew`. |
| JSON Room v4 | PASS | `4.json` parsea como JSON válido; no se regeneró con KSP. |
| Enlaces Markdown locales | PASS | 0 destinos locales ausentes en documentos Markdown revisados. |
| Revisión estática de textos UI | PASS | 0 coincidencias de etiquetas técnicas/IDs en el escaneo de cadenas visibles configurado; no equivale a revisión visual completa. |
| KDoc | PASS | 320 declaraciones; 314 documentadas; 6 overrides excluidas; 0 funciones no-override pendientes. |
| Credenciales locales | PASS | No se encontraron `local.properties`, keystores ni archivos `.pem/.p12/.key` en la copia. No es un escaneo forense de secretos en todas las cadenas. |

Estas comprobaciones no sustituyen Kotlin compilation, Gradle, JUnit ni prueba de Room en Android.

## 10. Documentación, backlog y diagramas

- README, `BACKLOG.md`, `CHANGELOG.md`, `INSTRUCCIONES_ENTREGA.md` e índice de documentación se sincronizaron con el commit fuente correcto y el estado de QA real.
- `BACKLOG.md` conserva 22 historias ligadas a RF, épicas, criterios de aceptación, prioridad, estimaciones Fibonacci retrospectivas, responsables funcionales y revisores planificados. Se añadió tarea PBT13 para KDoc/limpieza de textos. Las estimaciones no son horas ni acreditan ejecución individual.
- `docs/11_EQUIPO_Y_GESTION.md` se actualizó con 15 commits, 2 ramas, 1 PR fusionada y 0 reviews registradas en esa PR. La distribución de RF continúa siendo responsabilidad funcional acordada, no atribución de autoría.
- `docs/05`, `docs/06` y `docs/16` mantienen las definiciones originales de RN, RF y RNF.
- Se conservan el UML DOCX y las 18 figuras PNG. No se alteró ningún diagrama porque el modelo de datos no cambió en este cierre.
- El ZIP recibido no contiene las fuentes Graphviz `.dot` mencionadas en documentación anterior; no se reconstruyeron desde PNG. El índice de diagramas se corrigió para dejarlo explícito.
- `docs/17_AUDITORIA_INTEGRAL.md` y `docs/15_ENTREGA_FINAL_Y_VALIDACION.md` se conservan como registros históricos del cierre 1.1.0; este documento 18 prevalece para el paquete derivado 1.2.0.

## 11. Equipo y evidencia de contribución

La responsabilidad funcional acordada permanece como sigue:

| Integrante | Responsabilidad funcional acordada | RF |
|---|---|---|
| Huanacuni Gomez Jean Carlos | Arquitectura, propiedades, habitaciones e integración | RF01–RF03 |
| Quispe Ñahui Alvaro Jesus | Inquilinos, contratos e historial | RF04–RF07, RF18 |
| Quispe Carbajal Kevin Hernando | Rentas, cobros, abonos y cargos | RF08–RF11, RF21 |
| Tafur Ari Marco Alejandro | Dashboard, consultas, alertas e historial | RF12–RF14, RF17, RF20 |
| Contreras Peña Rodrigo | Gastos, resultados, constancias y gráficos | RF15, RF16, RF19, RF22 |

Los metadatos de Git consultados el 11/12/2026 muestran 15 commits: diez enlazados al login `jeanhg` (incluido el merge), cuatro con autor textual `kevin` bajo `Hernando-sys` y uno con autor `Marco Tafur` bajo `marcoalejandrotafurari-wq`. El alias `kevin` no se asigna a un integrante sin confirmación. Las dos ramas visibles son `main` y `chore/limpieza-repositorio`; hay una PR fusionada (#1) y su consulta de reviews devolvió una lista vacía. Jira/Figma/BPMN no se encontraron en el ZIP. Estos datos no prueban por sí solos la autoría de cada módulo, las revisiones cruzadas ni trabajo no versionado.

Se detecta una discrepancia documental externa a la aplicación: las indicaciones generales del curso hablan de grupos de cuatro integrantes, mientras el UML y el reparto de este proyecto documentan cinco personas en Grupo 6. No se modifica el listado; el equipo debe confirmar con el docente si existe una autorización o excepción.

## 12. Inventario de archivos de esta copia de cierre

Comparación SHA-256 archivo a archivo contra el ZIP original: **72 modificados, 2 añadidos y 0 eliminados**. No se eliminó código ni documentación del proyecto.

| Estado | Archivo |
|---|---|
| Modificado | `BACKLOG.md` |
| Modificado | `CHANGELOG.md` |
| Modificado | `INSTRUCCIONES_ENTREGA.md` |
| Modificado | `README.md` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/EconomiaRegresionTest.kt` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/InterfazBasicaTest.kt` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/MigracionV1aV4Test.kt` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/PropiedadesArchivoTest.kt` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/RentaCuartoDatabaseTest.kt` |
| Modificado | `app/src/androidTest/java/com/rentacuarto/ValidacionesNegocioTest.kt` |
| Modificado | `app/src/debug/java/com/rentacuarto/demo/DatosDesarrollo.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/RentaCuartoDatabase.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/AbonoDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/AplicacionAbonoDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/CargoServicioDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/ContratoDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/GarantiaDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/GastoDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/HabitacionDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/InquilinoDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/PropiedadDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/local/dao/RentaDao.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/CalculosCobros.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/CobrosRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/ConsultasRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/ContratosRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/GastosRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/InquilinosRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/PropiedadesRepository.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/data/repository/ReconciliadorCobros.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/navigation/AppNavigation.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/navigation/Routes.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/components/DisenoRenta.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/contratos/ActualizarInquilinoScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/contratos/ContratosViewModel.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/contratos/FinalizarContratoScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/contratos/InquilinosViewModel.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/CobrosScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/ControlesEconomia.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/EconomiaHomeScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/EconomiaViewModels.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/GarantiasScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/GastosScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/economia/InformesScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/inicio/AlertasScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/propiedades/ActualizarHabitacionScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/propiedades/ActualizarPropiedadScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/propiedades/HabitacionFormScreen.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/propiedades/HabitacionesViewModel.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/propiedades/PropiedadesViewModel.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/ui/theme/Theme.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/util/CategoriasGasto.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/util/DineroUtils.kt` |
| Modificado | `app/src/main/java/com/rentacuarto/util/FechaUtils.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/CalculosCobrosTest.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/CalculosEconomicosAdicionalTest.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/CategoriasGastoTest.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/DineroUtilsTest.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/PeriodosUtilsTest.kt` |
| Modificado | `app/src/test/java/com/rentacuarto/ReglasContratoTest.kt` |
| Modificado | `docs/02_INSTALACION.md` |
| Modificado | `docs/03_ARQUITECTURA.md` |
| Modificado | `docs/04_MODELO_DE_DATOS.md` |
| Modificado | `docs/07_ESTADO_Y_PENDIENTES.md` |
| Modificado | `docs/09_GUIA_DESARROLLADORES.md` |
| Modificado | `docs/10_HOJA_DE_RUTA.md` |
| Modificado | `docs/11_EQUIPO_Y_GESTION.md` |
| Modificado | `docs/15_ENTREGA_FINAL_Y_VALIDACION.md` |
| Modificado | `docs/16_TRAZABILIDAD_RNF.md` |
| Modificado | `docs/17_AUDITORIA_INTEGRAL.md` |
| Modificado | `docs/INDICE.md` |
| Modificado | `docs/diagramas/README.md` |
| Añadido | `.github/workflows/android-ci.yml` |
| Añadido | `docs/18_AUDITORIA_CIERRE_1.2.0.md` |

El ZIP final excluye cachés, datos locales, credenciales y artefactos de compilación.

## 13. Pendientes reales antes de declarar entrega validada

1. Ejecutar `./gradlew test`, `assembleDebug`, `assembleRelease` y `connectedDebugAndroidTest` con JDK 25, Gradle 9.6.0, AGP 9.5.3, SDK 37 y un emulador/device configurado; corregir cualquier fallo real.
2. Ejecutar KSP y comparar `app/schemas/.../4.json`; recuperar los snapshots históricos v1–v3 si el equipo conserva las fuentes de esos esquemas; probar Room v1/v2/v3→v4 con datos y claves foráneas reales.
3. Ejecutar pruebas de regresión financieras, concurrencia, rollback, duplicidad, solapamiento, fechas, devolución, garantía, estado de cuenta y consultas históricas.
4. Probar instalación/persistencia/modo avión/backup en API 24 y otra versión. Definir exportación/importación protegida si el curso o uso real requiere traslado de datos.
5. Medir RNF02/RNF03 en el equipo de referencia; completar RNF06/RNF07/RNF10 y repetir pruebas en dos configuraciones para RNF13.
6. Abrir el workflow Android CI en GitHub y acreditar su primera ejecución. El YAML agregado en esta copia no está publicado y no tiene run.
7. Recuperar los fuentes DOT originales si se requiere edición de diagramas; confirmar con el docente la discrepancia general sobre tamaño del grupo y aportar pruebas externas Figma/Jira/BPMN si son exigidas.
8. Generar, instalar y revisar APK Release únicamente después de superar QA; mantener `versionName=1.1.0` hasta decidir y validar una publicación nueva.

## 14. Evaluación de preparación académica

**Preparación documental:** avanzada; requisitos, backlog, responsables funcionales, KDoc y limitaciones están explicitados y se diferencian de la evidencia histórica.  
**Preparación estática del código:** inspeccionada; no se introdujeron cambios en reglas ni persistencia durante este cierre.  
**Preparación para evaluación funcional:** condicionada; los 22 RF y 18 RN tienen rutas de código identificadas, pero no se ejecutaron sus criterios.  
**Preparación para declarar QA final / Release:** no aprobada todavía; faltan Gradle, pruebas Android, mediciones RNF, evidencia externa y ejecución de CI.

La entrega debe presentarse como **copia fuente auditada y preparada para validación**, no como versión Android probada o Release certificada.
