# 04 · Modelo de datos Room / SQLite

**Fuente del modelo conceptual:** capítulo 6 del UML académico. **Implementación en el paquete corregido:** diez entidades, diez DAO, Room versión 4.

![Modelo ER físico de Room v4](diagramas/17-modelo-entidad-relacion.png)

El diagrama físico y el modelo de clases persistentes se regeneran desde las fuentes DOT en `diagramas/src/`; el UML conceptual original permanece sin modificar.

## Entidades y relaciones

| Entidad / tabla | Contenido | Relación principal |
|---|---|---|
| `PropiedadEntity` / `propiedades` | Nombre, dirección, tipo, notas y `activa` | 1 propiedad → N habitaciones y gastos |
| `HabitacionEntity` / `habitaciones` | Código y descripción | N habitaciones → 1 propiedad |
| `InquilinoEntity` / `inquilinos` | DNI, nombre y teléfono | 1 inquilino → N contratos históricos |
| `ContratoEntity` / `contratos` | Habitación, inquilino, fechas, renta, garantía y adelantos pactados | 1 contrato → N rentas/abonos; 0..1 garantía |
| `RentaEntity` / `rentas` | Periodo, vencimiento, renta base congelada y `anulada` | Única por `(contrato_id, periodo)`; las rentas posteriores al fin real se conservan anuladas |
| `CargoServicioEntity` / `cargos_servicio` | Tipo, descripción, importe y anulación | N cargos → 1 renta |
| `AbonoEntity` / `abonos` | Fecha, medio, origen, importe, pagador, anulación y `abono_referencia_id` | N abonos → 1 contrato; una devolución referencia el abono efectivo original; una aplicación de garantía puede referenciar garantía |
| `AplicacionAbonoEntity` / `aplicaciones_abono` | Abono, renta e importe aplicado | N aplicaciones relacionan abonos y rentas |
| `GarantiaEntity` / `garantias` | Pactado, recibido, devuelto, aplicado y cerrado | Única por contrato |
| `GastoEntity` / `gastos` | Propiedad, categoría, fecha, importe y anulación | N gastos → 1 propiedad |

## Invariantes de datos

1. La ocupación se calcula con contratos que abarcan la fecha consultada; no existe una columna persistida `ocupada` en habitación.
2. Fechas como `TEXT` ISO `AAAA-MM-DD`; periodos `AAAA-MM`.
3. Importes como `INTEGER`/`Long` en céntimos. Ejemplo: S/ 530,00 se persiste como `53000`.
4. Registrar una garantía pactada no implica recepción: `recibidoCent = 0` en el alta.
5. `Abono.origen = EFECTIVO` representa dinero recibido; `GARANTIA` representa aplicación interna; `DEVOLUCION` registra una salida de dinero vinculada por `abono_referencia_id` al abono original. Los tres movimientos conservan importes positivos y se interpretan por el origen.
6. Las anulaciones de abonos, cargos, gastos y rentas son lógicas; la fila no se elimina físicamente.
7. `AplicacionAbonoEntity` tiene clave artificial y restricción única por `(abono_id, renta_id)`.
8. Las claves foráneas usan políticas restrictivas para proteger el historial.
9. Una renta por `(contrato_id, periodo)` está protegida por índice único.

## Migraciones

| Versión | Cambio |
|---|---|
| Room v1 | Propiedades, habitaciones, inquilinos y contratos. |
| Room v2 | Se incorporan seis tablas económicas, índices y claves foráneas; garantías de contratos previos se inicializan como pactadas y recibidas en cero. |
| Room v3 | Se agrega `propiedades.activa` para archivar/reactivar sin borrar relaciones. |
| Room v4 | Se agrega `rentas.anulada` con valor inicial `0`; se amplía `abonos` con `abono_referencia_id` y FK autoreferenciada para devoluciones; se reconstruye también `aplicaciones_abono` para preservar su FK e índices durante la migración. |

La clase `RentaCuartoDatabase.kt` registra `MIGRACION_1_2`, `MIGRACION_2_3` y `MIGRACION_3_4`. No se utiliza `fallbackToDestructiveMigration()`. `exportSchema=true` y KSP está configurado para exportar snapshots en `app/schemas`; el snapshot de Room v4 está versionado en `app/schemas/com.rentacuarto.data.local.RentaCuartoDatabase/4.json`. No están versionados snapshots de las versiones 1, 2 y 3.

## Diagrama simplificado

```mermaid
erDiagram
    PROPIEDADES ||--o{ HABITACIONES : contiene
    PROPIEDADES ||--o{ GASTOS : registra
    HABITACIONES ||--o{ CONTRATOS : historial
    INQUILINOS ||--o{ CONTRATOS : responsable
    CONTRATOS ||--o{ RENTAS : genera
    CONTRATOS ||--o{ ABONOS : recibe
    CONTRATOS ||--o| GARANTIAS : pacta
    RENTAS ||--o{ CARGOS_SERVICIO : incluye
    RENTAS ||--o{ APLICACIONES_ABONO : recibe
    ABONOS ||--o{ APLICACIONES_ABONO : distribuye
    ABONOS ||--o{ ABONOS : devolución_de
```

## Brechas de mantenimiento

- `exportSchema` está habilitado y KSP está configurado. El snapshot Room v4 se encuentra en el repositorio; el historial de snapshots v1–v3 está incompleto. La compilación actual de KSP y la correspondencia regenerada del snapshot quedan pendientes hasta ejecutar Gradle en un entorno Android.
- La prueba instrumentada v1→v4 verifica que la migración de estructura se registra y conserva el núcleo de datos; no se ha ejecutado en emulador en este entorno. Además, se simuló con SQLite la reconstrucción 3→4 con cobros y aplicaciones preexistentes; la simulación pasó, pero no reemplaza la prueba Room.
- `GarantiaEntity` guarda totales agregados. El código bloquea correcciones de cargos después de liquidar una garantía; la bitácora por evento de cada recepción/devolución no está modelada por el UML vigente y queda como ampliación solo si se solicita.
- Cargos y gastos se editan sobre el registro actual; no se conserva una versión anterior del contenido. Los informes históricos por fecha pueden filtrar movimientos, pero no reconstruyen importes previos a una edición retroactiva.
- Un cambio de `applicationId`, nombre de base o variante instalada no transfiere automáticamente datos entre instalaciones.
