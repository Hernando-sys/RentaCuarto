package com.rentacuarto.ui.inicio

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.ui.components.*
import com.rentacuarto.ui.contratos.ContratosViewModel
import com.rentacuarto.ui.contratos.InquilinosViewModel
import com.rentacuarto.ui.economia.ConsultasViewModel
import com.rentacuarto.util.DineroUtils
import java.time.LocalDate

/** Alertas de vencimientos contractuales y deuda realmente vencida. */
@Composable
fun AlertasScreen(
    contratosVM: ContratosViewModel,
    inquilinosVM: InquilinosViewModel,
    consultasVM: ConsultasViewModel,
    onContrato: (Int) -> Unit
) {
    val contratos by contratosVM.contratos.collectAsState()
    val inquilinos by inquilinosVM.inquilinos.collectAsState()
    val deudas by consultasVM.deudasAlerta.collectAsState()
    var diasAlerta by rememberSaveable { mutableIntStateOf(30) }
    val hoy = LocalDate.now()
    LaunchedEffect(hoy) { consultasVM.cargarDeudasAlerta(hoy.toString()) }

    val proximos = contratos.filter { contrato ->
        contrato.fechaFinReal == null && contrato.fechaInicio <= hoy.toString() &&
            contrato.fechaFinPactada?.let { fecha ->
                runCatching { LocalDate.parse(fecha) }.getOrNull()?.let {
                    !it.isBefore(hoy) && !it.isAfter(hoy.plusDays(diasAlerta.toLong()))
                }
            } == true
    }.sortedBy { it.fechaFinPactada }
    val deudaPorContrato = deudas.associate { it.contratoId to it.saldoVencidoCent }
    val contratosConDeuda = contratos.filter { (deudaPorContrato[it.id] ?: 0L) > 0L }
        .sortedByDescending { deudaPorContrato[it.id] }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        EncabezadoContenido("Alertas", "Obligaciones vencidas y contratos próximos a finalizar")
        OutlinedButton(
            onClick = { consultasVM.cargarDeudasAlerta(LocalDate.now().toString()) },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Actualizar alertas") }
        TarjetaRenta {
            Text("Obligaciones vencidas", style = MaterialTheme.typography.titleMedium)
            Text("Fecha de referencia: $hoy", style = MaterialTheme.typography.bodySmall)
            Text("Contratos con deuda: ${contratosConDeuda.size}")
            if (contratosConDeuda.isEmpty()) EstadoVacio("Sin deuda vencida", "No hay obligaciones vencidas con saldo pendiente.")
            contratosConDeuda.forEach { contrato ->
                val nombre = inquilinos.find { it.id == contrato.inquilinoId }?.nombres ?: "Inquilino"
                HorizontalDivider()
                Text(nombre, style = MaterialTheme.typography.titleSmall)
                Text("Contrato #${contrato.id} · ${DineroUtils.mostrar(deudaPorContrato[contrato.id] ?: 0L)}")
                TextButton(onClick = { onContrato(contrato.id) }) { Text("Ver contrato") }
            }
        }
        TarjetaRenta {
            Text("Contratos próximos a finalizar", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf(7, 15, 30, 60).forEach { dias ->
                    FilterChip(selected = diasAlerta == dias, onClick = { diasAlerta = dias },
                        label = { Text("$dias días") })
                }
            }
            TextoSecundario("Contratos encontrados: ${proximos.size}")
            if (proximos.isEmpty()) EstadoVacio("Sin contratos próximos a finalizar",
                "No hay contratos con una fecha pactada dentro del rango seleccionado.")
            proximos.forEach { contrato ->
                val nombre = inquilinos.find { it.id == contrato.inquilinoId }?.nombres ?: "Inquilino"
                HorizontalDivider()
                Text(nombre, style = MaterialTheme.typography.titleSmall)
                TextoSecundario("Contrato #${contrato.id} · Fin pactado: ${contrato.fechaFinPactada}")
                EtiquetaEstado("Próximo a finalizar", alerta = true)
                TextButton(onClick = { onContrato(contrato.id) }) { Text("Ver contrato") }
            }
        }
    }
}
