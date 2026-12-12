package com.rentacuarto.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.rentacuarto.data.local.entity.InquilinoEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface InquilinoDao {
    /** Inserta los datos de un inquilino y devuelve el identificador asignado. */
    @Insert
    suspend fun insertar(inquilino: InquilinoEntity): Long

    /** Actualiza los datos personales de un inquilino existente. */
    @Update
    suspend fun actualizar(inquilino: InquilinoEntity)

    /** Elimina un inquilino únicamente cuando no tiene contratos vinculados. */
    @Delete
    suspend fun eliminar(inquilino: InquilinoEntity)

    /** Observa el catálogo de inquilinos ordenado según la consulta definida por Room. */
    @Query("SELECT * FROM inquilinos ORDER BY nombres")
    fun listar(): Flow<List<InquilinoEntity>>

    /** Observa el inquilino que coincide con el identificador solicitado. */
    @Query("SELECT * FROM inquilinos WHERE id = :id")
    fun listarPorId(id: Int): Flow<List<InquilinoEntity>>

    /** Busca inmediatamente un inquilino por identificador y devuelve null cuando no existe. */
    @Query("SELECT * FROM inquilinos WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): InquilinoEntity?

    /** Busca el inquilino asociado al DNI indicado para validar su unicidad. */
    @Query("SELECT * FROM inquilinos WHERE dni = :dni LIMIT 1")
    suspend fun buscarPorDni(dni: String): InquilinoEntity?
}
