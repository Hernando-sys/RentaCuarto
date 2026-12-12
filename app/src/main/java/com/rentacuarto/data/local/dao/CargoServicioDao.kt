package com.rentacuarto.data.local.dao

import androidx.room.*
import com.rentacuarto.data.local.entity.CargoServicioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CargoServicioDao {
    /** Actualiza los datos o el estado de anulación lógica de un cargo existente. */
    /** Guarda un cargo de servicio asociado a una renta y devuelve su identificador. */
    /** Observa los cargos registrados para una renta, incluidos los anulados. */
    @Insert suspend fun insertar(item: CargoServicioEntity): Long
    @Update suspend fun actualizar(item: CargoServicioEntity)
    @Query("SELECT * FROM cargos_servicio WHERE renta_id=:rentaId ORDER BY id")
    fun listarPorRenta(rentaId: Int): Flow<List<CargoServicioEntity>>
    /** Obtiene todos los cargos de las rentas de un contrato para calcular sus importes exigibles. */
    @Query("SELECT * FROM cargos_servicio WHERE renta_id IN (SELECT id FROM rentas WHERE contrato_id=:contratoId) ORDER BY id")
    suspend fun listarPorContratoAhora(contratoId: Int): List<CargoServicioEntity>
    /** Busca un cargo por identificador y devuelve null cuando no existe. */
    @Query("SELECT * FROM cargos_servicio WHERE id=:id LIMIT 1")
    suspend fun buscarPorId(id: Int): CargoServicioEntity?
}
