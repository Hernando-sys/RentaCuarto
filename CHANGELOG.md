# Historial de cambios

Los cambios del cierre 1.2.0 corresponden al paquete documental y de calidad; la versión Android configurada sigue siendo 1.1.0 (`versionCode=4`) hasta superar QA y definir una publicación.

Los cambios describen el contenido fuente; no sustituyen pruebas ejecutadas. Ninguna versión se presenta como GitHub Release sin publicación verificable.

## [Paquete de cierre documental 1.2.0] — 11/12/2026 (sin bump de app Android)

- Contrastado `RentaCuarto-main.zip` con el HEAD remoto `16beb980d9a2ad025af53cbeee97cebb5b21b531` y el árbol `33d1c90cc7db1adb95ca031a37746f6df4ef3739`; el ZIP de cierre es una copia derivada y no tiene commit propio.
- Añadidos KDoc a 314 de 320 declaraciones Kotlin de producción, Debug y pruebas. Se excluyen seis overrides de ciclo de vida/framework.
- Depurados textos visibles en pantallas financieras, informes, alertas y selección/edición de inmuebles para no exponer nombres técnicos o identificadores internos localizados.
- Añadido `.github/workflows/android-ci.yml` para build, pruebas unitarias y pruebas instrumentadas en emulador; el workflow no tiene ejecución acreditada.
- Sincronizados README, backlog, índices, trazabilidad y reportes con el estado real del ZIP y los metadatos Git. No se modificó la lógica funcional ni el modelo de datos en este cierre.
- Se conserva `versionName=1.1.0` / `versionCode=4`: no se generó APK ni se certificó QA; la etiqueta 1.2.0 identifica este paquete de cierre, no una versión publicada de Android.
- Informe completo: `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

## [1.1.0] — Consolidación de cierre académico (código fuente; QA Android pendiente)

- Incrementada la versión Android a `versionName=1.1.0` y `versionCode=4`; se sincronizaron las referencias de entrega.
- Corregida la cancelación de la consulta de aviso de cierre para impedir que una respuesta anterior sobrescriba la selección más reciente.
- `GastosViewModel` cancela las consultas de resultado en curso antes de mutar gastos, evitando que una lectura anterior sobrescriba el resumen posterior a la operación.
- En la revisión del paquete recibido se comprobó que el workflow citado en documentación no estaba en el árbol fuente; la definición `.github/workflows/android-ci.yml` se incorporó durante el cierre 1.2.0 y aún no tiene un run verificado.
- Consolidado `BACKLOG.md` con épicas, sprints retrospectivos, puntos relativos, responsables funcionales, revisores, Definition of Ready/Done y evidencia Git separada de autoría.
- Confirmado el Grupo 6 a partir del UML y sincronizada la responsabilidad funcional de los cinco integrantes.
- El historial de consolidación 1.1.0 documentó la actualización de las figuras ER, clases, estados de renta y actividad de devoluciones. En el ZIP de `main` recibido se conservan las figuras PNG, pero no se encontraron las fuentes Graphviz `.dot` mencionadas en documentación anterior; no se reconstruyeron fuentes a partir de imágenes.
- Se retiraron copias redundantes de los documentos beta del directorio activo; las versiones históricas permanecen en `docs/historico/`.
- Corregido el resumen de ocupación para excluir habitaciones de propiedades archivadas y evaluar contratos en el intervalo vigente.
- Aplicada política de privacidad Android: `allowBackup=false` y exclusiones de datos locales para backup legacy, cloud y device-transfer.
- Room actualizado de esquema v3 a v4; migración incremental añade el estado de renta anulada y relación de devolución con el abono original, reconstruyendo la tabla de aplicaciones para preservar claves foráneas.
- Habilitado `exportSchema=true` y configurado KSP `room.schemaLocation`; se incluye el snapshot Room v4 `4.json`, pero no snapshots históricos v1–v3.
- El cierre real anula sin borrar rentas con vencimientos posteriores y redistribuye FIFO en transacción.
- Protegida la garantía liquidada frente a alteraciones posteriores de cargos; se valida que abonos/devoluciones no tengan fecha futura.
- Añadido registro trazable de devoluciones con referencia al cobro original, límite de importe acumulado y recálculo de aplicaciones.
- Completa disponibilidad por fecha en el formulario de contrato, alertas de deuda vencida, consultas por fecha/rango, movimientos efectivos/devoluciones/garantía, desglose de gasto, constancia individual y gráfico comparativo de gastos/resultado. El resultado operativo mensual descuenta devoluciones del periodo y gastos a los cobros efectivos brutos.
- Añadidas pruebas unitarias/instrumentadas de regresión para rangos, migración, disponibilidad, contratos futuros, devoluciones, cierre y garantía.
- Actualizadas matrices RF/RNF, reglas de negocio, arquitectura, modelo de datos, pruebas, backlog y auditoría.
- No se ejecutaron Gradle/KSP/JUnit/instrumentadas ni se generó APK porque el entorno no tenía Android SDK y no pudo descargar Gradle; ver `docs/17_AUDITORIA_INTEGRAL.md`.

- Se centralizó el catálogo de seis categorías de gasto para UI y Repository, evitando divergencias.
- Se retiró `PeriodosUtils.ultimosSeis()`, que no tenía consumidor en producción; los tests ahora cubren el rango mensual inclusivo usado por los informes.
- Se añadió `CategoriasGastoTest` y se actualizó la auditoría de usages.

## [1.0.0] — Código de entrega académica

- Kotlin, Jetpack Compose, Material 3, ViewModel y Room/SQLite.
- Diez entidades y diez DAO con migraciones iniciales v1→v2→v3.
- Inicio, Propiedades, Habitaciones, Inquilinos, Contratos y Finanzas.
- Gestión de rentas, cargos, abonos, garantías, gastos e informes.
- Pruebas unitarias e instrumentadas presentes; compilación y QA Android pendientes de evidencia.

## [0.9.0-beta] — Integración funcional de Finanzas

- Sección Finanzas y pantallas de rentas, cargos, pagos, garantías, gastos e informes.
- ViewModels conectados a repositorios.
- Correcciones/anulaciones lógicas de abonos, cargos y gastos.
- Pruebas instrumentadas de regresión económica y migración.
- Documentos beta preservados en `docs/historico/`.

## [0.4.0] — Integración de datos y documentación

- Modelo Room v2 con diez entidades y diez DAO; migración v1→v2.
- Repositorios económicos, utilidades de cálculo y primeras pruebas.
- Diagramas extraídos del UML vigente.

## [0.3.x] — Avance funcional anterior

- Inicio, Propiedades, Habitaciones, Inquilinos y Contratos con Room v1 y datos ficticios Debug.
