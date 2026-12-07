package com.rentacuarto

import com.rentacuarto.util.FechaUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Validación de fechas que usan los formularios de contratos. */
class ReglasContratoTest {
    @Test
    fun aceptaFechaIso() {
        assertEquals("2026-11-21", FechaUtils.leer("2026-11-21", "Inicio").toString())
    }

    @Test
    fun rechazaUnaFechaImposible() {
        assertThrows(IllegalArgumentException::class.java) {
            FechaUtils.leer("2026-02-30", "Inicio")
        }
    }
}
