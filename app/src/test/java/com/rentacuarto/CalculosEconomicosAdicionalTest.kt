package com.rentacuarto

import com.rentacuarto.data.repository.CalculosCobros
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CalculosEconomicosAdicionalTest {
    @Test fun sinRentasNoCreaAplicaciones() {
        assertTrue(CalculosCobros.distribuir(emptyList(), listOf(
            CalculosCobros.AbonoDisponible(1,5000))).isEmpty())
    }

    @Test fun dosAbonosSeDistribuyenSinDuplicarImportes() {
        val rentas = listOf(CalculosCobros.RentaPendiente(1,10000,"2026-01-10"),
            CalculosCobros.RentaPendiente(2,10000,"2026-02-10"))
        val pagos = listOf(CalculosCobros.AbonoDisponible(1,7000),
            CalculosCobros.AbonoDisponible(2,8000))
        val resultado = CalculosCobros.distribuir(rentas,pagos)
        assertEquals(15000L,resultado.sumOf { it.montoCent })
        assertEquals(10000L,resultado.filter{it.rentaId==1}.sumOf{it.montoCent})
        assertEquals(5000L,resultado.filter{it.rentaId==2}.sumOf{it.montoCent})
    }

    @Test fun vencimientoEsPendienteElMismoDia() {
        val corte=LocalDate.parse("2026-06-15")
        assertEquals("PENDIENTE",CalculosCobros.estadoRenta(10000,0,"2026-06-15",corte))
    }

    @Test fun saldoNegativoEsSaldoAFavor() {
        assertEquals(-5000L,CalculosCobros.saldoContrato(10000,15000))
    }

    @Test(expected=IllegalArgumentException::class)
    fun abonoNoPuedeSerNegativo() {
        CalculosCobros.distribuir(emptyList(),listOf(CalculosCobros.AbonoDisponible(1,-1)))
    }

    @Test fun unaDevolucionPuedeProducirResultadoNegativo() {
        assertEquals(-5000L, CalculosCobros.resultadoOperativo(10000L, 5000L, 10000L))
    }

    @Test(expected=ArithmeticException::class)
    fun salidasExcesivasNoOcultanDesbordamiento() {
        CalculosCobros.resultadoOperativo(0L, 2L, Long.MAX_VALUE)
    }
}
