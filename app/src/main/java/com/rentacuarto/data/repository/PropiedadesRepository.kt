package com.rentacuarto.data.repository

import androidx.room.withTransaction
import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.HabitacionEntity
import com.rentacuarto.data.local.entity.PropiedadEntity
import kotlinx.coroutines.flow.Flow

/** Un solo repositorio para las propiedades y sus habitaciones. */
class PropiedadesRepository(private val database: RentaCuartoDatabase) {
    private val propiedadDao = database.propiedadDao()
    private val habitacionDao = database.habitacionDao()
    private val contratoDao = database.contratoDao()

    /** Expone el flujo de propiedades activas para el catálogo principal. */
    fun listarPropiedades(): Flow<List<PropiedadEntity>> = propiedadDao.listar()
    /** Expone el flujo de propiedades archivadas que pueden reactivarse. */
    fun listarArchivadas(): Flow<List<PropiedadEntity>> = propiedadDao.listarArchivadas()
    /** Expone el flujo de una propiedad por su identificador. */
    fun listarPropiedadPorId(id: Int): Flow<List<PropiedadEntity>> = propiedadDao.listarPorId(id)
    /** Expone el flujo de todas las habitaciones almacenadas. */
    fun listarHabitaciones(): Flow<List<HabitacionEntity>> = habitacionDao.listar()
    /** Expone el flujo de habitaciones asociadas a la propiedad indicada. */
    fun listarHabitacionesPorPropiedad(id: Int): Flow<List<HabitacionEntity>> =
        habitacionDao.listarPorPropiedad(id)
    /** Expone el flujo de una habitación por identificador. */
    fun listarHabitacionPorId(id: Int): Flow<List<HabitacionEntity>> = habitacionDao.listarPorId(id)
    /** Expone los identificadores de habitaciones ocupadas en la fecha solicitada. */
    fun habitacionesOcupadas(fecha: String): Flow<List<Int>> = contratoDao.habitacionesOcupadas(fecha)

    /** Valida y guarda una propiedad nueva o existente dentro de una transacción. */
    suspend fun guardarPropiedad(id: Int, nombre: String, direccion: String, tipo: String, notas: String): Unit =
        database.withTransaction {
            val nombreLimpio = nombre.trim()
            val direccionLimpia = direccion.trim()
            require(nombreLimpio.isNotEmpty()) { "Ingresa el nombre de la propiedad." }
            require(direccionLimpia.isNotEmpty()) { "Ingresa la dirección." }
            require(tipo == "CASA" || tipo == "EDIFICIO") { "Selecciona el tipo de propiedad." }
            val anterior = if (id > 0) propiedadDao.buscarPorId(id) else null
            require(id == 0 || anterior != null) { "La propiedad ya no existe." }
            val propiedad = PropiedadEntity(id, nombreLimpio, direccionLimpia, tipo, notas.trim(), anterior?.activa ?: true)
            if (id == 0) propiedadDao.insertar(propiedad) else propiedadDao.actualizar(propiedad)
            Unit
        }

    /** Archiva la propiedad sin eliminar registros históricos vinculados. */
    suspend fun archivarPropiedad(propiedad: PropiedadEntity) {
        database.withTransaction {
            val actual = propiedadDao.buscarPorId(propiedad.id) ?: error("Propiedad inexistente.")
            require(actual.activa) { "La propiedad ya está archivada." }
            propiedadDao.actualizar(actual.copy(activa = false))
        }
    }

    /** Reactiva una propiedad archivada sin eliminar ni recrear sus relaciones históricas. */
    suspend fun reactivarPropiedad(propiedad: PropiedadEntity) {
        database.withTransaction {
            val actual = propiedadDao.buscarPorId(propiedad.id) ?: error("Propiedad inexistente.")
            require(!actual.activa) { "La propiedad ya está activa." }
            propiedadDao.actualizar(actual.copy(activa = true))
        }
    }

    /** Valida propiedad y código, y registra o actualiza la habitación sin duplicados locales. */
    suspend fun guardarHabitacion(id: Int, propiedadId: Int, codigo: String, descripcion: String): Unit =
        database.withTransaction {
            val codigoLimpio = codigo.trim().uppercase()
            require(codigoLimpio.isNotEmpty()) { "Ingresa el código de la habitación." }
            val propiedadActiva = propiedadDao.buscarPorId(propiedadId)
            require(propiedadActiva != null && propiedadActiva.activa) {
                "Selecciona una propiedad activa para registrar habitaciones."
            }
            val repetida = habitacionDao.buscarPorCodigo(propiedadId, codigoLimpio)
            require(repetida == null || repetida.id == id) { "El código ya existe en esta propiedad." }
            val habitacion = HabitacionEntity(id, propiedadId, codigoLimpio, descripcion.trim())
            if (id == 0) habitacionDao.insertar(habitacion) else {
                val actual = habitacionDao.buscarPorId(id)
                require(actual != null) { "La habitación ya no existe." }
                require(actual.propiedadId == propiedadId) {
                    "No se puede trasladar una habitación a otra propiedad."
                }
                habitacionDao.actualizar(habitacion)
            }
            Unit
        }

    /** Elimina una habitación solo cuando no tiene contratos históricos vinculados. */
    suspend fun eliminarHabitacion(habitacion: HabitacionEntity) {
        database.withTransaction {
            require(contratoDao.contarPorHabitacion(habitacion.id) == 0) {
                "Esta habitación tiene contratos y debe conservarse en el historial."
            }
            habitacionDao.eliminar(habitacion)
        }
    }
}
