package com.rentacuarto

import com.rentacuarto.util.CategoriasGasto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CategoriasGastoTest {
    @Test fun mantieneLasSeisCategoriasDelUmlSinDuplicados() {
        assertEquals(6, CategoriasGasto.valores.size)
        assertEquals(6, CategoriasGasto.valores.toSet().size)
        assertTrue(CategoriasGasto.valores.all(CategoriasGasto::contiene))
    }

    @Test fun rechazaCategoriasFueraDelCatalogo() {
        assertFalse(CategoriasGasto.contiene("Categoría inventada"))
        assertFalse(CategoriasGasto.contiene(""))
    }
}
