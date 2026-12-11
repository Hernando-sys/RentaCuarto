> **ARCHIVO HISTÓRICO — v0.9.0 Beta.** Los casos se preservan como antecedente; la guía actualizada está en `../08_GUIA_DE_PRUEBAS.md`.

# 14 · Pruebas de aceptación — v0.9.0 Beta

**Estado histórico:** casos definidos para la beta; el documento original no registraba resultados de ejecución.

| ID | Acción histórica | Resultado esperado |
|---|---|---|
| B01 | Generar dos veces renta para el mismo contrato/periodo | Una renta única |
| B02 | Renta S/500 + cargo S/30 + abonos S/200 y S/330 | Pagada, saldo cero |
| B03 | Abono parcial en varias rentas | FIFO |
| B04 | Corregir abono aplicado | Anular movimiento anterior y recalcular aplicaciones |
| B05 | Anular abono | Conservar fila y recalcular saldo |
| B06 | Registrar/editar/anular cargo | Exigible y aplicaciones actualizados |
| B07 | Garantía pactada S/500 y recibida S/300 | Totales separados |
| B08 | Liquidar más de lo recibido | Rechazo |
| B09 | Aplicar garantía a deuda | Origen GARANTIA, excluido del efectivo |
| B10 | Registrar/editar/anular gasto | Anulado excluido del resumen |
| B11 | Consultar propiedad, mes, contrato y fecha | Resultados coherentes |
| B12 | Cerrar/reabrir app | Datos persisten |
| B13 | Repetir en modo avión | Núcleo offline |
| B14 | Migrar Room v1→v2 | Tablas existentes conservadas |
| B15 | Find Usages | Conexiones revisables |

## Estado histórico

El archivo original no contiene una tabla de resultados ejecutados. Los tests y procedimientos actuales están documentados en `../08_GUIA_DE_PRUEBAS.md`; no se deben trasladar resultados no ejecutados desde esta beta.
