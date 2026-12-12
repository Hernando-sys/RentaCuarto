package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.RentaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RentaDao {
    /** Inserta la obligación mensual de un contrato y devuelve su identificador. */
    /** Observa las rentas de un contrato ordenadas cronológicamente por periodo. */
    @Insert suspend fun insertar(item: RentaEntity): Long
    @Query("SELECT * FROM rentas WHERE contrato_id=:contratoId ORDER BY periodo, id")
    fun listarPorContrato(contratoId: Int): Flow<List<RentaEntity>>
    /** Obtiene las rentas de un contrato para efectuar cálculos dentro de una operación suspendida. */
    @Query("SELECT * FROM rentas WHERE contrato_id=:contratoId ORDER BY periodo, id")
    suspend fun listarAhora(contratoId: Int): List<RentaEntity>
    /** Busca la renta correspondiente a una combinación única de contrato y periodo. */
    @Query("SELECT * FROM rentas WHERE contrato_id=:contratoId AND periodo=:periodo LIMIT 1")
    suspend fun buscarPeriodo(contratoId: Int, periodo: String): RentaEntity?
    /** Busca una renta por identificador y devuelve null cuando no existe. */
    @Query("SELECT * FROM rentas WHERE id=:id LIMIT 1")
    suspend fun buscarPorId(id: Int): RentaEntity?
    /** Marca como anuladas las rentas cuyo vencimiento supera la fecha de fin real, conservando sus registros históricos. */
    @Query("UPDATE rentas SET anulada=1 WHERE contrato_id=:contratoId AND anulada=0 AND fecha_vencimiento>:fechaFinReal")
    suspend fun anularPosterioresAlFinReal(contratoId: Int, fechaFinReal: String): Int
}
