# RentaCuarto 1.0.0 — instrucciones de entrega

1. Abrir el proyecto en Android Studio y sincronizar Gradle.
2. Ejecutar `assembleDebug`, `testDebugUnitTest`, `connectedDebugAndroidTest` y `assembleRelease`.
3. Ejecutar CA01–CA10 y M01–M15 de `docs/08_GUIA_DE_PRUEBAS.md`.
4. Medir RNF01–RNF16 según `docs/16_TRAZABILIDAD_RNF.md`; registrar dispositivos, datos y resultados.
5. Resolver el hallazgo de backup en `SECURITY.md` antes de usar datos personales reales.
6. Generar APK Release y probarlo en instalación limpia solo después de pasar QA.
7. Crear tag y GitHub Release con notas y evidencias después de validar.

No entregar la aplicación como «QA aprobada» basándose únicamente en que existan archivos de tests o comandos de ejecución.

## Referencias de versión observadas

- `app/build.gradle.kts`: `versionCode=3`, `versionName=1.0.0`, `minSdk=24`, `compileSdk=37`, `targetSdk=37`.
- Room: versión 3, migraciones 1→2 y 2→3.
- Debug usa `com.rentacuarto.debug`; Release usa `com.rentacuarto`.
- El manifiesto actual declara `allowBackup=true`; corregirlo y documentar el resultado antes de afirmar backup desactivado.
