package com.rentacuarto.ui.economia

import android.content.ActivityNotFoundException
import android.content.Intent
import android.widget.Toast
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.data.repository.CalculosCobros
import com.rentacuarto.ui.components.TarjetaRenta
import com.rentacuarto.ui.contratos.ContratosViewModel
import com.rentacuarto.util.DineroUtils
import com.rentacuarto.util.FechaUtils
import java.time.LocalDate
import java.time.YearMonth

/** Pantalla P13-P17: CRUD de rentas, cargos y pagos conectado al ViewModel real. */
@Composable
fun CobrosScreen(
    vm: CobrosViewModel,
    contratosVM: ContratosViewModel,
    idInicial: Int = 0,
    onGarantia: (Int) -> Unit,
    onEstadoCuenta: (Int) -> Unit
) {
    val contexto = LocalContext.current
    val contratos by contratosVM.contratos.collectAsState()
    var seleccionado by rememberSaveable(idInicial) { mutableIntStateOf(idInicial) }
    val contratoId = seleccionado.takeIf { id -> contratos.any { it.id == id } }
        ?: contratos.firstOrNull()?.id ?: 0
    var periodo by rememberSaveable { mutableStateOf(YearMonth.now().toString()) }
    var fechaAbono by rememberSaveable { mutableStateOf(FechaUtils.hoy()) }
    var montoAbono by rememberSaveable { mutableStateOf("") }
    var medio by rememberSaveable { mutableStateOf("YAPE") }
    var pagador by rememberSaveable { mutableStateOf("") }
    var rentaParaCargo by rememberSaveable { mutableIntStateOf(0) }
    var tipoCargo by rememberSaveable { mutableStateOf("Agua") }
    var descripcionCargo by rememberSaveable { mutableStateOf("") }
    var montoCargo by rememberSaveable { mutableStateOf("") }
    var editandoAbono by remember { mutableStateOf<AbonoEntity?>(null) }
    var anulandoAbono by remember { mutableStateOf<AbonoEntity?>(null) }
    var editandoCargo by remember { mutableStateOf<CargoServicioEntity?>(null) }
    var anulandoCargo by remember { mutableStateOf<CargoServicioEntity?>(null) }
    var devolviendoAbono by remember { mutableStateOf<AbonoEntity?>(null) }

    val rentasFlow = remember(contratoId) { vm.rentas(contratoId) }
    val abonosFlow = remember(contratoId) { vm.abonos(contratoId) }
    val aplicacionesFlow = remember(contratoId) { vm.aplicacionesContrato(contratoId) }
    val rentas by rentasFlow.collectAsState(initial = emptyList())
    val abonos by abonosFlow.collectAsState(initial = emptyList())
    val aplicaciones by aplicacionesFlow.collectAsState(initial = emptyList())
    val rentaElegida = rentaParaCargo.takeIf { x -> rentas.any { it.id == x } } ?: rentas.firstOrNull()?.id ?: 0

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(13.dp)) {
        Text("Rentas, cargos y abonos", style = MaterialTheme.typography.headlineSmall)
        if (contratos.isEmpty()) {
            Text("Primero registra un contrato desde el módulo Contratos.")
            return@Column
        }
        SelectorContrato(contratos, contratoId) { seleccionado = it }
        MensajeEconomico(vm)
        TarjetaRenta {
            Text("Generar renta mensual", style = MaterialTheme.typography.titleMedium)
            CampoEconomico("Periodo (AAAA-MM)", periodo, { periodo = it })
            Button(onClick = { vm.generarRenta(contratoId, periodo) }, modifier = Modifier.fillMaxWidth()) {
                Text("Generar / consultar renta")
            }
        }
        Text("Rentas generadas", style = MaterialTheme.typography.titleMedium)
        if (rentas.isEmpty()) Text("Sin rentas registradas. Genera el primer periodo.")
        rentas.forEach { renta ->
            RentaEconomica(vm, renta, onEditarCargo = { editandoCargo = it },
                onAnularCargo = { anulandoCargo = it })
        }
        if (rentas.isNotEmpty()) {
            TarjetaRenta {
                Text("Agregar cargo por servicio", style = MaterialTheme.typography.titleMedium)
                SelectorEconomico("Renta", rentas.map { it.id to "${it.periodo} · Vence ${it.fechaVencimiento}" },
                    rentaElegida) { rentaParaCargo = it }
                SelectorTextoEconomico("Tipo", listOf("Agua", "Electricidad", "Internet", "Otros"),
                    tipoCargo, { tipoCargo = it })
                CampoEconomico("Descripción del cargo", descripcionCargo, { descripcionCargo = it })
                CampoEconomico("Importe S/", montoCargo, { montoCargo = it }, numerico = true)
                Button(onClick = {
                    vm.registrarCargo(rentaElegida, tipoCargo, descripcionCargo, montoCargo)
                }, modifier = Modifier.fillMaxWidth()) { Text("Guardar cargo") }
            }
        }
        TarjetaRenta {
            Text("Registrar abono", style = MaterialTheme.typography.titleMedium)
            CampoEconomico("Fecha (AAAA-MM-DD)", fechaAbono, { fechaAbono = it })
            CampoEconomico("Importe recibido S/", montoAbono, { montoAbono = it }, numerico = true)
            SelectorTextoEconomico("Medio", listOf("YAPE", "EFECTIVO", "TRANSFERENCIA", "PLIN"),
                medio, { medio = it })
            CampoEconomico("Pagador (opcional)", pagador, { pagador = it })
            Button(onClick = {
                vm.registrarAbono(contratoId, fechaAbono, montoAbono, medio, pagador)
            }, modifier = Modifier.fillMaxWidth()) { Text("Registrar pago") }
        }
        Text("Historial de abonos", style = MaterialTheme.typography.titleMedium)
        val pagosVigentes = abonos.filter { !it.anulado && it.origen in setOf("EFECTIVO", "GARANTIA") }
            .sumOf { it.montoCent }
        val devolucionesVigentes = abonos.filter { !it.anulado && it.origen == "DEVOLUCION" }
            .sumOf { it.montoCent }
        val vigente = pagosVigentes - devolucionesVigentes
        val imputado = aplicaciones.sumOf { it.montoCent }
        if (vigente > imputado) {
            Text("Saldo a favor sin aplicar: ${soles(vigente - imputado)}",
                color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleSmall)
        }
        if (abonos.isEmpty()) Text("Todavía no hay abonos registrados.")
        abonos.forEach { abono ->
            TarjetaRenta {
                Text("${abono.fecha} · ${soles(abono.montoCent)}", style = MaterialTheme.typography.titleSmall)
                val medioVisible = when (abono.medio) {
                    "YAPE" -> "Yape"
                    "PLIN" -> "Plin"
                    "EFECTIVO" -> "Efectivo"
                    "TRANSFERENCIA" -> "Transferencia"
                    else -> abono.medio
                }
                val origenVisible = when (abono.origen) {
                    "EFECTIVO" -> "Pago recibido"
                    "GARANTIA" -> "Aplicación de garantía"
                    "DEVOLUCION" -> "Devolución"
                    else -> "Movimiento"
                }
                Text("$medioVisible · $origenVisible" + if (abono.anulado) " · Anulado" else "")
                if (abono.origen == "DEVOLUCION") {
                    Text("Devolución asociada a un pago anterior.")
                }
                if (!abono.pagador.isNullOrBlank()) Text("Pagador: ${abono.pagador}")
                if (!abono.anulado && abono.origen == "EFECTIVO") {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { editandoAbono = abono }) { Text("Corregir") }
                        OutlinedButton(onClick = { anulandoAbono = abono }) { Text("Anular") }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { devolviendoAbono = abono }) { Text("Registrar devolución") }
                        TextButton(onClick = {
                            val texto = buildString {
                                appendLine("RENTACUARTO · CONSTANCIA DE ABONO")
                                appendLine("Fecha: ${abono.fecha}")
                                appendLine("Importe recibido: ${soles(abono.montoCent)}")
                                appendLine("Medio de pago: $medioVisible")
                                if (!abono.pagador.isNullOrBlank()) appendLine("Pagador: ${abono.pagador}")
                                appendLine("Origen: cobro efectivo")
                                appendLine("Generado desde RentaCuarto")
                            }
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "Constancia de pago del ${abono.fecha} · RentaCuarto")
                                putExtra(Intent.EXTRA_TEXT, texto)
                            }
                            try {
                                contexto.startActivity(Intent.createChooser(intent, "Compartir constancia de abono"))
                            } catch (_: ActivityNotFoundException) {
                                Toast.makeText(contexto, "No hay una aplicación disponible para compartir.", Toast.LENGTH_SHORT).show()
                            }
                        }) { Text("Compartir constancia") }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = { onGarantia(contratoId) }, modifier = Modifier.weight(1f)) {
                Text("Garantía")
            }
            OutlinedButton(onClick = { onEstadoCuenta(contratoId) }, modifier = Modifier.weight(1f)) {
                Text("Estado de cuenta")
            }
        }
        Text("La renta se genera bajo demanda. Los pagos pueden existir antes de generar una renta; su excedente queda a favor.",
            style = MaterialTheme.typography.bodySmall)
    }

    editandoAbono?.let { item ->
        DialogoCorregirAbono(item, onCerrar = { editandoAbono = null }, onGuardar = { fecha, monto, nuevoMedio, nuevoPagador ->
            vm.corregirAbono(item.id, fecha, monto, nuevoMedio, nuevoPagador)
            editandoAbono = null
        })
    }
    anulandoAbono?.let { item ->
        ConfirmarOperacion("Anular abono", "¿Anular el pago del ${item.fecha} por ${soles(item.montoCent)}? Los saldos se recalcularán.",
            { vm.anularAbono(item.id) }, { anulandoAbono = null })
    }
    editandoCargo?.let { item ->
        DialogoCorregirCargo(item, onCerrar = { editandoCargo = null }, onGuardar = { tipo, desc, monto ->
            vm.editarCargo(item.id, tipo, desc, monto)
            editandoCargo = null
        })
    }
    anulandoCargo?.let { item ->
        ConfirmarOperacion("Anular cargo", "¿Anular el cargo ${item.tipo} por ${soles(item.montoCent)}? Se redistribuirán los pagos.",
            { vm.anularCargo(item.id) }, { anulandoCargo = null })
    }
    devolviendoAbono?.let { item ->
        DialogoDevolucion(item, onCerrar = { devolviendoAbono = null }, onGuardar = { fecha, monto, nuevoMedio ->
            vm.registrarDevolucion(item.id, fecha, monto, nuevoMedio)
            devolviendoAbono = null
        })
    }
}

