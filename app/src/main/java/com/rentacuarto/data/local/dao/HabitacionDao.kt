package com.rentacuarto.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.rentacuarto.data.local.entity.HabitacionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HabitacionDao {
    /** Inserta una habitación asociada a una propiedad y devuelve su identificador. */
    @Insert
    suspend fun insertar(habitacion: HabitacionEntity): Long

    /** Actualiza el código o la descripción de una habitación existente. */
    @Update
    suspend fun actualizar(habitacion: HabitacionEntity)

    /** Elimina físicamente una habitación cuando las reglas del repositorio permiten hacerlo. */
    @Delete
    suspend fun eliminar(habitacion: HabitacionEntity)

    /** Observa todas las habitaciones ordenadas por propiedad y código. */
    @Query("SELECT * FROM habitaciones ORDER BY propiedad_id, codigo")
    fun listar(): Flow<List<HabitacionEntity>>

    /** Observa las habitaciones pertenecientes a una propiedad, ordenadas por código. */
    @Query("SELECT * FROM habitaciones WHERE propiedad_id = :propiedadId ORDER BY codigo")
    fun listarPorPropiedad(propiedadId: Int): Flow<List<HabitacionEntity>>

    /** Observa la habitación cuyo identificador coincide con el solicitado. */
    @Query("SELECT * FROM habitaciones WHERE id = :id")
    fun listarPorId(id: Int): Flow<List<HabitacionEntity>>

    /** Busca inmediatamente una habitación por identificador y devuelve null si no existe. */
    @Query("SELECT * FROM habitaciones WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): HabitacionEntity?

    /** Busca una habitación por su código dentro de una propiedad específica. */
    @Query("SELECT * FROM habitaciones WHERE propiedad_id = :propiedadId AND codigo = :codigo LIMIT 1")
    suspend fun buscarPorCodigo(propiedadId: Int, codigo: String): HabitacionEntity?

    /** Cuenta las habitaciones registradas para una propiedad. */
    @Query("SELECT COUNT(*) FROM habitaciones WHERE propiedad_id = :propiedadId")
    suspend fun contarPorPropiedad(propiedadId: Int): Int
}
