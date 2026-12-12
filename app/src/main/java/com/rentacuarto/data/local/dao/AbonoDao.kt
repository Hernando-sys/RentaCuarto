package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.AbonoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AbonoDao {
    /** Guarda un movimiento de cobro, devolución o aplicación interna y devuelve su identificador. */
    @Insert suspend fun insertar(item: AbonoEntity): Long
    @Update suspend fun actualizar(item: AbonoEntity)
    @Query("SELECT * FROM abonos WHERE contrato_id=:contratoId ORDER BY fecha, id")
    fun listarPorContrato(contratoId: Int): Flow<List<AbonoEntity>>
    /** Obtiene los cobros efectivos y aplicaciones de garantía vigentes para recalcular el saldo del contrato. */
    @Query("SELECT * FROM abonos WHERE contrato_id=:contratoId AND anulado=0 AND origen IN ('EFECTIVO','GARANTIA') ORDER BY fecha, id")
    suspend fun vigentesPorContrato(contratoId: Int): List<AbonoEntity>
    /** Obtiene las devoluciones vigentes de un contrato para descontarlas de los importes disponibles. */
    @Query("SELECT * FROM abonos WHERE contrato_id=:contratoId AND anulado=0 AND origen='DEVOLUCION' ORDER BY fecha, id")
    suspend fun devolucionesPorContrato(contratoId: Int): List<AbonoEntity>
    /** Obtiene las devoluciones vigentes vinculadas a un abono original. */
    @Query("SELECT * FROM abonos WHERE abono_referencia_id=:abonoId AND anulado=0 AND origen='DEVOLUCION' ORDER BY fecha, id")
    suspend fun devolucionesPorAbono(abonoId: Int): List<AbonoEntity>
    /** Busca un movimiento por su identificador y devuelve null cuando no existe. */
    @Query("SELECT * FROM abonos WHERE id=:id LIMIT 1")
    suspend fun buscarPorId(id: Int): AbonoEntity?
    /** Lista los cobros efectivos no anulados de una propiedad dentro del intervalo mensual indicado. */
    @Query("SELECT a.* FROM abonos a JOIN contratos c ON c.id=a.contrato_id JOIN habitaciones h ON h.id=c.habitacion_id WHERE h.propiedad_id=:propiedadId AND a.fecha>=:desde AND a.fecha<:hasta AND a.origen='EFECTIVO' AND a.anulado=0 ORDER BY a.fecha,a.id")
    suspend fun listarEfectivosPropiedadMes(propiedadId: Int, desde: String, hasta: String): List<AbonoEntity>

    /** Suma los cobros efectivos no anulados de una propiedad en el intervalo mensual indicado. */
    @Query("SELECT COALESCE(SUM(a.monto_cent),0) FROM abonos a JOIN contratos c ON c.id=a.contrato_id JOIN habitaciones h ON h.id=c.habitacion_id WHERE h.propiedad_id=:propiedadId AND a.fecha >= :desde AND a.fecha < :hasta AND a.origen='EFECTIVO' AND a.anulado=0")
    suspend fun efectivoPropiedadMes(propiedadId: Int, desde: String, hasta: String): Long

    /** Lista cobros, aplicaciones de garantía y devoluciones de una propiedad dentro del periodo indicado. */
    @Query("SELECT a.* FROM abonos a JOIN contratos c ON c.id=a.contrato_id JOIN habitaciones h ON h.id=c.habitacion_id WHERE h.propiedad_id=:propiedadId AND a.fecha>=:desde AND a.fecha<:hasta AND a.anulado=0 AND a.origen IN ('EFECTIVO','GARANTIA','DEVOLUCION') ORDER BY a.fecha,a.id")
    suspend fun listarMovimientosPropiedadMes(propiedadId: Int, desde: String, hasta: String): List<AbonoEntity>
}
