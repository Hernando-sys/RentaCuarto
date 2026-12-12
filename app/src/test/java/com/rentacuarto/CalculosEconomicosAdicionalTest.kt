package com.rentacuarto

import com.rentacuarto.data.repository.CalculosCobros
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CalculosEconomicosAdicionalTest {
    /** Comprueba que un abono sin rentas pendientes no genera aplicaciones. */
    @Test fun sinRentasNoCreaAplicaciones() {
        assertTrue(CalculosCobros.distribuir(emptyList(), listOf(
            CalculosCobros.AbonoDisponible(1,5000))).isEmpty())
    }

    /** Comprueba que varios abonos se distribuyen entre distintas rentas sin duplicar importes aplicados. */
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

    /** Verifica que el vencimiento no se considera atrasado durante el propio día de vencimiento. */
    @Test fun vencimientoEsPendienteElMismoDia() {
        val corte=LocalDate.parse("2026-06-15")
        assertEquals("PENDIENTE",CalculosCobros.estadoRenta(10000,0,"2026-06-15",corte))
    }

    /** Comprueba que el exceso de pagos sobre el exigible se representa como saldo negativo a favor. */
    @Test fun saldoNegativoEsSaldoAFavor() {
        assertEquals(-5000L,CalculosCobros.saldoContrato(10000,15000))
    }

    /** Verifica que la distribución rechaza un abono de importe negativo. */
    @Test(expected=IllegalArgumentException::class)
    fun abonoNoPuedeSerNegativo() {
        CalculosCobros.distribuir(emptyList(),listOf(CalculosCobros.AbonoDisponible(1,-1)))
    }

    /** Comprueba que las devoluciones pueden hacer que el resultado operativo del periodo sea negativo. */
    @Test fun unaDevolucionPuedeProducirResultadoNegativo() {
        assertEquals(-5000L, CalculosCobros.resultadoOperativo(10000L, 5000L, 10000L))
    }

    /** Verifica que el cálculo del resultado propaga el desbordamiento aritmético en vez de ocultarlo. */
    @Test(expected=ArithmeticException::class)
    fun salidasExcesivasNoOcultanDesbordamiento() {
        CalculosCobros.resultadoOperativo(0L, 2L, Long.MAX_VALUE)
    }
}
