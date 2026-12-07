> **Documento histórico de v0.9 Beta.** La entrega vigente es la 1.0.0: [guía final](15_ENTREGA_FINAL_Y_VALIDACION.md).

# 13 · RentaCuarto v0.9.0 Beta — guía de uso y arquitectura

## Qué cambia

Esta versión conecta los repositorios económicos existentes a nuevos ViewModels y pantallas, sin modificar las diez tablas ni el identificador Android `com.rentacuarto`. El número de versión es `0.9.0-beta`; `versionCode=2`.

## Uso en el emulador

1. Abrir **Finanzas** desde la barra inferior. En Debug se dispone de propiedades, habitaciones y contratos ficticios, salvo que la base ya contuviera propiedades.
2. En **Rentas y abonos**, elegir contrato. Escribir el periodo `AAAA-MM` (por ejemplo 2026-11) y generar la renta. La generación es idempotente para ese contrato y periodo.
3. Para un cargo adicional, elegir la renta, tipo, descripción y monto. Se puede editar y anular.
4. Para abonar, ingresar fecha `AAAA-MM-DD`, monto en soles, medio y pagador opcional. El pago se distribuye a rentas antiguas. Cada abono efectivo permite corregir o anular, conservando su historial.
5. En **Garantías**, elegir contrato, registrar recepción (hasta lo pactado), finalizar contrato desde Contratos y después liquidar con devolución y/o aplicación a deuda. La suma no puede superar lo recibido; una aplicación no cuenta como un nuevo ingreso efectivo.
6. En **Gastos**, elegir propiedad, registrar fecha, categoría, descripción y monto. Probar edición y anulación; consultar resultado de un periodo.
7. En **Informes**, seleccionar propiedad, periodo, fecha de corte y contrato. Consultar ocupación, cobros efectivos, gastos, deuda vencida y estado de cuenta. Los historiales opcionales se filtran por habitación o inquilino.

## Flujo técnico

`CobrosScreen → CobrosViewModel → CobrosRepository → RentaDao / AbonoDao / CargoServicioDao / AplicacionAbonoDao / GarantiaDao → Room`.

`GastosScreen → GastosViewModel → GastosRepository → GastoDao / AbonoDao → Room`.

`InformesScreen → ConsultasViewModel → ConsultasRepository / GastosRepository → DAO → Room`.

`FabricaViewModels` en `AppNavigation.kt` crea y comparte los repositorios asociados a la misma instancia de `RentaCuartoDatabase`.

## Reglas importantes

- La base usa `Long` en **céntimos**, pero los formularios reciben montos en soles y los convierten mediante `DineroUtils`.
- Las operaciones económicas compuestas utilizan `withTransaction` y se recalculan las aplicaciones de abono cuando corresponde.
- Las rentas se generan **a petición**; no existe programador mensual automático.
- Un saldo a favor puede aparecer cuando un pago supera la deuda generada, sin aplicación ficticia.
- La garantía pactada no es garantía recibida. El modelo actual guarda totales agregados, no cada movimiento de garantía con su fecha y medio.
- Las consultas de deuda histórica parten de rentas generadas y cargos actuales; no sustituyen un libro de auditoría temporal completo.
- La aplicación es **offline/local**, con datos de ejemplo solo en Debug; no hay REST, Firebase, login ni sincronización.

## Compatibilidad y riesgos

La base Room sigue en `version=2` y usa `rentacuarto.db`. Se conserva `applicationId`, por lo que al actualizar una instalación del mismo variant y nombre de base se mantiene el almacenamiento local. No desinstales ni borres datos antes de respaldarlos. No se debe confundir la migración interna Room v1→v2 con migrar datos entre `com.rentacuarto.expo` y `com.rentacuarto`.

Si el repositorio Git contiene aún `gradle/gradle-daemon-jvm.properties`, puede forzar Java 25 en otras máquinas. Revisar la configuración JDK/AGP y eliminar ese archivo versionado solo si el equipo acuerda retirar el pin de toolchain; el ZIP no incluye ese pin.

## Pendientes explícitos de v1.0

Auditoría detallada de garantía, exportación y compartición, comparativos gráficos, filtros avanzados, historial contractual de fecha configurable y pruebas en varios niveles de API. La beta no debe presentarse como una versión de producción validada hasta completar el plan QA.
