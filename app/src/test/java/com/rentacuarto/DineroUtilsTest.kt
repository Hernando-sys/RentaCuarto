package com.rentacuarto

import com.rentacuarto.util.DineroUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Pruebas de dinero de la renta pactada en un contrato. */
class DineroUtilsTest {
    @Test
    fun convierteSolesACentimos() {
        assertEquals(50000L, DineroUtils.convertirACentimos("500"))
        assertEquals(30550L, DineroUtils.convertirACentimos("305,50"))
    }

    @Test
    fun rechazaMontosConTresDecimales() {
        assertThrows(IllegalArgumentException::class.java) {
            DineroUtils.convertirACentimos("10.123")
        }
    }

    @Test
    fun muestraImporteConDosDecimales() {
        assertEquals("S/ 500.00", DineroUtils.mostrar(50000))
    }
}
