# 17 · Auditoría integral del repositorio

**Corte:** 10/12/2026 · **Rama/commit inspeccionado:** `main` / `4b24d39bb2ef5de874287739424819fe137114ce`.

## Alcance de la revisión

Se inspeccionaron el árbol Git, README, CONTEXT, documentación 01–15, reglas RN01–RN18, matriz RF01–RF22, configuración Gradle y manifest, clase Room, navegación, ViewModels, repositorios de inmuebles/contratos/economía, pantallas de Finanzas e Inicio/Alertas y archivos de pruebas unitarias/instrumentadas.

**No se ejecutó Gradle ni se instaló la aplicación** en este entorno. Por eso no se declara compilación exitosa, tests aprobados, rendimiento medido ni compatibilidad verificada.

## Evaluación técnica estática

| Dimensión | Valoración orientativa | Fundamento |
|---|---:|---|
| Organización del código | 9/10 | Paquetes por UI, navegación, datos, repositorios y utilidades. |
| Selección tecnológica | 9/10 | Kotlin, Compose, Material 3, ViewModel, Room y SQLite coherentes con app local. |
| Arquitectura interna | 8/10 | Separación razonable; factoría manual en navegación y lógica concentrada en repositorios. |
| Modelo de datos | 8.5/10 | Diez entidades, FK/índices y migraciones; `exportSchema=false` y auditoría financiera limitada. |
| Lógica de negocio | 8/10 | FIFO, idempotencia y transacciones; limitaciones temporales, contratos futuros y algunas extensiones incompletas. |
| Documentación antes de esta actualización | 5.5/10 | Contradicciones de versión/estado y trazabilidad antigua. |
| Evidencia de validación | 3.5/10 | Tests escritos, pero sin resultados acreditados. |

Puntuaciones orientativas de inspección estática, no nota oficial ni resultado de pruebas.

## Hallazgos confirmados

1. **Documentación desactualizada:** el README/changelog describen pantallas financieras integradas, pero `docs/06`, `docs/07` y `docs/03` aún las declaran sin UI. La inspección identificó `CobrosScreen`, `GarantiasScreen`, `GastosScreen`, `InformesScreen` y sus ViewModels/repositorios.
2. **Backup contradictorio:** manifest con `allowBackup=true` mientras documentación afirma backup desactivado. No se debe utilizar esa afirmación hasta corregir XML/manifest y probar Android Auto Backup.
3. **Ocupación global:** `InicioScreen` filtra habitaciones por propiedad solo cuando hay ID seleccionado. En «Todas las propiedades», se usan todas las habitaciones; el flujo de propiedades muestra activas. Puede incluir habitaciones archivadas en el total.
4. **Room sin esquema exportado:** `exportSchema=false` con Room v3 y migraciones 1→2/2→3.
5. **Alertas incompletas:** `AlertasScreen` implementa contratos próximos a fin pactado con umbrales 7/15/30/60 días; la misma pantalla no evidencia alertas de obligaciones vencidas.
6. **Compartición parcial:** `InformesScreen` comparte el estado de cuenta con `ACTION_SEND`; no se localizó acción independiente para constancia individual de abono.
7. **Histórico limitado:** evolución de seis meses desde consultas de datos actuales; no reconstruye versiones históricas inmutables de cargos/gastos.
8. **RF22 parcial:** barras de cobros y gastos por mes, sin selector de rango explícito ni visualización comparativa del resultado como exige el RF.
9. **Contratos futuros:** `ContratosRepository` adopta regla conservadora si el contrato anterior carece de fin real; puede bloquear agendas futuras que no se solapen por intervalo.
10. **Trazabilidad desigual:** los abonos se corrigen con anulación y nueva fila; cargos/gastos se editan sobre el mismo registro.

## Catálogo funcional

El catálogo fuente de 22 RF está transcrito en `docs/06_TRAZABILIDAD_RF.md`. Estado estático resumido:
- Implementación encontrada: RF01, RF02, RF04, RF06–RF11, RF15, RF18, RF21.
- Parcial o requiere completar criterio: RF03, RF05, RF12–RF14, RF16–RF17, RF19–RF20, RF22.
- **QA de los 22 RF: pendiente de ejecución.**

La clasificación no debe confundirse con aprobación: cada RF requiere ejecutar sus criterios CA y escenarios límite.

## Reglas de negocio

RN01–RN18 se encuentran mapeadas en `docs/05_REGLAS_DE_NEGOCIO.md`. La implementación estática de idempotencia, FIFO, montos Long en céntimos, origen GARANTIA y transacciones es una fortaleza. La aprobación queda condicionada a probar fechas límite, pagos/cargos, garantías y rollback.

## Requisitos no funcionales

Se recuperó la redacción original de los 16 RNF de la sección 3 del UML. La matriz completa está en `docs/16_TRAZABILIDAD_RNF.md`. Los RNF01/RNF04/RNF05/RNF08/RNF09/RNF11/RNF12 muestran configuración o código relacionado, pero todos requieren evidencia apropiada. RNF02/RNF03/RNF06/RNF07/RNF13 no están acreditados. RNF14–RNF16 son arquitectura/proceso y requieren evidencia de equipo y herramientas.

## Gestión y documentación

- Falta Product Backlog consolidado; este paquete incorpora `BACKLOG.md`.
- Grupo 10/Grupo 6 aparecía en distintas partes del README. Esta versión omite un número hasta confirmarlo.
- Responsabilidades de `docs/11` son planificadas, no prueba de aportación real.
- Las guías beta 0.9 y su QA se mueven a `docs/historico/`; se preserva el contenido histórico, no se presenta como vigente.
- La documentación activa se limita a descripción, instalación, arquitectura, datos, reglas, RF, estado, QA, guía de desarrollo, hoja de ruta, equipo, usages, trazabilidad RNF y entrega.

## Decisiones de corrección

| Tipo de brecha | Decisión |
|---|---|
| Código ya cumple y documento está viejo | Corregir documentación; no reescribir código. |
| Requisito incompleto en UI o comportamiento | Abrir/actualizar PB con criterio; corregir código y luego documentar. |
| Requisito ambiguo o limitación de modelo | Registrar decisión de alcance con el equipo/docente antes de cambiar fuente UML. |
| Código existe sin prueba | Crear/ejecutar prueba; no marcar aceptado. |
| RNF de proceso | Adjuntar artefactos/PR/revisiones reales, no inventar métricas. |

## Limitación de esta auditoría

La revisión es estática, basada en el contenido público de la rama principal y en la especificación UML adjunta al repositorio. No reemplaza compilación, ejecución, inspección de accesibilidad, prueba en dispositivos ni revisión formal del docente.
