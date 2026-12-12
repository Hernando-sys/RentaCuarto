package com.rentacuarto

import com.rentacuarto.util.PeriodosUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class PeriodosUtilsTest {
    /** Comprueba que el rango mensual incluye los periodos inicial y final. */
    @Test fun rangoIncluyeAmbosExtremos() {
        assertEquals(listOf("2026-07", "2026-08", "2026-09", "2026-10"),
            PeriodosUtils.rango("2026-07", "2026-10"))
    }

    /** Verifica que un rango cuyo inicio y fin coinciden devuelve un solo periodo. */
    @Test fun rangoDeUnMesDevuelveUnPeriodo() {
        assertEquals(listOf("2026-12"), PeriodosUtils.rango("2026-12", "2026-12"))
    }

    /** Comprueba que la secuencia de periodos avanza correctamente entre diciembre y enero. */
    @Test fun cruzaElCambioDeAnio() {
        assertEquals(listOf("2025-12", "2026-01", "2026-02"),
            PeriodosUtils.rango("2025-12", "2026-02"))
    }

    /** Verifica que no se acepta un rango cuyo periodo inicial es posterior al final. */
    @Test fun rechazaRangoInvertido() {
        assertThrows(IllegalArgumentException::class.java) {
            PeriodosUtils.rango("2026-12", "2026-11")
        }
    }

    /** Comprueba que un periodo que no respeta el formato AAAA-MM se rechaza. */
    @Test fun rechazaPeriodoMalFormado() {
        assertThrows(java.time.format.DateTimeParseException::class.java) {
            PeriodosUtils.rango("diciembre", "2026-12")
        }
    }
}
