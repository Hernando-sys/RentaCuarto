# 04 · Modelo de datos Room / SQLite

**Fuente del modelo conceptual:** capítulo 6 del UML académico. **Implementación inspeccionada:** diez entidades, diez DAO, Room versión 3.

![Modelo ER propuesto](diagramas/17-modelo-entidad-relacion.png)

## Entidades y relaciones

| Entidad / tabla | Contenido | Relación principal |
|---|---|---|
| `PropiedadEntity` / `propiedades` | Nombre, dirección, tipo, notas y `activa` | 1 propiedad → N habitaciones y gastos |
| `HabitacionEntity` / `habitaciones` | Código y descripción | N habitaciones → 1 propiedad |
| `InquilinoEntity` / `inquilinos` | DNI, nombre y teléfono | 1 inquilino → N contratos históricos |
| `ContratoEntity` / `contratos` | Habitación, inquilino, fechas, renta, garantía y adelantos pactados | 1 contrato → N rentas/abonos; 0..1 garantía |
| `RentaEntity` / `rentas` | Periodo, vencimiento y renta base congelada | Única por `(contrato_id, periodo)` |
| `CargoServicioEntity` / `cargos_servicio` | Tipo, descripción, importe y anulación | N cargos → 1 renta |
| `AbonoEntity` / `abonos` | Fecha, medio, origen, importe, pagador y anulación | N abonos → 1 contrato; puede referenciar garantía |
| `AplicacionAbonoEntity` / `aplicaciones_abono` | Abono, renta e importe aplicado | N aplicaciones relacionan abonos y rentas |
| `GarantiaEntity` / `garantias` | Pactado, recibido, devuelto, aplicado y cerrado | Única por contrato |
| `GastoEntity` / `gastos` | Propiedad, categoría, fecha, importe y anulación | N gastos → 1 propiedad |

## Invariantes de datos

1. La ocupación se calcula con contratos que abarcan la fecha consultada; no existe una columna persistida `ocupada` en habitación.
2. Fechas como `TEXT` ISO `AAAA-MM-DD`; periodos `AAAA-MM`.
3. Importes como `INTEGER`/`Long` en céntimos. Ejemplo: S/ 530,00 se persiste como `53000`.
4. Registrar una garantía pactada no implica recepción: `recibidoCent = 0` en el alta.
5. `Abono.origen = EFECTIVO` representa dinero recibido; `GARANTIA` representa aplicación interna.
6. Las anulaciones de abonos, cargos y gastos son lógicas; la fila no se elimina físicamente.
7. `AplicacionAbonoEntity` tiene clave artificial y restricción única por `(abono_id, renta_id)`.
8. Las claves foráneas usan políticas restrictivas para proteger el historial.
9. Una renta por `(contrato_id, periodo)` está protegida por índice único.

## Migraciones

| Versión | Cambio |
|---|---|
| Room v1 | Propiedades, habitaciones, inquilinos y contratos. |
| Room v2 | Se incorporan seis tablas económicas, índices y claves foráneas; garantías de contratos previos se inicializan como pactadas y recibidas en cero. |
| Room v3 | Se agrega `propiedades.activa` para archivar/reactivar sin borrar relaciones. |

La clase `RentaCuartoDatabase.kt` registra `MIGRACION_1_2` y `MIGRACION_2_3`. No se observó `fallbackToDestructiveMigration()`.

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
```

## Brechas de mantenimiento

- La anotación `@Database` establece actualmente `exportSchema = false`. Habilitar exportación y versionar los esquemas JSON antes de depender de `MigrationTestHelper`.
- La prueba instrumentada v1→v3 existe en el repositorio, pero no hay resultado de ejecución acreditado.
- `GarantiaEntity` guarda totales agregados. El UML no exige un libro auxiliar detallado, pero si la evaluación requiere auditoría por evento, será una ampliación de alcance.
- Cargos y gastos se editan sobre el registro actual; no se conserva una versión anterior del contenido. Debe decidirse si esa limitación cumple el alcance académico o si se necesita historial de cambios.
- Un cambio de `applicationId`, nombre de base o variante instalada no transfiere automáticamente datos entre instalaciones.
