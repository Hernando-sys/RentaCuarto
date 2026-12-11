# Historial de cambios

Los cambios describen el contenido fuente; no sustituyen pruebas ejecutadas. Ninguna versión se presenta como GitHub Release sin publicación verificable.

## [Unreleased] — Estabilización y completitud funcional sobre ZIP v1.0.0

- Corregido el resumen de ocupación para excluir habitaciones de propiedades archivadas y evaluar contratos en el intervalo vigente.
- Aplicada política de privacidad Android: `allowBackup=false` y exclusiones de datos locales para backup legacy, cloud y device-transfer.
- Room actualizado de esquema v3 a v4; migración incremental añade el estado de renta anulada y relación de devolución con el abono original, reconstruyendo la tabla de aplicaciones para preservar claves foráneas.
- Habilitado `exportSchema=true` y configurado KSP `room.schemaLocation`; los JSON deben generarse al ejecutar Gradle/KSP y no se fabricaron manualmente.
- El cierre real anula sin borrar rentas con vencimientos posteriores y redistribuye FIFO en transacción.
- Protegida la garantía liquidada frente a alteraciones posteriores de cargos; se valida que abonos/devoluciones no tengan fecha futura.
- Añadido registro trazable de devoluciones con referencia al cobro original, límite de importe acumulado y recálculo de aplicaciones.
- Completa disponibilidad por fecha en el formulario de contrato, alertas de deuda vencida, consultas por fecha/rango, movimientos efectivos/devoluciones/garantía, desglose de gasto, constancia individual y gráfico comparativo de gastos/resultado. El resultado operativo mensual descuenta devoluciones del periodo y gastos a los cobros efectivos brutos.
- Añadidas pruebas unitarias/instrumentadas de regresión para rangos, migración, disponibilidad, contratos futuros, devoluciones, cierre y garantía.
- Actualizadas matrices RF/RNF, reglas de negocio, arquitectura, modelo de datos, pruebas, backlog y auditoría.
- No se ejecutaron Gradle/KSP/JUnit/instrumentadas ni se generó APK porque el entorno no tenía Android SDK y no pudo descargar Gradle; ver `docs/17_AUDITORIA_INTEGRAL.md`.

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
