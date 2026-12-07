## [1.0.0] — Código de entrega académica (pendiente QA Android)

- Room v3: archivado/reactivación de propiedades sin borrar historiales; migración v2→v3.
- Búsqueda por teléfono y rango configurable de alertas contractuales.
- Avisos sobre deuda generada/garantía antes de finalizar un contrato.
- Informes de seis meses (cobros, gastos, ocupación) y compartir estado de cuenta mediante Intent de Android.
- Más pruebas unitarias, Room, migración v1→v3 y navegación Compose.
- Simplificada la configuración de JDK (sin plugin externo Foojay ni daemon JVM fijo), desactivado backup automático.
- Esta versión requiere que el grupo ejecute todas las pruebas Android y recopile evidencias; no se inventan resultados.

# Historial de cambios

Los cambios describen entregables de código y documentación. No se usan como sustituto de pruebas en dispositivo.

## [0.9.0-beta] — Integración funcional de finanzas (pre-final)

### Agregado
- Sección Finanzas en la navegación inferior y accesos a cobros/garantía desde contratos.
- `CobrosViewModel`, `GastosViewModel` y `ConsultasViewModel` conectados a repositorios reales.
- Pantallas de rentas, cargos, pagos, garantía, gastos e informes, con formularios y mensajes de error.
- Correcciones y anulaciones lógicas de abonos, cargos y gastos, con recálculo de aplicaciones.
- Pruebas instrumentadas de regresión económica y una prueba de migración de v1 a v2.
- Documentos `12_AUDITORIA_USAGES.md`, `13_GUIA_VERSION_0_9.md` y `14_PLAN_QA_BETA.md`.

### Conservado / delimitado
- Sin cambios de esquema Room: `version=2`, diez Entity y diez DAO.
- Las recepciones de garantía continúan sin bitácora individual por fecha/medio (limitación UML).
- No hay servidor, nube ni exportación de informes. Los tests de v0.9 requieren ejecución en Android Studio.

## [Sin publicar] — Mantenimiento del repositorio

- Normalizada la identidad Android (`com.rentacuarto`) y el nombre visible del producto.
- Retiradas del código versionado las plantillas y clases obsoletas de demostración.
- Añadidas las pruebas de cálculos y Room que estaban preparadas pero no publicadas en `main`.
- Ajustados `.gitignore` y `.gitattributes` para evitar archivos locales y diferencias de salto de línea.
- Aún falta verificar la compilación Android, las pruebas y la migración Room en dispositivo.

## [0.4.0] — Integración de datos y documentación

### Agregado
- Modelo Room v2 con **10 entidades y 10 DAO** según el UML profesional.
- Migración incremental v1→v2 y retrocarga de garantías **pactadas**, sin asumir recepción.
- Repositorios de cobros, garantías y gastos; utilitario puro de distribución y estados.
- Pruebas de lógica de cálculo y documentación profesional con trazabilidad **RF01–RF22**.
- 18 diagramas extraídos del documento de referencia, archivo UML y guía de integración.

### Ajustado
- Nombre visible de la app a **RentaCuarto** y textos temporales retirados.
- Configuración de desarrollo con datos ficticios aislados de Release.
- Normalización del identificador de aplicación Android.

### Verificación pendiente
- Compilación Android y validación real de Room v2/migración en emulador.
- Integración visual de los módulos económicos y pruebas de extremo a extremo.

## [0.3.x] — Avance funcional anterior

- Pantallas de Inicio, Propiedades, Habitaciones, Inquilinos y Contratos.
- CRUD básico, disponibilidad, registro y finalización contractual con base Room v1.
- Datos ficticios para desarrollo en compilaciones Debug.

> Las fechas y versiones anteriores no se infieren como Releases oficiales de GitHub. Los commits del repositorio son la fuente de cambios publicados.
