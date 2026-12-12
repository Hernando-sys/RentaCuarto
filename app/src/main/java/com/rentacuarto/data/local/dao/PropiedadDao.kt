package com.rentacuarto.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import com.rentacuarto.data.local.entity.PropiedadEntity
import kotlinx.coroutines.flow.Flow

/** Las consultas Flow actualizan los listados al modificarse SQLite. */
@Dao
interface PropiedadDao {
    /** Inserta una propiedad y devuelve el identificador asignado por Room. */
    @Insert
    suspend fun insertar(propiedad: PropiedadEntity): Long

    /** Actualiza los datos de una propiedad, incluido su estado activo o archivado. */
    @Update
    suspend fun actualizar(propiedad: PropiedadEntity)

    /** Observa las propiedades activas que se muestran en el listado principal. */
    @Query("SELECT * FROM propiedades WHERE activa=1 ORDER BY nombre")
    fun listar(): Flow<List<PropiedadEntity>>

    /** Observa las propiedades archivadas sin eliminar su historial relacionado. */
    @Query("SELECT * FROM propiedades WHERE activa=0 ORDER BY nombre")
    fun listarArchivadas(): Flow<List<PropiedadEntity>>

    /** Observa la propiedad que coincide con el identificador solicitado. */
    @Query("SELECT * FROM propiedades WHERE id = :id")
    fun listarPorId(id: Int): Flow<List<PropiedadEntity>>

    /** Busca inmediatamente una propiedad por identificador y devuelve null si no existe. */
    @Query("SELECT * FROM propiedades WHERE id = :id LIMIT 1")
    suspend fun buscarPorId(id: Int): PropiedadEntity?
}
