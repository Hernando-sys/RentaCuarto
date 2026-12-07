# 15 · Entrega académica v1.0.0 — instalación y validación

**Estado:** código fuente de entrega final preparado, pendiente de ejecutar `assembleDebug`, tests unitarios y tests instrumentados en Android Studio antes de presentarlo. Este archivo no inventa resultados de QA.

## Tecnologías del curso

- Android Studio + Kotlin, Jetpack Compose, ViewModel, Navigation Compose.
- Room/SQLite con DAO, entidades y SQL; sin API remota, Firebase, frameworks de gráficos ni servicios que no se utilicen en la asignatura.
- Interfaces y validaciones en español. Monetarios como `Long` en céntimos y fechas `AAAA-MM-DD`.
- Módulo único `app`, organización `ui/`, `navigation/`, `data/`, `util/`.

## Procedimiento obligatorio de validación (Windows)

1. Abrir la carpeta que contiene `settings.gradle.kts`.
2. Configurar Gradle JDK adecuado para la cadena de Android Studio, instalar SDK API 37 y sincronizar.
3. En el terminal del proyecto: 

```powershell
.\gradlew.bat clean assembleDebug
.\gradlew.bat testDebugUnitTest
```

4. Iniciar el emulador (Android API 24 o superior), confirmar `adb devices` con estado `device` y ejecutar:

```powershell
.\gradlew.bat connectedDebugAndroidTest
```

5. Instalar el APK debug, ejecutar los casos manuales de la tabla, cerrar y reabrir la app, repetir en modo avión.
6. Guardar captura/salida con fecha y modelo/API. **No publicar ni entregar como aprobado si falla alguna prueba**.

## Pruebas automáticas incluidas

- `CalculosCobrosTest`, `CalculosEconomicosAdicionalTest`: reparto FIFO, abonos parciales/excedentes, vencimientos, saldos y límites.
- `DineroUtilsTest`, `ReglasContratoTest`, `PeriodosUtilsTest`: céntimos, fechas válidas, evolución de seis meses.
- `RentaCuartoDatabaseTest`, `EconomiaRegresionTest`, `ValidacionesNegocioTest`, `PropiedadesArchivoTest`: contratos, claves, cobros, garantías, archivo de propiedades y gastos en Room.
- `MigracionV1aV3Test`: archivo SQLite v1 con registros, migrado con `MIGRACION_1_2` y `MIGRACION_2_3`, sin pérdida del contrato.
- `InterfazBasicaTest`: arranque Compose y menú Finanzas.

## Guion de pruebas manuales (no reemplazadas por tests de métodos)

| ID | Acción | Resultado esperado |
|---|---|---|
| M01 | Crear una propiedad, dos habitaciones y reiniciar | Datos persistentes |
| M02 | Registrar el código de habitación repetido | Error visible, sin duplicidad |
| M03 | Registrar inquilino, buscar por teléfono, editarlo | Datos actualizados |
| M04 | Registrar contrato y repetir en habitación ocupada | Segundo registro rechazado |
| M05 | Finalizar contrato con deuda y garantía recibida | Advertencia, historial conservado |
| M06 | Archivar una propiedad con habitaciones, luego reactivar | Historia conservada, reaparece en Activas |
| M07 | Generar renta dos veces | Una renta por contrato y periodo |
| M08 | Registrar abonos parciales, corregir y anular | Saldos recalculados y movimientos trazables |
| M09 | Registrar cargo extra, editarlo y anularlo | Exigible recalculado |
| M10 | Recibir y liquidar garantía | No supera el recibido, no se cuenta como nuevo efectivo |
| M11 | Registrar y anular gasto, consultar resumen | Anulado excluido del resultado mensual |
| M12 | Informe de ocupación y deuda por fecha, seis meses, compartir | Resultados visibles, aplicación para compartir texto |
| M13 | Reiniciar app y repetir flujo en modo avión | Sin pérdida de datos ni conexión requerida |
| M14 | Probar en API 24 y otra versión | Sin cierres inesperados |

## Limitaciones honestas

- El modelo de 10 tablas del UML guarda **totales** recibidos/devueltos de garantía; no tiene un libro auxiliar de cada movimiento con fecha/medio. No se presenta como auditoría financiera completa.
- Los informes históricos se derivan de los datos actuales y de sus fechas; una corrección retroactiva de cargos no reconstruye todas las versiones pasadas.
- No existe sincronización/nube ni inicio de sesión; es una app local para el propietario. Android backup está desactivado para evitar respaldos automáticos de datos de inquilinos.
- Para instalar sobre la **misma aplicación y el mismo archivo de BD**, Room v1→v2→v3 preserva datos. Cambiar `applicationId`, nombre de base o instalar variantes `debug`/`release` separadas **no transfiere datos automáticamente**.
- Se requiere revisar rendimiento/ergonomía con datos reales, pero únicamente se deben usar datos ficticios en capturas públicas.

## Registro para completar con el grupo

| Fecha | Android API/dispositivo | `assembleDebug` | `testDebugUnitTest` | `connectedDebugAndroidTest` | M01–M14 | Responsable |
|---|---|---|---|---|---|---|
| Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Pendiente | Equipo |
