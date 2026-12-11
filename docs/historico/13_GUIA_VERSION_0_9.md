> **ARCHIVO HISTÓRICO — v0.9.0 Beta.** No usar como guía de la versión 1.0.0. Las referencias de esquema, UI y pendientes describen la beta.

# 13 · RentaCuarto v0.9.0 Beta — guía de uso y arquitectura

## Qué cambia

Esta versión conecta repositorios económicos existentes a nuevos ViewModels y pantallas, sin modificar las diez tablas ni el identificador Android de aquella beta. El número de versión histórico era `0.9.0-beta`.

## Uso histórico en emulador

1. Abrir Finanzas desde la barra inferior. En Debug se dispone de propiedades, habitaciones y contratos ficticios.
2. En Rentas y abonos, elegir contrato, indicar periodo `AAAA-MM` y generar la renta. La generación es idempotente por contrato y periodo.
3. Agregar, editar o anular un cargo.
4. Registrar abono con fecha, monto, medio y pagador opcional; se distribuye FIFO. La corrección conserva el movimiento previo anulado.
5. En Garantías, registrar recepción y liquidar después de finalizar contrato.
6. En Gastos, registrar, editar/anular y consultar resultado mensual.
7. En Informes, seleccionar propiedad, periodo, fecha de corte y contrato.

## Flujo técnico histórico

`CobrosScreen → CobrosViewModel → CobrosRepository → DAO → Room`.

`GastosScreen → GastosViewModel → GastosRepository → DAO → Room`.

`InformesScreen → ConsultasViewModel → ConsultasRepository/GastosRepository → DAO → Room`.

## Reglas y límites históricos

- Dinero como `Long` en céntimos.
- Las operaciones compuestas usan transacciones Room.
- Las rentas se generan a petición, no por programador mensual.
- Garantía pactada y recibida son conceptos distintos; el modelo de beta guarda totales agregados.
- Las consultas de deuda histórica no sustituyen un libro de auditoría temporal.
- La aplicación es local; no hay REST, Firebase, login ni sincronización.

## Estado del documento

Conservar únicamente como registro histórico de la beta. La guía vigente está en `../15_ENTREGA_FINAL_Y_VALIDACION.md` y las matrices vigentes en `../06_TRAZABILIDAD_RF.md` y `../16_TRAZABILIDAD_RNF.md`.
