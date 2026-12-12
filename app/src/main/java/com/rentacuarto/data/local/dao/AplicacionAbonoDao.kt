package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.AplicacionAbonoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface AplicacionAbonoDao {
    /** Elimina las aplicaciones calculadas de los abonos de un contrato para reconstruir su distribución FIFO dentro de una transacción. */
    /** Registra la parte de un abono aplicada a una renta y devuelve el identificador de la aplicación. */
    @Insert suspend fun insertar(item: AplicacionAbonoEntity): Long
    @Query("DELETE FROM aplicaciones_abono WHERE abono_id IN (SELECT id FROM abonos WHERE contrato_id=:contratoId)")
    suspend fun limpiarContrato(contratoId: Int)
    /** Observa las aplicaciones que cubren una renta específica, ordenadas por identificador. */
    @Query("SELECT * FROM aplicaciones_abono WHERE renta_id=:rentaId ORDER BY id")
    fun listarPorRenta(rentaId: Int): Flow<List<AplicacionAbonoEntity>>
    /** Observa todas las aplicaciones asociadas a los abonos de un contrato. */
    @Query("SELECT * FROM aplicaciones_abono WHERE abono_id IN (SELECT id FROM abonos WHERE contrato_id=:contratoId)")
    fun observarContrato(contratoId: Int): Flow<List<AplicacionAbonoEntity>>
    /** Obtiene inmediatamente las aplicaciones asociadas a los abonos de un contrato. */
    @Query("SELECT * FROM aplicaciones_abono WHERE abono_id IN (SELECT id FROM abonos WHERE contrato_id=:contratoId)")
    suspend fun listarContratoAhora(contratoId: Int): List<AplicacionAbonoEntity>
}
