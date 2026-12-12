package com.rentacuarto.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.rentacuarto.data.local.entity.ContratoEntity
import kotlinx.coroutines.flow.Flow

/** No se elimina un contrato: es parte del historial de la habitación. */
@Dao
interface ContratoDao {
    /** Inserta un contrato nuevo y devuelve la clave primaria asignada por Room. */
    @Insert
    suspend fun insertar(contrato: ContratoEntity): Long

    /** Observa todos los contratos ordenados del más reciente al más antiguo por identificador. */
    @Query("SELECT * FROM contratos ORDER BY id DESC")
    fun listar(): Flow<List<ContratoEntity>>

    /** Observa el contrato que coincide con el identificador solicitado. */
    @Query("SELECT * FROM contratos WHERE id = :id")
    fun listarPorId(id: Int): Flow<List<ContratoEntity>>

    /** Cuenta los contratos de una habitación que todavía no tienen fecha de fin real. */
    @Query("SELECT COUNT(*) FROM contratos WHERE habitacion_id = :habitacionId AND fin_real IS NULL")
    suspend fun contarSinFinalizar(habitacionId: Int): Int

    /** Cuenta los contratos históricos vinculados a una habitación. */
    @Query("SELECT COUNT(*) FROM contratos WHERE habitacion_id = :habitacionId")
    suspend fun contarPorHabitacion(habitacionId: Int): Int

    /** Cuenta los contratos históricos vinculados a un inquilino. */
    @Query("SELECT COUNT(*) FROM contratos WHERE inquilino_id = :inquilinoId")
    suspend fun contarPorInquilino(inquilinoId: Int): Int

    // Disponible = sin contrato que esté vigente en la fecha consultada.
    @Query("""
        SELECT DISTINCT habitacion_id FROM contratos
        WHERE fecha_inicio <= :fecha
        AND (fin_real IS NULL OR fin_real > :fecha)
    """)
    /** Observa los identificadores de habitaciones ocupadas en la fecha indicada según el intervalo contractual semiabierto. */
    fun habitacionesOcupadas(fecha: String): Flow<List<Int>>

    /** Obtiene los contratos históricos de una habitación ordenados por fecha de inicio. */
    @Query("SELECT * FROM contratos WHERE habitacion_id=:habitacionId ORDER BY fecha_inicio")
    suspend fun contratosHabitacionAhora(habitacionId: Int): List<ContratoEntity>

    /** Obtiene inmediatamente todos los contratos ordenados por fecha de inicio. */
    @Query("SELECT * FROM contratos ORDER BY fecha_inicio")
    suspend fun todosAhora(): List<ContratoEntity>

    /** Busca un contrato por identificador y devuelve null cuando no existe. */
    @Query("SELECT * FROM contratos WHERE id=:id LIMIT 1")
    suspend fun buscarPorId(id: Int): ContratoEntity?

    /** Registra la fecha de fin real del contrato sin modificar su fecha de fin pactada. */
    @Query("UPDATE contratos SET fin_real=:fechaFin WHERE id=:contratoId")
    suspend fun finalizar(contratoId: Int, fechaFin: String)

    /** Observa el historial de contratos de una habitación, del más reciente al más antiguo. */
    @Query("SELECT * FROM contratos WHERE habitacion_id=:habitacionId ORDER BY fecha_inicio DESC")
    fun historialHabitacion(habitacionId: Int): Flow<List<ContratoEntity>>

    /** Observa el historial de contratos de un inquilino, del más reciente al más antiguo. */
    @Query("SELECT * FROM contratos WHERE inquilino_id=:inquilinoId ORDER BY fecha_inicio DESC")
    fun historialInquilino(inquilinoId: Int): Flow<List<ContratoEntity>>
}
