# RentaCuarto 1.0.0 — Leer antes de entregar

Este ZIP es **el proyecto Android Studio completo**, no un APK instalado ni un repositorio Git actualizado automáticamente.

1. Abrir `RentaCuarto/` como proyecto, sincronizar Gradle.
2. Ejecutar `assembleDebug`, `testDebugUnitTest` y `connectedDebugAndroidTest` con emulador.
3. Revisar `docs/15_ENTREGA_FINAL_Y_VALIDACION.md` y ejecutar M01–M14. Registrar evidencias.
4. Entregar el código, UML, documentación y APK generado **solo después de pasar las pruebas reales**.
5. Para GitHub, integrar mediante una rama y Pull Request; no copiar `.git` ni sobrescribir `main` sin revisión.

## Cambios de versión

- v1.0.0 en `app/build.gradle.kts` (`versionCode=3`).
- Room v3: agrega `propiedades.activa` (archivo y reactivación sin borrado) con migración 2→3.
- Compartir estado de cuenta por `Intent.ACTION_SEND`, panel histórico de seis meses con indicadores Compose.
- Búsqueda por teléfono, alertas con umbral 7/15/30/60 días y advertencias de cierre.
- Pruebas adicionales de Android, Room y cálculos unitarios.

**No afirmar que todas las pruebas Android están aprobadas antes de ejecutarlas en el equipo.**
