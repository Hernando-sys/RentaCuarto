package com.rentacuarto.ui.economia

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.rentacuarto.ui.components.TarjetaRenta
import com.rentacuarto.ui.contratos.ContratosViewModel
import com.rentacuarto.ui.contratos.InquilinosViewModel
import com.rentacuarto.ui.propiedades.HabitacionesViewModel
import com.rentacuarto.ui.propiedades.PropiedadesViewModel
import com.rentacuarto.util.DineroUtils
import com.rentacuarto.util.FechaUtils
import java.time.YearMonth

/** Permite elegir propiedad y periodos, y presenta ocupación, resultado, deuda, estado de cuenta e historial. */
@Composable
fun InformesScreen(
    vm: ConsultasViewModel,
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
    var desdePeriodo by rememberSaveable { mutableStateOf(YearMonth.now().minusMonths(5).toString()) }
    var hastaPeriodo by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var fecha by rememberSaveable { mutableStateOf(FechaUtils.hoy()) }
    val propiedadId = propiedadElegida.takeIf { id -> propiedades.any { it.id == id } }
        ?: propiedades.firstOrNull()?.id ?: 0
    val habitacionesPropiedadIds = habitaciones.filter { it.propiedadId == propiedadId }
        .map { it.id }.toSet()
    val contratosPropiedad = contratos.filter { it.habitacionId in habitacionesPropiedadIds }
    val contratoId = contratoElegido.takeIf { id -> contratosPropiedad.any { it.id == id } }
        ?: contratosPropiedad.firstOrNull()?.id ?: 0
    val contratoConsultado = contratosPropiedad.firstOrNull { it.id == contratoId }
    val titularContrato = inquilinos.firstOrNull { it.id == contratoConsultado?.inquilinoId }?.nombres
        ?: "Contrato seleccionado"
    val habitacionContrato = habitaciones.firstOrNull { it.id == contratoConsultado?.habitacionId }?.codigo
    val etiquetaContrato = buildString {
        append(titularContrato)
        if (!habitacionContrato.isNullOrBlank()) append(" · Habitación $habitacionContrato")
        if (!contratoConsultado?.fechaInicio.isNullOrBlank()) append(" · Inicio ${contratoConsultado?.fechaInicio}")
    }
    val informe by vm.informe.collectAsState()
    LaunchedEffect(propiedadId, fecha, periodo, desdePeriodo, hastaPeriodo,
        contratoId, habitacionElegida, inquilinoElegido) {
        if (propiedadId > 0) vm.consultar(propiedadId, fecha, periodo,
            desdePeriodo, hastaPeriodo, contratoId, habitacionElegida, inquilinoElegido)
    }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Consultas e informes", style = MaterialTheme.typography.headlineSmall)
        if (propiedades.isEmpty()) { Text("Primero registra una propiedad."); return@Column }
        SelectorPropiedad(propiedades, propiedadId) { propiedadElegida = it }
        CampoEconomico("Fecha de corte (AAAA-MM-DD)", fecha, { fecha = it })
        CampoEconomico("Periodo económico (AAAA-MM)", periodo, { periodo = it })
        CampoEconomico("Desde (AAAA-MM)", desdePeriodo, { desdePeriodo = it })
        CampoEconomico("Hasta (AAAA-MM)", hastaPeriodo, { hastaPeriodo = it })
        SelectorContrato(contratosPropiedad, contratoId) { contratoElegido = it }
        SelectorEconomico("Historial por habitación (opcional)",
            listOf(0 to "Ninguna") + habitaciones.map { it.id to "Habitación ${it.codigo}" },
            habitacionElegida, { habitacionElegida = it })
        SelectorEconomico("Historial por inquilino (opcional)",
            listOf(0 to "Ninguno") + inquilinos.map { it.id to it.nombres },
            inquilinoElegido, { inquilinoElegido = it })
        Button(onClick = {
            vm.consultar(propiedadId, fecha, periodo, desdePeriodo, hastaPeriodo,
                contratoId, habitacionElegida, inquilinoElegido)
        }, modifier = Modifier.fillMaxWidth()) { Text("Actualizar informe") }
        MensajeEconomico(vm)

        val datos = informe
        if (datos != null && datos.ocupacion.propiedadId == propiedadId &&
            datos.ocupacion.fecha == fecha && datos.resultado.periodo == periodo &&
            datos.desdePeriodo == desdePeriodo && datos.hastaPeriodo == hastaPeriodo &&
            datos.contratoId == contratoId && datos.habitacionId == habitacionElegida &&
            datos.inquilinoId == inquilinoElegido) {
            TarjetaRenta {
                Text("Ocupación al $fecha", style = MaterialTheme.typography.titleMedium)
                Text("Habitaciones: ${datos.ocupacion.total}")
                Text("Ocupadas: ${datos.ocupacion.ocupadas} · Libres: ${datos.ocupacion.disponibles}")
                val porcentaje = if (datos.ocupacion.total == 0) 0f else
                    datos.ocupacion.ocupadas.toFloat() / datos.ocupacion.total
                LinearProgressIndicator(progress = { porcentaje }, modifier = Modifier.fillMaxWidth())
                Text("${(porcentaje * 100).toInt()} % de ocupación", style = MaterialTheme.typography.bodySmall)
            }
            TarjetaRenta {
                Text("Resultado de $periodo", style = MaterialTheme.typography.titleMedium)
                Text("Cobros efectivos: ${soles(datos.resultado.abonosEfectivosCent)}")
                Text("Devoluciones: ${soles(datos.resultado.devolucionesCent)}")
                Text("Gastos: ${soles(datos.resultado.gastosCent)}")
                Text("Resultado operativo: ${soles(datos.resultado.resultadoCent)}")
                Text("Desglose de gastos", style = MaterialTheme.typography.titleSmall)
                if (datos.resultado.gastosPorCategoria.isEmpty()) Text("Sin gastos registrados en el periodo.")
                datos.resultado.gastosPorCategoria.toSortedMap().forEach { (nombre, cent) ->
                    Text("$nombre: ${soles(cent)}", style = MaterialTheme.typography.bodySmall)
                }
            }
            TarjetaRenta {
                Text("Cobros y movimientos de $periodo", style = MaterialTheme.typography.titleMedium)
                val devoluciones = datos.movimientosCobro.filter { it.origen == "DEVOLUCION" }
                val internos = datos.movimientosCobro.filter { it.origen == "GARANTIA" }
                Text("Abonos efectivos: ${datos.abonosEfectivos.size}")
                Text("Importe efectivo recibido: ${soles(datos.resultado.abonosEfectivosCent)}")
                Text("Devoluciones: ${devoluciones.size} · ${soles(devoluciones.sumOf { it.montoCent })}")
                Text("Aplicaciones internas de garantía: ${internos.size} · ${soles(internos.sumOf { it.montoCent })}")
                datos.movimientosCobro.forEach { movimiento ->
                    HorizontalDivider()
                    val detalle = when (movimiento.origen) {
                        "EFECTIVO" -> "Pago recibido"
                        "GARANTIA" -> "Aplicación de garantía"
                        "DEVOLUCION" -> "Devolución de un pago anterior"
                        else -> "Movimiento"
                    }
                    val medioVisible = when (movimiento.medio) {
                        "YAPE" -> "Yape"
                        "PLIN" -> "Plin"
                        "EFECTIVO" -> "Efectivo"
                        "TRANSFERENCIA" -> "Transferencia"
                        "GARANTIA" -> "Garantía"
                        "DEVOLUCION" -> "Devolución"
                        else -> movimiento.medio
                    }
                    Text("${movimiento.fecha} · $detalle")
                    Text("${soles(movimiento.montoCent)} · Medio: $medioVisible",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            TarjetaRenta {
                Text("Deudas vencidas al $fecha", style = MaterialTheme.typography.titleMedium)
                if (datos.deudas.isEmpty()) Text("Sin rentas vencidas generadas para esta propiedad.")
                datos.deudas.forEach { deuda ->
                    val contrato = contratos.find { it.id == deuda.contratoId }
                    val inquilino = inquilinos.find { it.id == contrato?.inquilinoId }?.nombres ?: "Inquilino"
                    val habitacion = habitaciones.find { it.id == contrato?.habitacionId }?.codigo
                    val referencia = if (habitacion.isNullOrBlank()) inquilino
                        else "$inquilino · Habitación $habitacion"
                    Text("$referencia · Deuda: ${soles(deuda.saldoVencidoCent)}")
                }
            }
            TarjetaRenta {
                Text("Estado de cuenta · $etiquetaContrato", style = MaterialTheme.typography.titleMedium)
                if (datos.movimientos.isEmpty()) Text("Sin movimientos. Genera una renta para iniciar el historial.")
                datos.movimientos.forEach { movimiento ->
                    HorizontalDivider()
                    Text("${movimiento.fecha} · ${movimiento.concepto}")
                    Text("Movimiento: ${soles(movimiento.importeCent)} · Saldo acumulado: ${soles(movimiento.saldoAcumuladoCent)}",
                        style = MaterialTheme.typography.bodySmall)
                }
            }
            TarjetaRenta {
                Text("Evolución histórica · $desdePeriodo a $hastaPeriodo", style = MaterialTheme.typography.titleMedium)
                Text("Tendencias mensuales de ocupación y deuda según los movimientos registrados.",
                    style = MaterialTheme.typography.bodySmall)
                GraficoComparativoEconomico(datos.evolucion)
                datos.evolucion.forEach { mes ->
                    HorizontalDivider()
                    Text(mes.periodo, style = MaterialTheme.typography.titleSmall)
                    Text("Cobros efectivos: ${soles(mes.ingresosCent)} · Devoluciones: ${soles(mes.devolucionesCent)}")
                    Text("Gastos: ${soles(mes.gastosCent)} · Resultado: ${soles(mes.resultadoCent)}")
                    Text("Deuda vencida: ${soles(mes.deudaVencidaCent)} · Ocupación: ${mes.ocupadas}/${mes.total}")
                }
            }
            Button(onClick = {
                val texto = buildString {
                    appendLine("RENTACUARTO - ESTADO DE CUENTA")
                    appendLine(etiquetaContrato)
                    appendLine("Consulta realizada: $fecha")
                    datos.movimientos.forEach { movimiento ->
                        appendLine("${movimiento.fecha} | ${movimiento.concepto} | " +
                            "${soles(movimiento.importeCent)} | Saldo ${soles(movimiento.saldoAcumuladoCent)}")
                    }
                    appendLine("Generado desde RentaCuarto")
                }
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, "Estado de cuenta · $titularContrato · RentaCuarto")
                    putExtra(Intent.EXTRA_TEXT, texto)
                }
                try {
                    contexto.startActivity(Intent.createChooser(intent, "Compartir estado de cuenta"))
                } catch (_: ActivityNotFoundException) {
                    Toast.makeText(contexto, "No hay una aplicación disponible para compartir.", Toast.LENGTH_SHORT).show()
                }
            }, enabled = contratoId > 0, modifier = Modifier.fillMaxWidth()) {
                Text("Compartir estado de cuenta")
            }
            if (habitacionElegida > 0) TarjetaRenta {
                Text("Historial de habitación", style = MaterialTheme.typography.titleMedium)
                datos.historialHabitacion.forEach { contrato ->
                    val titular = inquilinos.find { it.id == contrato.inquilinoId }?.nombres ?: "Inquilino"
                    Text("${contrato.fechaInicio} · $titular")
                }
                if (datos.historialHabitacion.isEmpty()) Text("Sin contratos históricos.")
            }
            if (inquilinoElegido > 0) TarjetaRenta {
                Text("Historial de inquilino", style = MaterialTheme.typography.titleMedium)
                datos.historialInquilino.forEach { contrato ->
                    val codigo = habitaciones.find { it.id == contrato.habitacionId }?.codigo ?: "sin dato"
                    Text("${contrato.fechaInicio} · Habitación $codigo")
                }
                if (datos.historialInquilino.isEmpty()) Text("Sin contratos históricos.")
            }
            Text("Nota: los cargos se consultan con su estado actual; el modelo no almacena versiones históricas de cada edición.",
                style = MaterialTheme.typography.bodySmall)
        } else {
            Text("Preparando resultados o verificando el rango seleccionado. Los cálculos se basan en rentas y movimientos almacenados.")
        }
    }
}
