# 07 · Estado del proyecto y pendientes técnicos

**Corte de auditoría documental:** 10/12/2026. **Referencia inspeccionada:** rama `main`, commit `4b24d39bb2ef5de874287739424819fe137114ce` al momento de la revisión.

Este documento reemplaza estados de un corte anterior que describían Finanzas como «pendiente de integración visual». La inspección de la rama actual encontró pantallas y conexiones de ViewModel/Repository en ese módulo. La existencia estática no se presenta como QA aprobada.

## Implementación encontrada

- Inicio y alertas de fin pactado.
- CRUD de propiedades y habitaciones, con archivado/reactivación.
- Registro, búsqueda y edición de inquilinos.
- Registro, edición, detalle y finalización de contratos.
- Pantallas de rentas, cargos, abonos, corrección/anulación, garantías, gastos e informes.
- Estado de cuenta, consulta de deuda, ocupación por fecha y evolución de seis meses.
- Compartición de texto del estado de cuenta mediante `Intent.ACTION_SEND`.
- Room con diez entidades, diez DAO y versión 3; migraciones 1→2 y 2→3 declaradas.
- Pruebas unitarias e instrumentadas presentes.

## No acreditado

- `assembleDebug` y `assembleRelease` en entorno limpio.
- Ejecución de `testDebugUnitTest` y `connectedDebugAndroidTest`.
- Pruebas en API 24 y una API superior.
- Funcionamiento de todos los procesos en modo avión.
- Mediciones p95 de RNF03.
- Auditoría completa de accesibilidad RNF07.
- Validación con dos dispositivos/configuraciones RNF13.
- APK final instalado y probado / GitHub Release.
- Revisión cruzada de todos los PR y contribución demostrable de los cinco integrantes.

## Hallazgos confirmados por inspección estática

| ID | Hallazgo | Impacto | Trabajo relacionado |
|---|---|---|---|
| F01 | `InicioScreen.kt` cuenta habitaciones de todas las propiedades cuando el filtro es «Todas», mientras `propiedades` corresponde a propiedades activas. Las habitaciones de propiedades archivadas pueden entrar en el total global. | Métrica de ocupación potencialmente incorrecta. | PBT01 / PB01 / PB12 |
| F02 | `AndroidManifest.xml` declara `android:allowBackup="true"`; los XML de respaldo no acreditan exclusiones específicas. Documentación previa afirmaba respaldo desactivado. | Exposición potencial de datos personales en backup. | PBT02 / RNF04 / RNF05 |
| F03 | `RentaCuartoDatabase.kt` define `exportSchema = false`. | No se versionan esquemas JSON para auditoría formal de migraciones. | PBT03 / RNF13 |
| F04 | `AlertasScreen.kt` filtra contratos próximos al fin pactado con umbrales 7/15/30/60 días; no se ve allí alerta de rentas vencidas. | RF17 solo parcialmente acreditado. | PB17 |
| F05 | `InformesScreen.kt` comparte el estado de cuenta; no se localizó una acción separada para constancia de abono. | RF19 parcial. | PB19 |
| F06 | La evolución de seis meses muestra barras de cobros/gastos y texto de resultado; no hay selector de rango en esa sección ni gráfico explícito de resultados comparados. | RF20/RF22 parciales. | PB20/PB22 |
| F07 | Consultas de deuda usan cargos vigentes actuales y fechas de movimientos; no reconstruyen versiones históricas de cargos editados. | No equivale a auditoría temporal. | PB13/PB20/PBT07 |
| F08 | Cargos/gastos se editan en el registro actual; los abonos tienen corrección trazable por anulación y nueva fila. | Nivel de historial desigual entre tipos de movimiento. | PBT07 / PB15 / PB21 |
| F09 | La validación contractual es conservadora cuando hay contrato sin fin real, incluso ante un nuevo inicio futuro. | Limita agenda de contratos futuros no solapados. | PB03 / PB05 |

## Contradicciones documentales corregidas en este paquete

- README declaraba Grupo 10 al inicio y Grupo 6 en la sección de equipo. El README actualizado omite un número no confirmado; la asignación del equipo queda en su documento específico.
- La matriz RF y el estado antiguo decían que varias pantallas financieras no existían, aunque hay `CobrosScreen`, `GarantiasScreen`, `GastosScreen`, `InformesScreen` y `EconomiaViewModels.kt`.
- `docs/04` y `docs/09` describían Room v2; el código está en v3.
- La guía final afirmaba backup desactivado; el manifiesto observado conserva `allowBackup=true`.
- La documentación antigua describía RF19/RF20 como sin pantalla; ahora se clasifican por la implementación real y sus brechas.

## Pendientes priorizados

1. P0: definir y corregir política de respaldo Android; corregir resumen global de ocupación; compilar y ejecutar las pruebas.
2. P1: habilitar exportación de esquema Room; validar RF03/RF05, deuda histórica, alerta de obligaciones vencidas, desglose económico, constancia de abono y gráficos; medir RNF03 y revisar RNF07/RNF13.
3. P2: consolidar CI, contribuciones, herramientas y artefactos de gestión; preparar Release únicamente después de QA.

El detalle accionable está en `BACKLOG.md`; los estados por requisito están en RF/RNF.
