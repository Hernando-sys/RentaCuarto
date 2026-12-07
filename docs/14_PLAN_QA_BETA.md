> **Documento histórico de v0.9 Beta.** La entrega vigente es la 1.0.0: [guía final](15_ENTREGA_FINAL_Y_VALIDACION.md).

# 14 · Pruebas de aceptación — v0.9.0 Beta

**Estado:** casos definidos e incluidos como pruebas Kotlin/Android; ejecutar en Android Studio y registrar la evidencia de la beta. El `BUILD SUCCESSFUL` de v0.4.0 no valida automáticamente estos archivos nuevos.

| ID | Acción desde la app / prueba | Resultado esperado |
|---|---|---|
| B01 | Generar dos veces renta de un contrato en un periodo | Una renta, mismo identificador |
| B02 | Renta S/500 + cargo S/30 + abono S/200 + S/330 | Pagada y saldo cero |
| B03 | Crear dos rentas, abonar parcialmente | Se aplica primero a la renta antigua |
| B04 | Corregir abono anterior | Movimiento viejo anulado, nuevo vigente, aplicaciones recalculadas |
| B05 | Anular abono | Registro histórico conservado, saldo recalculado |
| B06 | Registrar / editar / anular cargo | Obligación y aplicaciones reflejan el cargo vigente |
| B07 | Pacto S/500, recibir S/300 | Recibido S/300, pactado S/500; sin ingreso por renta |
| B08 | Liquidar garantía con devolución + aplicación > recibido | Rechazado |
| B09 | Liquidar tras fin real, aplicar garantía hasta deuda | Abono origen GARANTIA, excluido del efectivo mensual |
| B10 | Registrar, editar y anular gasto | Historial preservado, cálculo del mes excluye anulado |
| B11 | Consultar propiedad, mes, contrato y fecha | Ocupación, deuda, estado de cuenta y resultado coherentes |
| B12 | Cerrar y reabrir app tras registrar rentas/pagos/gastos | Los datos persisten en Room |
| B13 | Ejecutar B01–B12 en modo avión | Funciona sin red |
| B14 | Prueba instrumentada de migración v1→v2 | Conserva tablas y contrato; crea garantía pactada con recibido=0 |
| B15 | Revisar Find Usages de métodos económicos | Conexión UI→ViewModel→Repository comprobable |

## Comandos de verificación en Windows

```powershell
.\gradlew.bat --stop
.\gradlew.bat assembleDebug
.\gradlew.bat testDebugUnitTest
.\gradlew.bat connectedDebugAndroidTest
```

Las pruebas instrumentadas necesitan un emulador o teléfono (`adb devices` debe mostrar `device`). La primera sincronización requiere internet para dependencias. Usar datos inventados y guardar salida de consola, captura y API utilizada.

| Fecha | Caso | API/Dispositivo | Responsable | Resultado | Evidencia |
|---|---|---|---|---|---|
| Por completar | B01–B15 | — | — | Pendiente de ejecutar en beta | — |

## Restricciones no resueltas

No se afirma validación de interfaz accesible a 48 dp en todos los equipos, rendimiento p95, extracción de respaldos, seguridad de datos reales ni auditoría temporal financiera completa. Todo debe cerrarse y documentarse antes de v1.0.
