package com.rentacuarto.ui.economia

import androidx.compose.foundation.layout.*
import android.content.Intent
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.ui.components.TarjetaRenta
import com.rentacuarto.ui.contratos.ContratosViewModel
import com.rentacuarto.ui.contratos.InquilinosViewModel
import com.rentacuarto.ui.propiedades.HabitacionesViewModel
import com.rentacuarto.ui.propiedades.PropiedadesViewModel
import com.rentacuarto.util.FechaUtils
import java.time.YearMonth

@Composable
fun InformesScreen(vm: ConsultasViewModel,
    propiedadesVM: PropiedadesViewModel,
    habitacionesVM: HabitacionesViewModel,
    inquilinosVM: InquilinosViewModel,
    contratosVM: ContratosViewModel,
    contratoInicial: Int = 0
) {
    val contexto = LocalContext.current
    val propiedades by propiedadesVM.propiedades.collectAsState()
    val habitaciones by habitacionesVM.habitaciones.collectAsState()
    val inquilinos by inquilinosVM.inquilinos.collectAsState()
    val contratos by contratosVM.contratos.collectAsState()
    var propiedadElegida by rememberSaveable { mutableIntStateOf(0) }
    var contratoElegido by rememberSaveable(contratoInicial) { mutableIntStateOf(contratoInicial) }
    var habitacionElegida by rememberSaveable { mutableIntStateOf(0) }
    var inquilinoElegido by rememberSaveable { mutableIntStateOf(0) }
    var periodo by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var fecha by rememberSaveable { mutableStateOf(FechaUtils.hoy()) }
    val propiedadId = propiedadElegida.takeIf { id -> propiedades.any { it.id == id } }
        ?: propiedades.firstOrNull()?.id ?: 0
    val contratoId = contratoElegido.takeIf { id -> contratos.any { it.id == id } }
        ?: contratos.firstOrNull()?.id ?: 0
    val informe by vm.informe.collectAsState()
    LaunchedEffect(propiedadId, fecha, periodo, contratoId, habitacionElegida, inquilinoElegido) {
        if (propiedadId > 0) vm.consultar(propiedadId, fecha, periodo, contratoId,
            habitacionElegida, inquilinoElegido)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Consultas e informes", style = MaterialTheme.typography.headlineSmall)
        if (propiedades.isEmpty()) { Text("Primero registra una propiedad."); return@Column }
        SelectorPropiedad(propiedades, propiedadId) { propiedadElegida = it }
        CampoEconomico("Fecha de corte (AAAA-MM-DD)", fecha, { fecha = it })
        CampoEconomico("Periodo económico (AAAA-MM)", periodo, { periodo = it })
        SelectorContrato(contratos, contratoId) { contratoElegido = it }
        SelectorEconomico("Historial por habitación (opcional)",
            listOf(0 to "Ninguna") + habitaciones.map { it.id to "Hab. ${it.codigo} #${it.id}" },
            habitacionElegida, { habitacionElegida = it })
        SelectorEconomico("Historial por inquilino (opcional)",
            listOf(0 to "Ninguno") + inquilinos.map { it.id to "${it.nombres} #${it.id}" },
            inquilinoElegido, { inquilinoElegido = it })
        Button(onClick = { vm.consultar(propiedadId, fecha, periodo, contratoId,
            habitacionElegida, inquilinoElegido) }, modifier = Modifier.fillMaxWidth()) {
            Text("Actualizar informe")
        }
        MensajeEconomico(vm)
        val datos = informe
        if (datos != null && datos.ocupacion.propiedadId == propiedadId &&
            datos.ocupacion.fecha == fecha && datos.resultado.periodo == periodo &&
            datos.contratoId == contratoId && datos.habitacionId == habitacionElegida &&
            datos.inquilinoId == inquilinoElegido) {
            TarjetaRenta {
                Text("Ocupación al $fecha", style = MaterialTheme.typography.titleMedium)
                Text("Habitaciones: ${datos.ocupacion.total}")
                Text("Ocupadas: ${datos.ocupacion.ocupadas} · Libres: ${datos.ocupacion.disponibles}")
                val porcentaje = if (datos.ocupacion.total == 0) 0f else
                    datos.ocupacion.ocupadas.toFloat() / datos.ocupacion.total
                LinearProgressIndicator(progress = { porcentaje }, modifier = Modifier.fillMaxWidth())
            }
            TarjetaRenta {
                Text("Resultado de $periodo", style = MaterialTheme.typography.titleMedium)
                Text("Cobros efectivos: ${soles(datos.resultado.abonosEfectivosCent)}")
                Text("Gastos: ${soles(datos.resultado.gastosCent)}")
                Text("Resultado operativo: ${soles(datos.resultado.resultadoCent)}")
                Text("Abonos efectivos del periodo: ${datos.abonosEfectivos.size}")
            }
            TarjetaRenta {
                Text("Deudas vencidas al $fecha", style = MaterialTheme.typography.titleMedium)
                val vencidas = datos.deudas.filter { deuda ->
                    contratos.find { it.id == deuda.contratoId }?.let { contrato ->
                        habitaciones.find { it.id == contrato.habitacionId }?.propiedadId == propiedadId
                    } ?: false
                }
                if (vencidas.isEmpty()) Text("Sin rentas vencidas generadas para esta propiedad.")
                vencidas.forEach { deuda -> Text("Contrato #${deuda.contratoId}: ${soles(deuda.saldoVencidoCent)}") }
            }
            TarjetaRenta {
                Text("Estado de cuenta · contrato #$contratoId", style = MaterialTheme.typography.titleMedium)
                if (datos.movimientos.isEmpty()) Text("Sin movimientos. Genera una renta para iniciar el historial.")
                datos.movimientos.forEach { movimiento ->
                    HorizontalDivider()
                    Text("${movimiento.fecha} · ${movimiento.concepto}")
                    Text("Movimiento: ${soles(movimiento.importeCent)} · Saldo acumulado: ${soles(movimiento.saldoAcumuladoCent)}",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            TarjetaRenta {
                Text("Evolución de los últimos 6 meses", style = MaterialTheme.typography.titleMedium)
                Text("Comparación por mes de cobros, gastos y habitaciones ocupadas.",
                    style = MaterialTheme.typography.bodySmall)
                val maximo = datos.evolucion.maxOfOrNull { maxOf(it.ingresosCent, it.gastosCent) }
                    ?.coerceAtLeast(1L) ?: 1L
                datos.evolucion.forEach { mes ->
                    Text(mes.periodo, style = MaterialTheme.typography.titleSmall)
                    Text("Cobros: ${soles(mes.ingresosCent)}")
                    LinearProgressIndicator(progress = { (mes.ingresosCent.toFloat() / maximo).coerceIn(0f,1f) },
                        modifier = Modifier.fillMaxWidth())
                    Text("Gastos: ${soles(mes.gastosCent)}")
                    LinearProgressIndicator(progress = { (mes.gastosCent.toFloat() / maximo).coerceIn(0f,1f) },
                        modifier = Modifier.fillMaxWidth())
                    Text("Resultado: ${soles(mes.resultadoCent)} · Ocupación: ${mes.ocupadas}/${mes.total}")
                    HorizontalDivider()
                }
            }
            Button(onClick = {
                val texto = buildString {
                    appendLine("RENTACUARTO - ESTADO DE CUENTA")
                    appendLine("Contrato #$contratoId")
                    appendLine("Consulta realizada: $fecha")
                    datos.movimientos.forEach { movimiento ->
                        appendLine("${movimiento.fecha} | ${movimiento.concepto} | " +
                            "${soles(movimiento.importeCent)} | Saldo ${soles(movimiento.saldoAcumuladoCent)}")
                    }
                    appendLine("Generado desde RentaCuarto")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Estado de cuenta RentaCuarto #$contratoId")
                    putExtra(Intent.EXTRA_TEXT, texto)
                }
                contexto.startActivity(Intent.createChooser(intent, "Compartir estado de cuenta"))
            }, enabled = contratoId > 0, modifier = Modifier.fillMaxWidth()) {
                Text("Compartir estado de cuenta")
            }
            if (habitacionElegida > 0) TarjetaRenta {
                Text("Historial de habitación", style = MaterialTheme.typography.titleMedium)
                datos.historialHabitacion.forEach { contrato -> Text("Contrato #${contrato.id}, desde ${contrato.fechaInicio}") }
                if (datos.historialHabitacion.isEmpty()) Text("Sin contratos históricos.")
            }
            if (inquilinoElegido > 0) TarjetaRenta {
                Text("Historial de inquilino", style = MaterialTheme.typography.titleMedium)
                datos.historialInquilino.forEach { contrato -> Text("Contrato #${contrato.id}, desde ${contrato.fechaInicio}") }
                if (datos.historialInquilino.isEmpty()) Text("Sin contratos históricos.")
            }
        } else {
            Text("Preparando resultados. Los cálculos se basan en rentas ya generadas y los movimientos registrados.")
        }
        Text("Las consultas históricas usan datos actuales de cargos y correcciones; no son una auditoría temporal completa.",
            style = MaterialTheme.typography.bodySmall)
    }
}
