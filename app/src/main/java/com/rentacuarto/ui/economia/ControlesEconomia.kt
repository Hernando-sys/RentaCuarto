package com.rentacuarto.ui.economia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.util.DineroUtils

/** Controles reutilizables para la interfaz económica (sin dependencias de red). */
@Composable
fun CampoEconomico(etiqueta: String, valor: String, alCambiar: (String) -> Unit,
                   numerico: Boolean = false) {
    OutlinedTextField(value = valor, onValueChange = alCambiar,
        label = { Text(etiqueta) }, singleLine = true,
        modifier = Modifier.fillMaxWidth(),
        keyboardOptions = KeyboardOptions(keyboardType = if (numerico) KeyboardType.Decimal else KeyboardType.Text))
}

@Composable
fun SelectorEconomico(etiqueta: String, opciones: List<Pair<Int, String>>,
                      seleccionado: Int, alSeleccionar: (Int) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    val texto = opciones.find { it.first == seleccionado }?.second ?: "Seleccionar"
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) {
                Text(texto, maxLines = 2)
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(text = { Text(opcion.second) }, onClick = {
                        abierto = false
                        alSeleccionar(opcion.first)
                    })
                }
            }
        }
    }
}

@Composable
fun SelectorTextoEconomico(etiqueta: String, opciones: List<String>,
                           seleccionado: String, alSeleccionar: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        Text(etiqueta, style = MaterialTheme.typography.labelMedium)
        Box {
            OutlinedButton(onClick = { abierto = true }, modifier = Modifier.fillMaxWidth()) {
                Text(seleccionado)
            }
            DropdownMenu(expanded = abierto, onDismissRequest = { abierto = false }) {
                opciones.forEach { opcion ->
                    DropdownMenuItem(text = { Text(opcion) }, onClick = {
                        abierto = false
                        alSeleccionar(opcion)
                    })
                }
            }
        }
    }
}

@Composable
fun SelectorContrato(contratos: List<ContratoEntity>, id: Int, alSeleccionar: (Int) -> Unit) =
    SelectorEconomico("Contrato", contratos.map {
        it.id to "Contrato #${it.id} · Habitación ${it.habitacionId} · ${it.fechaInicio}"
    }, id, alSeleccionar)

@Composable
fun SelectorPropiedad(propiedades: List<PropiedadEntity>, id: Int, alSeleccionar: (Int) -> Unit) =
    SelectorEconomico("Propiedad", propiedades.map { it.id to it.nombre }, id, alSeleccionar)

@Composable
fun MensajeEconomico(vm: ViewModelOperaciones) {
    val mensaje by vm.mensaje.collectAsState()
    val ocupado by vm.ocupado.collectAsState()
    if (ocupado) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    if (mensaje.isNotBlank()) {
        AssistChip(onClick = { vm.limpiarMensaje() }, label = { Text(mensaje, maxLines = 3) })
    }
}

@Composable
fun ConfirmarOperacion(titulo: String, descripcion: String,
                      onConfirmar: () -> Unit, onCerrar: () -> Unit) {
    AlertDialog(onDismissRequest = onCerrar,
        title = { Text(titulo) }, text = { Text(descripcion) },
        confirmButton = { TextButton(onClick = { onConfirmar(); onCerrar() }) { Text("Confirmar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } })
}

fun soles(cent: Long): String = DineroUtils.mostrar(cent)
