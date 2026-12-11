package com.rentacuarto

import com.rentacuarto.util.PeriodosUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PeriodosUtilsTest {
    @Test fun rangoIncluyeAmbosExtremos() {
        assertEquals(listOf("2026-07", "2026-08", "2026-09", "2026-10"),
            PeriodosUtils.rango("2026-07", "2026-10"))
    }

    @Test fun rangoDeUnMesDevuelveUnPeriodo() {
        assertEquals(listOf("2026-12"), PeriodosUtils.rango("2026-12", "2026-12"))
    }

    @Test fun cruzaElCambioDeAnio() {
        assertEquals(listOf("2025-12", "2026-01", "2026-02"),
            PeriodosUtils.rango("2025-12", "2026-02"))
    }

    @Test fun rechazaRangoInvertido() {
        assertThrows(IllegalArgumentException::class.java) {
            PeriodosUtils.rango("2026-12", "2026-11")
        }
    }

    @Test fun rechazaPeriodoMalFormado() {
        assertThrows(java.time.format.DateTimeParseException::class.java) {
            PeriodosUtils.rango("diciembre", "2026-12")
        }
    }
}
