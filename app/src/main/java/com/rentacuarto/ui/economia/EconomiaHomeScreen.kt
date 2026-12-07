package com.rentacuarto.ui.economia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.ui.components.TarjetaRenta

@Composable
fun EconomiaHomeScreen(
    onRentas: () -> Unit, onGarantias: () -> Unit,
    onGastos: () -> Unit, onInformes: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)) {
        Text("Finanzas", style = MaterialTheme.typography.headlineSmall)
        Text("Gestiona rentas, abonos, cargos, depósitos y gastos. Todas las operaciones se guardan en Room/SQLite.",
            style = MaterialTheme.typography.bodyMedium)
        listOf(
            Triple("Rentas y abonos", "Generar rentas, registrar pagos, corregir o anular cargos y abonos", onRentas),
            Triple("Depósitos en garantía", "Registrar recepciones, devoluciones y aplicaciones a deuda", onGarantias),
            Triple("Gastos", "Registrar, editar y anular gastos por propiedad", onGastos),
            Triple("Informes", "Ocupación, deudas, estado de cuenta y resultados mensuales", onInformes)
        ).forEach { (titulo, descripcion, accion) ->
            TarjetaRenta(onClick = accion) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(descripcion, style = MaterialTheme.typography.bodyMedium)
                Text("Abrir módulo", color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelLarge)
            }
        }
        Text("Los datos de ejemplo solo se insertan en la variante Debug. Versión final académica 1.0.0.",
            style = MaterialTheme.typography.bodySmall)
    }
}
