package com.rentacuarto

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.data.repository.PropiedadesRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Archivo lógico: nunca pierde datos de una propiedad con habitaciones o historial. */
@RunWith(AndroidJUnit4::class)
class PropiedadesArchivoTest {
    private lateinit var db: RentaCuartoDatabase
    /** Abre una base Room en memoria para probar archivo y reactivación de propiedades. */
    @Before fun crear() {
        db = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            RentaCuartoDatabase::class.java).build()
    }
    /** Cierra la base de datos de prueba al finalizar cada escenario. */
    @After fun cerrar() { db.close() }

    /** Verifica que archivar y reactivar una propiedad conserva la habitación y sus relaciones. */
    @Test fun archivarYReactivarPreservaHabitacion() = runBlocking {
        val p = db.propiedadDao().insertar(PropiedadEntity(
            nombre="Casa prueba", direccion="Av. Ejemplo", tipo="CASA")).toInt()
        db.habitacionDao().insertar(HabitacionEntity(propiedadId=p, codigo="101"))
        val repo = PropiedadesRepository(db)
        repo.archivarPropiedad(db.propiedadDao().buscarPorId(p)!!)
        assertTrue(repo.listarPropiedades().first().isEmpty())
        assertEquals(1,repo.listarArchivadas().first().size)
        assertEquals(1,db.habitacionDao().listarPorPropiedad(p).first().size)
        repo.reactivarPropiedad(db.propiedadDao().buscarPorId(p)!!)
        assertEquals(1,repo.listarPropiedades().first().size)
        assertTrue(repo.listarArchivadas().first().isEmpty())
    }

    /** Comprueba que el repositorio rechaza dos habitaciones con el mismo código dentro de una propiedad. */
    @Test fun codigoRepetidoDeHabitacionEsRechazado() = runBlocking {
        val p = db.propiedadDao().insertar(PropiedadEntity(
            nombre="Casa prueba", direccion="Av. Ejemplo", tipo="CASA")).toInt()
        val repo=PropiedadesRepository(db)
        repo.guardarHabitacion(0,p,"101","primera")
        try {
            repo.guardarHabitacion(0,p,"101","segunda")
            fail("El código duplicado debió rechazarse")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("existe"))
        }
        assertEquals(1,db.habitacionDao().listarPorPropiedad(p).first().size)
    }
}
