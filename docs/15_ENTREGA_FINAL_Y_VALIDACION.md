# 15 · Paquete de consolidación v1.1.0 — registro histórico de entrega y validación

**Corte:** 11/12/2026. **Artefacto histórico:** consolidación 1.1.0 documentada a partir del archivo entonces denominado `RentaCuarto_v1.1.0_corregido.zip`. Este documento no describe por sí solo la copia de `main` recibida después. Para el paquete fuente contrastado con GitHub y el cierre documental 1.2.0, prevalece `docs/18_AUDITORIA_CIERRE_1.2.0.md`. La configuración Android sigue en `versionName=1.1.0` y `versionCode=4`; no se generó ni validó un APK Release.

## Tecnologías y alcance preservados

- Kotlin, Jetpack Compose, Material 3, Navigation Compose y ViewModel.
- Room/SQLite, diez entidades de dominio y diez DAO; versión de esquema 4.
- Sin backend, sincronización, autenticación multiusuario ni nuevas tablas de bitácora no contempladas en el UML.
- Importes `Long` en céntimos y fechas ISO.
- Datos de demostración permanecen aislados en `app/src/debug/`.

## Correcciones incluidas

- Resumen de Inicio filtrado por propiedades activas y ocupación vigente a la fecha de referencia.
- Política Android de backup/transferencia desactivada mediante manifest y reglas XML para datos locales.
- Rentas con vencimiento posterior al fin real marcadas como anuladas sin borrado, con redistribución FIFO dentro de la transacción de cierre.
- Garantía liquidada protegida frente a futuras ediciones/anulaciones de cargos.
- Validación de fecha no futura en abonos y devoluciones.
- Devoluciones vinculadas al abono original, con límite acumulado y nueva reconciliación FIFO.
- Consultas de disponibilidad por fecha, deuda por corte, movimientos de cobro diferenciados, alertas de deuda, rango mensual, desglose por categorías, constancia individual de abono y gráfico comparativo de gasto/resultado.
- Room v4, migración incremental v3→v4 y exportación de esquema habilitada en Gradle/KSP.

El detalle de archivos, limitaciones y evidencia está en `docs/17_AUDITORIA_INTEGRAL.md` y el estado de cada historia en `BACKLOG.md`.

## Validación en Windows

1. Abrir la carpeta que contiene `settings.gradle.kts` en Android Studio.
2. Configurar JDK 25 (wrapper/Gradle Daemon) y SDK 37 para compilar; instalar API 24 y otra API superior para compatibilidad.
3. Sincronizar Gradle y verificar la salida de KSP/Room. Guardar snapshots generados en `app/schemas/`.
4. Ejecutar:

```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleRelease
```

5. Ejecutar CA01–CA10, M01–M18 y los escenarios R01–R09 de `docs/08_GUIA_DE_PRUEBAS.md`.
6. Probar migración real con datos de versiones 1, 2 y 3, modo avión, backup/transferencia, API 24 y otra API.
7. Medir RNF02/RNF03 y auditar RNF06/RNF07/RNF10/RNF13. Registrar evidencia reproducible.
8. Solo después de resolver defectos, generar/instalar el APK Release y publicar un tag/Release.

Los comandos anteriores son procedimientos, no resultados. En este paquete no se ejecutaron Gradle, KSP, JUnit ni pruebas instrumentadas porque el entorno de edición no disponía de Gradle descargado ni Android SDK.

## Pruebas presentes

Unitarias: `CalculosCobrosTest`, `CalculosEconomicosAdicionalTest`, `DineroUtilsTest`, `PeriodosUtilsTest`, `ReglasContratoTest`.

Instrumentadas: `EconomiaRegresionTest`, `InterfazBasicaTest`, `MigracionV1aV4Test`, `PropiedadesArchivoTest`, `RentaCuartoDatabaseTest`, `ValidacionesNegocioTest`.

La presencia de tests no implica ejecución ni porcentaje de cobertura. El workflow `.github/workflows/android-ci.yml` queda configurado para ejecutar build/unitarios y pruebas instrumentadas, pero su primer run no está acreditado. La simulación SQLite de migración 3→4 no sustituye la prueba instrumentada Room.

## Límites y decisiones pendientes

- Los cargos/gastos se editan sobre la fila actual. Los informes no pueden reconstruir todas las versiones de importes previas a una edición retroactiva.
- La garantía mantiene totales agregados; no se añadió una bitácora individual por recepción/devolución porque el UML define diez entidades.
- La generación de rentas sigue siendo bajo demanda conforme al alcance actual.
- Desactivar backup automático reduce exposición, pero implica que la base local no se restaure automáticamente al reinstalar/cambiar de dispositivo. No hay exportación/importación explícita.
- RNF02/RNF03 no medidos; RNF06/RNF07/RNF10 requieren auditoría; RNF13 necesita resultados en dos configuraciones/dispositivos; RNF15/RNF16 necesitan evidencia real del equipo/herramientas.
- No se generó APK ni se creó GitHub Release. El workflow de CI se agregó, pero no hay un run completado asociado a esta copia.

## Gestión del grupo y evidencia Git

El grupo oficial es **Grupo 6**. Las responsabilidades funcionales y la evidencia Git consultada se detallan en `docs/11_EQUIPO_Y_GESTION.md`; no se atribuye autoría por módulo a partir de la planificación. El ZIP carece de `.git`.

## Registro de validación

| Fecha | Commit | API/dispositivo | assembleDebug | unit tests | instrumented tests | Release | RNF / evidencias | Responsable |
|---|---|---|---|---|---|---|---|---|
| 11/12/2026 | No disponible: ZIP sin `.git` | Entorno de edición sin Android SDK/Gradle descargado | No ejecutado | No ejecutado | No ejecutado | No generado | Pendiente | Equipo del Grupo 6; ejecución externa por confirmar |

## Consolidación técnica 1.1.0

El catálogo RN13 se comparte desde `CategoriasGasto` entre pantalla y repositorio; los tests de `PeriodosUtils` cubren el rango mensual que utiliza el informe. La función heredada `ultimosSeis()` se retiró al no tener consumidores de producción.
