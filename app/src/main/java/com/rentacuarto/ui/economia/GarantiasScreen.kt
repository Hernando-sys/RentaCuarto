package com.rentacuarto.ui.economia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.ui.components.TarjetaRenta
import com.rentacuarto.ui.contratos.ContratosViewModel

/** Garantías: diferencia pacto, recepción y liquidación. */
@Composable
fun GarantiasScreen(vm: CobrosViewModel, contratosVM: ContratosViewModel, idInicial: Int = 0) {
    val contratos by contratosVM.contratos.collectAsState()
    var elegido by rememberSaveable(idInicial) { mutableIntStateOf(idInicial) }
    val contratoId = elegido.takeIf { id -> contratos.any { it.id == id } }
        ?: contratos.firstOrNull()?.id ?: 0
    val garantiaFlow = remember(contratoId) { vm.garantia(contratoId) }
    val garantias by garantiaFlow.collectAsState(initial = emptyList())
    val garantia = garantias.firstOrNull()
    val contrato = contratos.find { it.id == contratoId }
    var recibir by rememberSaveable { mutableStateOf("") }
    var devolver by rememberSaveable { mutableStateOf("") }
    var aplicar by rememberSaveable { mutableStateOf("") }
    var confirmar by remember { mutableStateOf(false) }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Text("Depósitos en garantía", style = MaterialTheme.typography.headlineSmall)
        if (contratos.isEmpty()) { Text("Registra un contrato primero."); return@Column }
        SelectorContrato(contratos, contratoId) { elegido = it }
        MensajeEconomico(vm)
        if (garantia == null) {
            Text("Este contrato no tiene una garantía pactada.")
            return@Column
        }
        TarjetaRenta {
            Text("Resumen del depósito", style = MaterialTheme.typography.titleMedium)
            Text("Pactado: ${soles(garantia.pactadoCent)}")
            Text("Recibido: ${soles(garantia.recibidoCent)}")
            Text("Devuelto: ${soles(garantia.devueltoCent)}")
            Text("Aplicado a renta: ${soles(garantia.aplicadoCent)}")
            Text("Disponible para liquidar: ${soles(garantia.recibidoCent - garantia.devueltoCent - garantia.aplicadoCent)}")
            if (garantia.cerrado) Text("Estado: liquidada")
        }
        if (!garantia.cerrado) {
            TarjetaRenta {
                Text("Registrar recepción", style = MaterialTheme.typography.titleMedium)
                CampoEconomico("Importe recibido S/", recibir, { recibir = it }, true)
                Button(onClick = { vm.recibirGarantia(contratoId, recibir) },
                    modifier = Modifier.fillMaxWidth()) { Text("Guardar recepción") }
                Text("El pacto no registra automáticamente dinero. El resumen muestra los importes totales recibidos, devueltos y aplicados; no incluye el detalle individual de cada movimiento.",
                    style = MaterialTheme.typography.bodySmall)
            }
            TarjetaRenta {
                Text("Liquidar garantía", style = MaterialTheme.typography.titleMedium)
                if (contrato?.fechaFinReal == null) {
                    Text("Primero finaliza el contrato para habilitar devoluciones o aplicaciones.")
                }
                CampoEconomico("Importe a devolver S/ (opcional)", devolver, { devolver = it }, true)
                CampoEconomico("Importe a aplicar a deuda S/ (opcional)", aplicar, { aplicar = it }, true)
                Button(onClick = { confirmar = true },
                    enabled = contrato?.fechaFinReal != null && !garantia.cerrado,
                    modifier = Modifier.fillMaxWidth()) { Text("Revisar liquidación") }
            }
        }
    }
    if (confirmar) ConfirmarOperacion("Confirmar liquidación",
        "La devolución no puede exceder lo recibido; la aplicación solo puede cubrir deuda existente.",
        { vm.liquidarGarantia(contratoId, devolver, aplicar) }, { confirmar = false })
}
