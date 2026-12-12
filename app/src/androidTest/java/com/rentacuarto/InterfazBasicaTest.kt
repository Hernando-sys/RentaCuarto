package com.rentacuarto

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Prueba que las pantallas principales y el menú financiero estén conectados. */
@RunWith(AndroidJUnit4::class)
class InterfazBasicaTest {
    @get:Rule val regla = createAndroidComposeRule<MainActivity>()

    /** Comprueba que la actividad principal abre el panel de resumen de ocupación. */
    @Test fun iniciaEnDashboard() {
        regla.onNodeWithText("RESUMEN DE OCUPACIÓN").assertIsDisplayed()
    }

    /** Verifica que se puede abrir Finanzas y que se muestran sus módulos principales. */
    @Test fun abreFinanzasYModulos() {
        regla.onNodeWithText("Finanzas").performClick()
        regla.onNodeWithText("Rentas y abonos").assertIsDisplayed()
        regla.onNodeWithText("Depósitos en garantía").assertIsDisplayed()
        regla.onNodeWithText("Gastos").assertIsDisplayed()
        regla.onNodeWithText("Informes").assertIsDisplayed()
    }
}
