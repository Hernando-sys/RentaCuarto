# Contexto de dominio de RentaCuarto

Este archivo es un glosario compacto para mantener consistentes los conceptos del dominio. La especificación académica vigente es `docs/referencias/RentaCuarto_Proyecto_UML.docx`.

- **Propietario/Administrador:** único actor que opera la aplicación.
- **Propiedad:** inmueble residencial administrado.
- **Habitación:** unidad alquilable; su ocupación se calcula desde los contratos para una fecha.
- **Inquilino:** persona responsable de un contrato; no inicia sesión.
- **Contrato:** relación entre habitación e inquilino, con renta, fechas y condiciones pactadas.
- **Fin pactado:** fecha prevista; por sí sola no finaliza el contrato.
- **Fin real:** fecha confirmada de cierre del contrato.
- **Renta mensual:** obligación de un periodo `AAAA-MM`, única por contrato y periodo.
- **Cargo por servicio:** importe adicional asociado a una renta.
- **Abono:** pago recibido para el contrato; puede registrar un pagador tercero.
- **Aplicación de abono:** importe asignado a una renta; se distribuye FIFO.
- **Garantía:** importe pactado, recibido, devuelto y/o aplicado. El modelo actual conserva totales agregados, no una bitácora por cada movimiento.
- **Origen EFECTIVO:** dinero recibido. **Origen GARANTIA:** imputación interna de garantía; no es ingreso efectivo nuevo.
- **Saldo:** exigible menos abonos aplicables. Un saldo negativo representa crédito a favor.
- **Resultado económico mensual:** abonos efectivos recibidos durante el mes menos gastos del mismo mes; no equivale a utilidad contable ni rentabilidad.

## Fuentes

- `docs/referencias/RentaCuarto_Proyecto_UML.docx`: alcance académico vigente.
- `docs/05_REGLAS_DE_NEGOCIO.md`: RN01–RN18.
- `docs/06_TRAZABILIDAD_RF.md`: RF01–RF22.
- `docs/16_TRAZABILIDAD_RNF.md`: RNF01–RNF16.
