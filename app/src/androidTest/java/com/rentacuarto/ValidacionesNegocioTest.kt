package com.rentacuarto

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.data.repository.*
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ValidacionesNegocioTest {
    private lateinit var bd: RentaCuartoDatabase
    /** Construye una base de datos Room en memoria para validar restricciones del dominio. */
    @Before fun iniciar() {
        bd=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,
            RentaCuartoDatabase::class.java).build()
    }
    /** Cierra la base de datos en memoria al terminar el escenario de validación. */
    @After fun cerrar() { bd.close() }

    /** Inserta datos mínimos de propiedad, habitación e inquilino y devuelve sus identificadores para las pruebas. */
    private suspend fun datos(): Triple<Int,Int,Int> {
        val p=bd.propiedadDao().insertar(PropiedadEntity(
            nombre="Casa",direccion="Av. Ejemplo",tipo="CASA")).toInt()
        val h=bd.habitacionDao().insertar(HabitacionEntity(propiedadId=p,codigo="A1")).toInt()
        val i=bd.inquilinoDao().insertar(InquilinoEntity(
            nombres="Inquilino Demo",dni="90000001",telefono="900000001")).toInt()
        return Triple(p,h,i)
    }

    /** Comprueba que no se puede registrar otro contrato en una habitación cuyo contrato anterior no tiene fin real. */
    @Test fun impideSegundoContratoSinFinalizar() = runBlocking {
        val (_,h,i)=datos()
        val repo=ContratosRepository(bd)
        repo.registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
        try {
            repo.registrar(h,i,"2026-02-01","2026-02-10","","500","1","0")
            fail("No se puede duplicar la ocupación de la misma habitación")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("contrato"))
        }
        assertEquals(1,bd.contratoDao().listar().first().size)
    }


    /** Verifica que la disponibilidad respeta los límites de inicio y fin real del contrato en la fecha consultada. */
    @Test fun disponibilidadPuntualRespetaInicioYFinReal() = runBlocking {
        val (_, h, i) = datos()
        val hoy = java.time.LocalDate.now()
        val inicio = hoy.minusDays(10).toString()
        val fin = hoy.minusDays(2)
        val repositorio = ContratosRepository(bd)
        repositorio.registrar(h, i, inicio, hoy.minusDays(5).toString(), "", "500", "0", "0")
        val contratoId = bd.contratoDao().listar().first().single().id
        assertTrue(h in bd.contratoDao().habitacionesOcupadas(fin.toString()).first())

        repositorio.finalizar(contratoId, fin.toString())
        assertFalse(h in bd.contratoDao().habitacionesOcupadas(fin.toString()).first())
        assertTrue(h in bd.contratoDao().habitacionesOcupadas(fin.minusDays(1).toString()).first())
    }

    /** Comprueba que puede iniciarse un contrato futuro cuando el contrato anterior ya tiene un fin real confirmado. */
    @Test fun permiteNuevoContratoFuturoTrasCierreRealConfirmado() = runBlocking {
        val (_, h, i) = datos()
        val hoy = java.time.LocalDate.now()
        val repositorio = ContratosRepository(bd)
        repositorio.registrar(h, i, hoy.minusDays(30).toString(), hoy.minusDays(20).toString(),
            hoy.toString(), "500", "0", "0")
        val anterior = bd.contratoDao().listar().first().single()
        repositorio.finalizar(anterior.id, hoy.toString())

        val nuevoInicio = hoy.plusDays(5)
        repositorio.registrar(h, i, nuevoInicio.toString(), nuevoInicio.plusDays(10).toString(),
            "", "550", "0", "0")
        val contratos = bd.contratoDao().listar().first()
        assertEquals(2, contratos.size)
        assertEquals(nuevoInicio.toString(), contratos.maxBy { it.id }.fechaInicio)
    }

    /** Verifica que el repositorio impide registrar dos inquilinos con el mismo DNI. */
    @Test fun dniDuplicadoSeRechaza() = runBlocking {
        datos()
        try {
            InquilinosRepository(bd).guardar(0,"Otra persona","90000001","900000002")
            fail("El DNI duplicado debió ser rechazado")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("DNI"))
        }
    }

    /** Comprueba que un cobro de importe cero y un movimiento interno de garantía no se aceptan como pago efectivo. */
    @Test fun cobroNoAdmiteCeroNiGarantiaComoPagoReal() = runBlocking {
        val (_,h,i)=datos()
        ContratosRepository(bd).registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
        val c=bd.contratoDao().listar().first().single().id
        val cobros=CobrosRepository(bd)
        try { cobros.registrarAbono(c,"2026-01-15",0,"YAPE"); fail("Aceptó abono cero") }
        catch (_: IllegalArgumentException) { }
        try { cobros.registrarAbono(c,"2026-01-15",1000,"GARANTIA"); fail("Aceptó medio interno") }
        catch (_: IllegalArgumentException) { }
        assertTrue(bd.abonoDao().vigentesPorContrato(c).isEmpty())
    }

    /** Verifica que no se puede registrar un abono con una fecha posterior a la fecha local actual. */
    @Test fun abonoConFechaFuturaSeRechaza() = runBlocking {
        val (_, h, i) = datos()
        ContratosRepository(bd).registrar(h, i, "2026-01-01", "2026-01-10", "", "500", "0", "0")
        val contratoId = bd.contratoDao().listar().first().single().id
        val fechaFutura = java.time.LocalDate.now().plusDays(1).toString()
        try {
            CobrosRepository(bd).registrarAbono(contratoId, fechaFutura, 10000, "YAPE")
            fail("No se debe registrar un abono con fecha futura")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("futura"))
        }
        assertTrue(bd.abonoDao().vigentesPorContrato(contratoId).isEmpty())
    }

    /** Comprueba que la devolución o aplicación de garantía no puede superar el importe recibido. */
    @Test fun noSePuedeLiquidarMasGarantiaQueLoRecibido() = runBlocking {
        val (_,h,i)=datos()
        ContratosRepository(bd).registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
        val c=bd.contratoDao().listar().first().single().id
        val cobros=CobrosRepository(bd)
        cobros.registrarRecepcionGarantia(c,30000)
        ContratosRepository(bd).finalizar(c,"2026-02-10")
        try { cobros.liquidarGarantia(c,35000,0); fail("Devolvió más de lo recibido") }
        catch (_: IllegalArgumentException) { }
        assertEquals(0L,bd.garantiaDao().buscarPorContrato(c)!!.devueltoCent)
    }

    /** Verifica que anular un gasto lo excluye del resultado mensual sin eliminar su registro. */
    @Test fun gastoAnuladoNoApareceEnResultado() = runBlocking {
        val (p,_,_)=datos()
        val repo=GastosRepository(bd)
        val id=repo.guardar(propiedadId=p,fecha="2026-01-15",categoria="Limpieza",
            descripcion="Limpieza de prueba",montoCent=2500)
        assertEquals(2500L,repo.resultadoMensual(p,"2026-01").gastosCent)
        repo.anular(id.toInt())
        assertEquals(0L,repo.resultadoMensual(p,"2026-01").gastosCent)
    }

    /** Comprueba que no se puede registrar un contrato nuevo en una propiedad archivada. */
    @Test fun propiedadArchivadaNoAdmiteContratoNuevo() = runBlocking {
        val (p,h,i)=datos()
        val repoPropiedades=PropiedadesRepository(bd)
        repoPropiedades.archivarPropiedad(bd.propiedadDao().buscarPorId(p)!!)
        try {
            ContratosRepository(bd).registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
            fail("Debe rechazar contrato de propiedad archivada")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("archivada"))
        }
    }

    /** Verifica que el aviso de cierre calcula deuda pendiente y garantía recibida aún no liquidada. */
    @Test fun cierreInformaDeudaYGarantiaRecibida() = runBlocking {
        val (_,h,i)=datos()
        ContratosRepository(bd).registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
        val c=bd.contratoDao().listar().first().single().id
        val cobros=CobrosRepository(bd)
        cobros.generarRenta(c,"2026-01")
        cobros.registrarAbono(c,"2026-01-15",20000,"YAPE")
        cobros.registrarRecepcionGarantia(c,10000)
        val aviso=ConsultasRepository(bd).avisoCierre(c)
        assertEquals(30000L,aviso.deudaCent)
        assertEquals(10000L,aviso.garantiaSinLiquidarCent)
    }
}
