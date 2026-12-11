# Historial de cambios

Los cambios documentan código y documentación; no sustituyen pruebas ejecutadas. Las versiones históricas no deben presentarse como GitHub Releases salvo que exista la publicación correspondiente.

## [Unreleased] — Consolidación documental

- Se incorpora `BACKLOG.md` con 22 historias de usuario y tareas transversales.
- Se actualiza RF01–RF22 a partir de la redacción del UML vigente y se separan implementación estática y QA.
- Se incorpora matriz completa RNF01–RNF16 con criterios medibles y evidencia pendiente.
- Se actualiza arquitectura y modelo de datos para reflejar Compose, ViewModels, repositorios, Room v3 y migraciones 1→2→3.
- Se corrige el estado documental del módulo Finanzas: hay pantallas y ViewModels; esto no implica pruebas aprobadas.
- Se archivan guías de v0.9 Beta para evitar que se interpreten como documentación vigente.
- Se registra la contradicción de respaldo: el manifiesto inspeccionado tiene `allowBackup=true`; por ello no se acredita desactivación del backup.
- No se modificó código de aplicación ni se ejecutaron pruebas Gradle en este paquete documental.

## [1.0.0] — Código de entrega académica (QA Android pendiente)

- Room v3: archivado/reactivación de propiedades sin borrar relaciones; migración 2→3.
- Búsqueda por teléfono y umbrales de alerta contractual.
- Avisos sobre deuda generada/garantía antes de finalizar contrato.
- Informes de seis meses y compartir estado de cuenta mediante Intent de Android.
- Pruebas unitarias, instrumentadas, migración v1→v3 y navegación Compose incluidas.
- **Corrección de registro:** una versión anterior de esta documentación afirmaba que Android backup estaba desactivado. La auditoría del manifiesto encontró `allowBackup=true`; el estado real requiere corrección y prueba.
- Compilación Android y pruebas en dispositivo pendientes de evidencia.

## [0.9.0-beta] — Integración funcional de Finanzas

- Sección Finanzas y pantallas de rentas, cargos, pagos, garantías, gastos e informes.
- ViewModels conectados a repositorios reales.
- Correcciones/anulaciones lógicas de abonos, cargos y gastos.
- Pruebas instrumentadas de regresión económica y migración.
- Documentos beta preservados en `docs/historico/`.

## [0.4.0] — Integración de datos y documentación

- Modelo Room v2 con diez entidades y diez DAO; migración v1→v2.
- Repositorios económicos, utilidades de cálculo y primeras pruebas.
- Diagramas extraídos del UML vigente.

## [0.3.x] — Avance funcional anterior

- Inicio, Propiedades, Habitaciones, Inquilinos y Contratos con Room v1 y datos ficticios Debug.
