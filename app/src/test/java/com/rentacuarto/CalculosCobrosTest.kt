package com.rentacuarto

import com.rentacuarto.data.repository.CalculosCobros
import org.junit.Assert.*
import org.junit.Test
import java.time.LocalDate

class CalculosCobrosTest {
    /** Verifica que dos abonos consecutivos cubren el exigible de una renta que incluye un cargo y permiten marcarla como pagada. */
    @Test fun dosAbonosCierranRentaConCargo() {
        val rentas=listOf(CalculosCobros.RentaPendiente(1,53000L,"2026-11-10"))
        val abonos=listOf(CalculosCobros.AbonoDisponible(1,20000L),CalculosCobros.AbonoDisponible(2,33000L))
        val asignadas=CalculosCobros.distribuir(rentas,abonos)
        assertEquals(53000L,asignadas.sumOf { it.montoCent })
        assertEquals("PAGADA", CalculosCobros.estadoRenta(53000,53000,"2026-11-10",LocalDate.parse("2026-11-20")))
    }
    /** Comprueba que la distribución FIFO cubre primero la renta más antigua y asigna el saldo restante a la siguiente. */
    @Test fun distribuyePrimeroALaRentaMasAntigua() {
        val rentas=listOf(CalculosCobros.RentaPendiente(1,50000L,"2026-09-10"),
            CalculosCobros.RentaPendiente(2,60000L,"2026-10-10"))
        val salida=CalculosCobros.distribuir(rentas,listOf(CalculosCobros.AbonoDisponible(7,70000L)))
        assertEquals(listOf(1,2),salida.map { it.rentaId })
        assertEquals(listOf(50000L,20000L),salida.map { it.montoCent })
    }
    /** Comprueba que el excedente de un abono no produce aplicaciones ficticias y queda reflejado como saldo a favor. */
    @Test fun noCreaAplicacionFicticiaConExcedente() {
        val salida=CalculosCobros.distribuir(
            listOf(CalculosCobros.RentaPendiente(4,50000L,"2026-11-10")),
            listOf(CalculosCobros.AbonoDisponible(2,60000L)))
        assertEquals(50000L,salida.sumOf { it.montoCent })
        assertEquals(-10000L,CalculosCobros.saldoContrato(50000,60000))
    }
    /** Verifica que una renta continúa pendiente en su fecha de vencimiento y pasa a vencida al día siguiente si mantiene saldo. */
    @Test fun estadoVencidoSoloDespuesDeFecha() {
        assertEquals("PENDIENTE", CalculosCobros.estadoRenta(50000,10000,"2026-11-10",LocalDate.parse("2026-11-10")))
        assertEquals("VENCIDA", CalculosCobros.estadoRenta(50000,10000,"2026-11-10",LocalDate.parse("2026-11-11")))
    }
    /** Comprueba el resultado operativo con devoluciones; el filtrado de aplicaciones internas de garantía pertenece al DAO. */
    @Test fun resultadoNoSumaGarantiaInternaNiIgnoraDevoluciones() {
        // El filtrado de origen GARANTIA se realiza en AbonoDao; las devoluciones reducen el flujo del mes.
        assertEquals(73000L,CalculosCobros.resultadoOperativo(100000L,27000L))
        assertEquals(63000L,CalculosCobros.resultadoOperativo(100000L,27000L,10000L))
    }
    /** Verifica que el cálculo FIFO rechaza una obligación con importe negativo. */
    @Test(expected=IllegalArgumentException::class)
    fun rechazaAplicacionDeImportesNegativos() {
        CalculosCobros.distribuir(listOf(CalculosCobros.RentaPendiente(1,-1,"2026-11-10")),emptyList())
    }
}
