package com.rentacuarto

import com.rentacuarto.util.DineroUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

/** Pruebas de dinero de la renta pactada en un contrato. */
class DineroUtilsTest {
    /** Verifica la conversión exacta de importes en soles a céntimos, incluidos valores con decimales. */
    @Test
    fun convierteSolesACentimos() {
        assertEquals(50000L, DineroUtils.convertirACentimos("500"))
        assertEquals(30550L, DineroUtils.convertirACentimos("305,50"))
    }

    /** Comprueba que la conversión rechaza importes con más de dos decimales. */
    @Test
    fun rechazaMontosConTresDecimales() {
        assertThrows(IllegalArgumentException::class.java) {
            DineroUtils.convertirACentimos("10.123")
        }
    }

    /** Verifica que la presentación de importes usa el prefijo de soles y dos decimales. */
    @Test
    fun muestraImporteConDosDecimales() {
        assertEquals("S/ 500.00", DineroUtils.mostrar(50000))
    }
}