/** Muestra el detalle económico de una renta, incluidos cargos, aplicaciones, saldo, vencimiento y acciones disponibles. */
@Composable
private fun RentaEconomica(vm: CobrosViewModel, renta: RentaEntity,
                           onEditarCargo: (CargoServicioEntity) -> Unit,
                           onAnularCargo: (CargoServicioEntity) -> Unit) {
    val cargosFlow = remember(renta.id) { vm.cargos(renta.id) }
    val aplicacionesFlow = remember(renta.id) { vm.aplicaciones(renta.id) }
    val cargos by cargosFlow.collectAsState(initial = emptyList())
    val aplicaciones by aplicacionesFlow.collectAsState(initial = emptyList())
    val totalCargo = cargos.filterNot { it.anulado }.sumOf { it.montoCent }
    val exigible = renta.rentaBaseCent + totalCargo
    val aplicado = aplicaciones.sumOf { it.montoCent }
    val estado = when {
        renta.anulada -> "ANULADA"
        aplicado <= exigible -> CalculosCobros.estadoRenta(exigible, aplicado, renta.fechaVencimiento, LocalDate.now())
        else -> "REVISAR"
    }
    TarjetaRenta {
        Text("Renta ${renta.periodo} · $estado", style = MaterialTheme.typography.titleMedium)
        Text("Base: ${soles(renta.rentaBaseCent)} · Cargos: ${soles(totalCargo)}")
        Text("Aplicado: ${soles(aplicado)} · Saldo: ${soles(exigible - aplicado)}")
        Text("Vencimiento: ${renta.fechaVencimiento}", style = MaterialTheme.typography.bodySmall)
        if (renta.anulada) Text("Obligación anulada por el cierre contractual; se conserva como antecedente.",
            color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        cargos.forEach { cargo ->
            HorizontalDivider()
            Text("${cargo.tipo}: ${soles(cargo.montoCent)}" +
                if (cargo.anulado) " · ANULADO" else "")
            if (cargo.descripcion.isNotBlank()) Text(cargo.descripcion, style = MaterialTheme.typography.bodySmall)
            if (!cargo.anulado && !renta.anulada) Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TextButton(onClick = { onEditarCargo(cargo) }) { Text("Editar") }
                TextButton(onClick = { onAnularCargo(cargo) }) { Text("Anular") }
            }
        }
    }
}

