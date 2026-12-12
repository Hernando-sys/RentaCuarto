package com.rentacuarto.ui.economia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.data.local.entity.GastoEntity
import com.rentacuarto.ui.components.TarjetaRenta
import com.rentacuarto.ui.propiedades.PropiedadesViewModel
import com.rentacuarto.util.DineroUtils
import com.rentacuarto.util.FechaUtils
import com.rentacuarto.util.CategoriasGasto
import java.time.YearMonth

/** Muestra y permite mantener los gastos de una propiedad, además de consultar su resumen mensual. */
@Composable
fun GastosScreen(vm: GastosViewModel, propiedadesVM: PropiedadesViewModel) {
    val propiedades by propiedadesVM.propiedades.collectAsState()
    var elegido by rememberSaveable { mutableIntStateOf(0) }
    val propiedadId = elegido.takeIf { id -> propiedades.any { it.id == id } }
        ?: propiedades.firstOrNull()?.id ?: 0
    var fecha by rememberSaveable { mutableStateOf(FechaUtils.hoy()) }
    var periodo by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var categoria by rememberSaveable { mutableStateOf("Limpieza") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var editar by remember { mutableStateOf<GastoEntity?>(null) }
    var anular by remember { mutableStateOf<GastoEntity?>(null) }
    val resultado by vm.resultado.collectAsState()
    val revision by vm.revision.collectAsState()
    val gastosFlow = remember(propiedadId) { vm.gastos(propiedadId) }
    val gastos by gastosFlow.collectAsState(initial = emptyList())
    LaunchedEffect(propiedadId, periodo, revision) {
        if (propiedadId > 0) vm.actualizarResultado(propiedadId, periodo)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Gastos por inmueble", style = MaterialTheme.typography.headlineSmall)
        if (propiedades.isEmpty()) { Text("Primero registra una propiedad."); return@Column }
        SelectorPropiedad(propiedades, propiedadId) { elegido = it }
        MensajeEconomico(vm)
        TarjetaRenta {
            Text("Registrar gasto", style = MaterialTheme.typography.titleMedium)
            CampoEconomico("Fecha (AAAA-MM-DD)", fecha, { fecha = it })
            SelectorTextoEconomico("Categoría", CategoriasGasto.valores, categoria, { categoria = it })
            CampoEconomico("Descripción", descripcion, { descripcion = it })
            CampoEconomico("Importe S/", monto, { monto = it }, true)
            Button(onClick = {
                vm.guardar(0, propiedadId, fecha, categoria, descripcion, monto, periodo)
            }, modifier = Modifier.fillMaxWidth()) { Text("Guardar gasto") }
        }
        TarjetaRenta {
            Text("Resultado mensual", style = MaterialTheme.typography.titleMedium)
            CampoEconomico("Periodo (AAAA-MM)", periodo, { periodo = it })
            if (resultado?.propiedadId == propiedadId && resultado?.periodo == periodo) {
                val r = resultado!!
                Text("Cobros efectivos: ${soles(r.abonosEfectivosCent)}")
                Text("Devoluciones: ${soles(r.devolucionesCent)}")
                Text("Gastos: ${soles(r.gastosCent)}")
                Text("Resultado operativo: ${soles(r.resultadoCent)}",
                    style = MaterialTheme.typography.titleMedium)
                r.gastosPorCategoria.forEach { (nombre, cent) ->
                    Text("$nombre: ${soles(cent)}", style = MaterialTheme.typography.bodySmall)
                }
            } else Text("Selecciona un periodo válido para consultar el resumen.")
        }
        Text("Historial de gastos", style = MaterialTheme.typography.titleMedium)
        if (gastos.isEmpty()) Text("Aún no hay gastos.")
        gastos.forEach { gasto -> TarjetaRenta {
            Text("${gasto.categoria} · ${soles(gasto.montoCent)}",
                style = MaterialTheme.typography.titleSmall)
            Text("${gasto.fecha} · ${gasto.descripcion}" + if (gasto.anulado) " · ANULADO" else "")
            if (!gasto.anulado) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { editar = gasto }) { Text("Editar") }
                OutlinedButton(onClick = { anular = gasto }) { Text("Anular") }
            }
        } }
    }

    editar?.let { gasto ->
        DialogoGasto(gasto, onCerrar = { editar = null }, onGuardar = { nuevaFecha, nuevaCategoria, nuevaDescripcion, nuevoMonto ->
            vm.guardar(gasto.id, propiedadId, nuevaFecha, nuevaCategoria, nuevaDescripcion, nuevoMonto, periodo)
            editar = null
        })
    }
    anular?.let { gasto ->
        ConfirmarOperacion("Anular gasto", "Se conservará el registro histórico, pero no contará en los resultados.",
            { vm.anular(gasto.id, propiedadId, periodo) }, { anular = null })
    }
}

/** Recoge la fecha, categoría, descripción e importe de un gasto nuevo o existente. */
@Composable
private fun DialogoGasto(gasto: GastoEntity, onCerrar: () -> Unit,
    onGuardar: (String, String, String, String) -> Unit) {
    var fecha by remember(gasto.id) { mutableStateOf(gasto.fecha) }
    var categoria by remember(gasto.id) { mutableStateOf(gasto.categoria) }
    var descripcion by remember(gasto.id) { mutableStateOf(gasto.descripcion) }
    var monto by remember(gasto.id) { mutableStateOf(DineroUtils.mostrar(gasto.montoCent).removePrefix("S/ ")) }
    AlertDialog(onDismissRequest = onCerrar, title = { Text("Editar gasto del ${gasto.fecha} · ${gasto.categoria}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEconomico("Fecha", fecha, { fecha = it })
            SelectorTextoEconomico("Categoría", CategoriasGasto.valores, categoria, { categoria = it })
            CampoEconomico("Descripción", descripcion, { descripcion = it })
            CampoEconomico("Importe S/", monto, { monto = it }, true)
        } },
        confirmButton = { TextButton(onClick = { onGuardar(fecha,categoria,descripcion,monto) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } })
}
