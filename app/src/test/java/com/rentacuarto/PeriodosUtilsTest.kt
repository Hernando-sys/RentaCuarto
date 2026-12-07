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
}
