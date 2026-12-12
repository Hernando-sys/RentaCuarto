package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.GarantiaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GarantiaDao {
    /** Actualiza los totales recibidos, devueltos, aplicados y el estado de cierre de una garantía. */
    /** Busca la garantía asociada a un contrato y devuelve null si no existe. */
    /** Guarda los importes pactados y recibidos inicialmente para la garantía de un contrato. */
    @Insert suspend fun insertar(item: GarantiaEntity): Long
    @Update suspend fun actualizar(item: GarantiaEntity)
    @Query("SELECT * FROM garantias WHERE contrato_id=:contratoId LIMIT 1")
    suspend fun buscarPorContrato(contratoId: Int): GarantiaEntity?
    /** Observa los datos agregados de garantía asociados al contrato indicado. */
    @Query("SELECT * FROM garantias WHERE contrato_id=:contratoId")
    fun observar(contratoId: Int): Flow<List<GarantiaEntity>>
}
