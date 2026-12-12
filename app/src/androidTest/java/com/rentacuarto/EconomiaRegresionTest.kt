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

/** Regresiones del flujo económico, ejecutables en emulador. */
@RunWith(AndroidJUnit4::class)
class EconomiaRegresionTest {
    private lateinit var bd: RentaCuartoDatabase
    /** Crea una base Room en memoria para aislar las pruebas de regresión económica. */
    @Before fun preparar() {
        bd = Room.inMemoryDatabaseBuilder(
            InstrumentationRegistry.getInstrumentation().targetContext,
            RentaCuartoDatabase::class.java).build()
    }
    /** Cierra la base Room en memoria al terminar cada prueba. */
    @After fun cerrar() { bd.close() }

    /** Construye una propiedad, habitación e inquilino de prueba y registra un contrato para los escenarios económicos. */
    private suspend fun crearContrato(): Pair<Int, Int> {
        val p = bd.propiedadDao().insertar(PropiedadEntity(
            nombre = "Casa TEST", direccion = "Calle Demo", tipo = "CASA")).toInt()
        val h = bd.habitacionDao().insertar(HabitacionEntity(
            propiedadId = p, codigo = "101")).toInt()
        val i = bd.inquilinoDao().insertar(InquilinoEntity(
            nombres = "Inquilino Test", dni = "90000001", telefono = "900000001")).toInt()
        ContratosRepository(bd).registrar(h,i,"2026-01-01","2026-01-10","","500","1","0")
        return p to bd.contratoDao().listar().first().first().id
    }