/** Solicita los nuevos datos de un abono vigente para guardar una corrección trazable. */
@Composable
private fun DialogoCorregirAbono(item: AbonoEntity, onCerrar: () -> Unit,
    onGuardar: (String, String, String, String) -> Unit) {
    var fecha by remember(item.id) { mutableStateOf(item.fecha) }
    var monto by remember(item.id) { mutableStateOf(DineroUtils.mostrar(item.montoCent).removePrefix("S/ ")) }
    var medio by remember(item.id) { mutableStateOf(item.medio) }
    var pagador by remember(item.id) { mutableStateOf(item.pagador.orEmpty()) }
    AlertDialog(onDismissRequest = onCerrar, title = { Text("Corregir abono del ${item.fecha}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEconomico("Fecha", fecha, { fecha = it })
            CampoEconomico("Importe S/", monto, { monto = it }, true)
            SelectorTextoEconomico("Medio", listOf("YAPE", "EFECTIVO", "TRANSFERENCIA", "PLIN"),
                medio, { medio = it })
            CampoEconomico("Pagador", pagador, { pagador = it })
        } },
        confirmButton = { TextButton(onClick = { onGuardar(fecha,monto,medio,pagador) }) { Text("Guardar corrección") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } })
}

/** Permite editar el tipo, la descripción y el importe de un cargo de servicio. */
@Composable
private fun DialogoCorregirCargo(item: CargoServicioEntity, onCerrar: () -> Unit,
    onGuardar: (String, String, String) -> Unit) {
    var tipo by remember(item.id) { mutableStateOf(item.tipo) }
    var descripcion by remember(item.id) { mutableStateOf(item.descripcion) }
    var monto by remember(item.id) { mutableStateOf(DineroUtils.mostrar(item.montoCent).removePrefix("S/ ")) }
    AlertDialog(onDismissRequest = onCerrar, title = { Text("Corregir cargo: ${item.tipo}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            CampoEconomico("Tipo", tipo, { tipo = it })
            CampoEconomico("Descripción", descripcion, { descripcion = it })
            CampoEconomico("Importe S/", monto, { monto = it }, true)
        } },
        confirmButton = { TextButton(onClick = { onGuardar(tipo,descripcion,monto) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } })
}


/** Recoge fecha, importe y medio para registrar una devolución vinculada al abono original. */
@Composable
private fun DialogoDevolucion(item: AbonoEntity, onCerrar: () -> Unit,
    onGuardar: (String, String, String) -> Unit) {
    var fecha by remember(item.id) { mutableStateOf(FechaUtils.hoy()) }
    var monto by remember(item.id) { mutableStateOf("") }
    var medio by remember(item.id) { mutableStateOf("TRANSFERENCIA") }
    AlertDialog(onDismissRequest = onCerrar, title = { Text("Registrar devolución del ${item.fecha}") },
        text = { Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Cobro original: ${soles(item.montoCent)}")
            CampoEconomico("Fecha de devolución (AAAA-MM-DD)", fecha, { fecha = it })
            CampoEconomico("Importe devuelto S/", monto, { monto = it }, true)
            SelectorTextoEconomico("Medio", listOf("EFECTIVO", "YAPE", "TRANSFERENCIA", "PLIN"),
                medio, { medio = it })
        } },
        confirmButton = { TextButton(onClick = { onGuardar(fecha, monto, medio) }) { Text("Registrar devolución") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } })
}
