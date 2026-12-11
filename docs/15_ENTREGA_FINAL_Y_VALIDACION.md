# 15 · Entrega académica v1.0.0 — instalación y validación

**Estado:** código fuente preparado; compilación y QA Android no acreditadas en el corte de esta documentación. No se publicará como versión validada hasta cerrar los procedimientos siguientes.

## Tecnologías y alcance

- Kotlin, Jetpack Compose, Material 3, Navigation Compose y ViewModel.
- Room/SQLite con diez entidades y diez DAO.
- Sin API remota, Firebase, login ni sincronización en el alcance actual.
- Módulo único `app`, estructura `ui/`, `navigation/`, `data/`, `util/`.
- Importes `Long` en céntimos y fechas ISO.

## Validación en Windows

1. Abrir la carpeta con `settings.gradle.kts`.
2. Configurar JDK/SDK conforme al wrapper y AGP; instalar API 37 para compilar y API 24 para compatibilidad.
3. Sincronizar Gradle.
4. Ejecutar:

```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat testDebugUnitTest
```

5. Iniciar emulador o conectar dispositivo; verificar `adb devices`.
6. Ejecutar:

```powershell
.\gradlew.bat connectedDebugAndroidTest
.\gradlew.bat assembleRelease
```

7. Instalar cada artefacto que corresponda, recorrer M01–M15, reiniciar, probar modo avión y capturar resultados.
8. Ejecutar los criterios RNF02/RNF03 y documentar dispositivo/dataset/mediciones.
9. No marcar como aprobada la entrega si falla una prueba crítica o si falta la evidencia.

## Pruebas incluidas en el repositorio

Unitarias: `CalculosCobrosTest`, `CalculosEconomicosAdicionalTest`, `DineroUtilsTest`, `PeriodosUtilsTest`, `ReglasContratoTest`.

Instrumentadas: `EconomiaRegresionTest`, `InterfazBasicaTest`, `MigracionV1aV3Test`, `PropiedadesArchivoTest`, `RentaCuartoDatabaseTest`, `ValidacionesNegocioTest`.

La lista de archivos no implica ejecución ni porcentaje de cobertura.

## Casos manuales

Ver `docs/08_GUIA_DE_PRUEBAS.md`, M01–M15. El registro debe incluir API, dispositivo, commit, datos ficticios, resultado observado, evidencia y responsable.

## Limitaciones conocidas que deben declararse

- El modelo de garantía guarda totales pactados/recibidos/devueltos/aplicados; no una bitácora individual con fecha/medio por movimiento.
- Los informes históricos se construyen con datos actuales y fechas de movimientos; la edición retroactiva no reconstruye todas las versiones pasadas.
- Los cargos y gastos se editan sobre el registro actual; no hay historial completo de versiones.
- La generación de rentas es manual/bajo demanda.
- La alerta visible encontrada se centra en contratos próximos al fin pactado; la alerta de obligaciones vencidas debe cerrarse para RF17.
- La compartición visible encontrada es de estado de cuenta; falta acreditar constancia individual de abono para RF19.
- Las barras de evolución de seis meses no acreditan por sí solas RF22 completo.
- No hay backend, nube ni autenticación multiusuario.

## Seguridad: estado real

El `AndroidManifest.xml` inspeccionado declara `android:allowBackup="true"`. Los archivos de reglas de extracción deben revisarse; por tanto, **no es correcto afirmar que el backup está desactivado**. Resolver PBT02 y validar el comportamiento de Auto Backup antes de usar datos reales o publicar el APK.

## Publicación

Solo después de QA:

1. Generar APK Release y probar instalación limpia.
2. Verificar que no incluya datos ficticios ni secretos.
3. Crear tag versionado y GitHub Release con notas/evidencia.
4. Adjuntar APK únicamente después de verificarlo.
5. Actualizar README, CHANGELOG, trazabilidad y acta QA.

## Registro de validación

| Fecha | Commit | API/dispositivo | assembleDebug | unit tests | instrumented tests | Release | M01–M15 | RNF | Responsable/evidencia |
|---|---|---|---|---|---|---|---|---|---|
| Pendiente | — | — | No ejecutado | No ejecutado | No ejecutado | No acreditado | Pendiente | Pendiente | — |
