package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.GastoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface GastoDao {
    /** Actualiza los datos de un gasto o su estado de anulación lógica. */
    /** Observa los gastos de una propiedad, ordenados del más reciente al más antiguo. */
    /** Registra un gasto de propiedad y devuelve el identificador asignado. */
    @Insert suspend fun insertar(item: GastoEntity): Long
    @Update suspend fun actualizar(item: GastoEntity)
    @Query("SELECT * FROM gastos WHERE propiedad_id=:propiedadId ORDER BY fecha DESC, id DESC")
    fun listarPorPropiedad(propiedadId: Int): Flow<List<GastoEntity>>
    /** Busca un gasto por identificador y devuelve null si no existe. */
    @Query("SELECT * FROM gastos WHERE id=:id LIMIT 1")
    suspend fun buscarPorId(id: Int): GastoEntity?
    /** Cuenta los registros de gasto históricos asociados a una propiedad. */
    @Query("SELECT COUNT(*) FROM gastos WHERE propiedad_id=:propiedadId")
    suspend fun contarPorPropiedad(propiedadId: Int): Int
    /** Lista los gastos no anulados de una propiedad dentro del intervalo mensual indicado. */
    @Query("SELECT * FROM gastos WHERE propiedad_id=:propiedadId AND anulado=0 AND fecha>=:desde AND fecha<:hasta ORDER BY categoria, fecha")
    suspend fun listarVigentesMes(propiedadId: Int, desde: String, hasta: String): List<GastoEntity>
}