    /** Verifica que corregir y anular un abono conserva la anulación del movimiento previo y recalcula las aplicaciones. */
    @Test fun corregirYAnularAbonoRecalculaAplicaciones() = runBlocking {
        val (_, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        cobros.generarRenta(c,"2026-01")
        val primero = cobros.registrarAbono(c,"2026-01-11",20000,"YAPE")
        assertEquals(20000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
        val corregido = cobros.corregirAbono(primero.toInt(),"2026-01-12",40000,"TRANSFERENCIA")
        assertTrue(bd.abonoDao().buscarPorId(primero.toInt())!!.anulado)
        assertEquals(40000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
        cobros.anularAbono(corregido.toInt())
        assertTrue(bd.aplicacionAbonoDao().listarContratoAhora(c).isEmpty())
    }

    /** Comprueba que editar y anular un cargo actualiza el importe aplicado a la renta. */
    @Test fun cargoEditadoYAnuladoReajustaAsignacion() = runBlocking {
        val (_, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        val renta = cobros.generarRenta(c,"2026-01").toInt()
        cobros.registrarAbono(c,"2026-01-11",53000,"YAPE")
        val cargo = cobros.registrarCargo(renta,"Agua","Consumo",3000).toInt()
        assertEquals(53000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
        cobros.editarCargo(cargo,"Agua","Ajustado",5000)
        assertEquals(53000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
        cobros.anularCargo(cargo)
        assertTrue(bd.cargoServicioDao().buscarPorId(cargo)!!.anulado)
        assertEquals(50000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
    }

    /** Verifica que la garantía pactada no se contabiliza como cobro y que la liquidación respeta lo efectivamente recibido. */
    @Test fun garantiaPactadaNoEsCobroYLiquidacionRespetaMontoRecibido() = runBlocking {
        val (propiedad, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        val rentaId = cobros.generarRenta(c,"2026-01").toInt()
        val cargoId = cobros.registrarCargo(rentaId, "Agua", "Cargo inicial", 3000).toInt()
        assertEquals(0L,bd.garantiaDao().buscarPorContrato(c)!!.recibidoCent)
        cobros.registrarRecepcionGarantia(c,30000)
        ContratosRepository(bd).finalizar(c,"2026-02-20")
        cobros.liquidarGarantia(c,10000,20000)
        try {
            cobros.editarCargo(cargoId, "Agua", "Edición posterior", 6000)
            fail("No se deben reescribir cargos después de liquidar la garantía")
        } catch (_: IllegalArgumentException) { }
        assertEquals(3000L, bd.cargoServicioDao().buscarPorId(cargoId)!!.montoCent)
        val garantia = bd.garantiaDao().buscarPorContrato(c)!!
        assertEquals(30000L,garantia.recibidoCent)
        assertEquals(10000L,garantia.devueltoCent)
        assertEquals(20000L,garantia.aplicadoCent)
        assertTrue(garantia.cerrado)
        assertEquals("GARANTIA",bd.abonoDao().vigentesPorContrato(c).single().origen)
        assertEquals(0L,GastosRepository(bd).resultadoMensual(propiedad,"2026-01").abonosEfectivosCent)
    }

    /** Comprueba que un abono registrado antes de generar una renta se aplica cuando la obligación mensual aparece. */
    @Test fun abonoPrevioSeDistribuyeAlGenerarRenta() = runBlocking {
        val (_, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        cobros.registrarAbono(c,"2026-01-08",20000,"YAPE")
        assertTrue(bd.aplicacionAbonoDao().listarContratoAhora(c).isEmpty())
        cobros.generarRenta(c,"2026-01")
        assertEquals(20000L,bd.aplicacionAbonoDao().listarContratoAhora(c).sumOf { it.montoCent })
    }



    /** Verifica que una devolución reduce el disponible del abono, incrementa la deuda y concilia el resultado y estado de cuenta. */
    @Test fun devolucionReduceElAbonoDisponibleYSumaDeudaSinImportesNegativos() = runBlocking {
        val (propiedad, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        cobros.generarRenta(c, "2026-01")
        val abono = cobros.registrarAbono(c, "2026-01-11", 50000, "YAPE")
        cobros.registrarDevolucion(abono.toInt(), "2026-01-12", 10000, "TRANSFERENCIA")

        val aplicaciones = bd.aplicacionAbonoDao().listarContratoAhora(c)
        assertEquals(40000L, aplicaciones.sumOf { it.montoCent })
        val devolucion = bd.abonoDao().devolucionesPorAbono(abono.toInt()).single()
        assertEquals("DEVOLUCION", devolucion.origen)
        assertEquals(abono.toInt(), devolucion.abonoReferenciaId)
        assertEquals(10000L, devolucion.montoCent)
        assertEquals(10000L, ConsultasRepository(bd).deudasVencidas("2026-01-20", propiedad)
            .single { it.contratoId == c }.saldoVencidoCent)
        val resultadoMes = GastosRepository(bd).resultadoMensual(propiedad, "2026-01")
        assertEquals(50000L, resultadoMes.abonosEfectivosCent)
        assertEquals(10000L, resultadoMes.devolucionesCent)
        assertEquals(40000L, resultadoMes.resultadoCent)
        val estado = ConsultasRepository(bd).estadoCuenta(c)
        assertEquals(10000L, estado.last().saldoAcumuladoCent)

        try {
            cobros.registrarDevolucion(abono.toInt(), "2026-01-13", 41000, "EFECTIVO")
            fail("La devolución acumulada no debe superar el cobro original")
        } catch (_: IllegalArgumentException) { }
        assertEquals(1, bd.abonoDao().devolucionesPorAbono(abono.toInt()).size)
    }

    /** Comprueba que finalizar el contrato anula rentas posteriores al fin real y redistribuye los abonos restantes. */
    @Test fun cerrarContratoAnulaRentasPosterioresYRedistribuyeAbonos() = runBlocking {
        val (_, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        cobros.generarRenta(c, "2026-01")
        val rentaFutura = cobros.generarRenta(c, "2026-02").toInt()
        cobros.registrarAbono(c, "2026-01-11", 60000, "YAPE")

        ContratosRepository(bd).finalizar(c, "2026-01-15")

        assertTrue(bd.rentaDao().buscarPorId(rentaFutura)!!.anulada)
        val aplicaciones = bd.aplicacionAbonoDao().listarContratoAhora(c)
        assertEquals(50000L, aplicaciones.sumOf { it.montoCent })
        assertEquals(setOf("2026-01"), aplicaciones.mapNotNull { app ->
            bd.rentaDao().buscarPorId(app.rentaId)?.periodo
        }.toSet())
    }

    /** Verifica que las consultas de ocupación, deuda vencida, estado de cuenta y cobros efectivos recuperan datos coherentes. */
    @Test fun consultasCalculanOcupacionDeudaYEstadoCuenta() = runBlocking {
        val (propiedad, c) = crearContrato()
        val cobros = CobrosRepository(bd)
        cobros.generarRenta(c,"2026-01")
        cobros.registrarAbono(c,"2026-01-11",20000,"EFECTIVO")
        val consultas = ConsultasRepository(bd)
        assertEquals(1,consultas.ocupacion(propiedad,"2026-01-15").ocupadas)
        assertEquals(30000L,consultas.deudasVencidas("2026-02-01")
            .single { it.contratoId==c }.saldoVencidoCent)
        assertTrue(consultas.estadoCuenta(c).isNotEmpty())
        assertEquals(1,consultas.abonosEfectivos(propiedad,"2026-01").size)
    }
}
