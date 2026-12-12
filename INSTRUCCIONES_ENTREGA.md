# RentaCuarto — instrucciones de entrega (app 1.1.0 / paquete documental 1.2.0)

Este ZIP contiene una copia fuente consolidada para el cierre académico. Proyecto del Grupo 6. Antes de evaluarla como entrega validada:

1. Abrir el proyecto en Android Studio y sincronizar Gradle con el JDK/SDK compatible.
2. Ejecutar `assembleDebug`, `testDebugUnitTest`, `connectedDebugAndroidTest` y `assembleRelease`.
3. Ejecutar CA01–CA10, M01–M15 y R01–R09 de `docs/08_GUIA_DE_PRUEBAS.md`.
4. Ejecutar KSP y versionar los snapshots JSON de Room generados en `app/schemas/`.
5. Probar migración Room v1→v4, incluyendo abonos y aplicaciones preexistentes, en un dispositivo/emulador.
6. Medir RNF01–RNF16 según `docs/16_TRAZABILIDAD_RNF.md`; registrar API, dispositivos, datos, método, resultados y evidencias.
7. Revisar la política de backup en `SECURITY.md` y probarla en API 24 y Android 12+; recordar que no habrá restauración automática de los datos locales.
8. Generar e instalar APK Release, revisar ausencia de datos demo/secrets y crear tag/Release solo después de QA.

No presentar el proyecto como «QA aprobado» basándose únicamente en que existan archivos de tests o comandos de ejecución. El estado del paquete fuente de referencia está documentado en `docs/17_AUDITORIA_INTEGRAL.md`; el cierre actual y las validaciones de esta copia se registran en `docs/18_AUDITORIA_CIERRE_1.2.0.md`.

## Referencias de versión

- `app/build.gradle.kts`: `versionCode=4`, `versionName=1.1.0`, `minSdk=24`, `compileSdk=37`, `targetSdk=37`.
- Room: versión de esquema 4; migraciones 1→2, 2→3 y 3→4.
- Debug usa `com.rentacuarto.debug`; Release usa `com.rentacuarto`.
- El ZIP fuente no incluye `.git`; la referencia de origen se contrastó con GitHub: `main` en `16beb980d9a2ad025af53cbeee97cebb5b21b531`, árbol `33d1c90cc7db1adb95ca031a37746f6df4ef3739`. Esta copia derivada no tiene commit propio y los cambios no se han publicado en GitHub.
