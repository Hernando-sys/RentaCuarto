package com.rentacuarto

import com.rentacuarto.util.PeriodosUtils
import org.junit.Assert.*
import org.junit.Test

class PeriodosUtilsTest {
    @Test fun seisMesesIncluyendoElActual() {
        assertEquals(listOf("2026-07", "2026-08", "2026-09", "2026-10", "2026-11", "2026-12"),
            PeriodosUtils.ultimosSeis("2026-12"))
    }
    @Test fun cruzaElCambioDeAnio() {
        assertEquals("2025-08", PeriodosUtils.ultimosSeis("2026-01").first())
        assertEquals("2026-01", PeriodosUtils.ultimosSeis("2026-01").last())
    }
    @Test(expected=java.time.format.DateTimeParseException::class)
    fun rechazaPeriodoMalFormado() { PeriodosUtils.ultimosSeis("diciembre") }

    @Test fun rangoEsInclusivoYOrdenado() {
        assertEquals(listOf("2025-12", "2026-01", "2026-02"),
            PeriodosUtils.rango("2025-12", "2026-02"))
    }

    @Test(expected=IllegalArgumentException::class)
    fun rangoRechazaFinAnteriorAlInicio() {
        PeriodosUtils.rango("2026-03", "2026-02")
    }
}
