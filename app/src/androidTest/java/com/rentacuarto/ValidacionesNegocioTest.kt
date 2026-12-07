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
    @Before fun iniciar() {
        bd=Room.inMemoryDatabaseBuilder(InstrumentationRegistry.getInstrumentation().targetContext,
            RentaCuartoDatabase::class.java).build()
    }
    @After fun cerrar() { bd.close() }

    private suspend fun datos(): Triple<Int,Int,Int> {
        val p=bd.propiedadDao().insertar(PropiedadEntity(
            nombre="Casa",direccion="Av. Ejemplo",tipo="CASA")).toInt()
        val h=bd.habitacionDao().insertar(HabitacionEntity(propiedadId=p,codigo="A1")).toInt()
        val i=bd.inquilinoDao().insertar(InquilinoEntity(
            nombres="Inquilino Demo",dni="90000001",telefono="900000001")).toInt()
        return Triple(p,h,i)
    }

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

    @Test fun dniDuplicadoSeRechaza() = runBlocking {
        datos()
        try {
            InquilinosRepository(bd).guardar(0,"Otra persona","90000001","900000002")
            fail("El DNI duplicado debió ser rechazado")
        } catch (e: IllegalArgumentException) {
            assertTrue(e.message!!.contains("DNI"))
        }
    }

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

    @Test fun gastoAnuladoNoApareceEnResultado() = runBlocking {
        val (p,_,_)=datos()
        val repo=GastosRepository(bd)
        val id=repo.guardar(propiedadId=p,fecha="2026-01-15",categoria="Limpieza",
            descripcion="Limpieza de prueba",montoCent=2500)
        assertEquals(2500L,repo.resultadoMensual(p,"2026-01").gastosCent)
        repo.anular(id.toInt())
        assertEquals(0L,repo.resultadoMensual(p,"2026-01").gastosCent)
    }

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
