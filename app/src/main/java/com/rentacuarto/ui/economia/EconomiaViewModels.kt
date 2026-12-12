package com.rentacuarto.ui.economia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.data.repository.*
import com.rentacuarto.util.DineroUtils
import com.rentacuarto.util.PeriodosUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import java.time.YearMonth
import java.time.format.DateTimeParseException

/** Estado y exclusión mutua para evitar dobles envíos por taps repetidos. */
open class ViewModelOperaciones : ViewModel() {
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje.asStateFlow()
    private val _ocupado = MutableStateFlow(false)
    val ocupado: StateFlow<Boolean> = _ocupado.asStateFlow()
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()
    private val operacionMutex = Mutex()

    /** Limpia el mensaje de estado mostrado a la interfaz económica. */
    fun limpiarMensaje() { _mensaje.value = "" }
    /** Publica un mensaje de error legible para las pantallas que observan este ViewModel. */
    protected fun informarError(mensaje: String) { _mensaje.value = mensaje }

    /** Convierte errores de formato de fecha o periodo en mensajes de validación comprensibles. */
    protected fun mensajeError(error: Exception, fallback: String): String =
        if (error is DateTimeParseException) {
            "Revisa el formato: usa AAAA-MM-DD para fechas y AAAA-MM para periodos."
        } else error.message ?: fallback

    /** Ejecuta una operación económica excluyendo envíos simultáneos y actualiza el estado de resultado, error y actividad. */
    protected fun ejecutar(exito: String, bloque: suspend () -> Unit) {
        if (!operacionMutex.tryLock()) return
        viewModelScope.launch(start = CoroutineStart.UNDISPATCHED) {
            _ocupado.value = true
            try {
                bloque()
                _mensaje.value = exito
                _revision.value += 1
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = mensajeError(e, "No se pudo completar la operación.")
            } finally {
                _ocupado.value = false
                operacionMutex.unlock()
            }
        }
    }
}

/** Operaciones de rentas, cargos, abonos, devoluciones y garantías. */
class CobrosViewModel(private val repo: CobrosRepository) : ViewModelOperaciones() {
    /** Expone el flujo de rentas del contrato seleccionado. */
    fun rentas(contratoId: Int): Flow<List<RentaEntity>> = repo.listarRentas(contratoId)
    /** Expone el flujo de cargos de la renta seleccionada. */
    fun cargos(rentaId: Int): Flow<List<CargoServicioEntity>> = repo.listarCargos(rentaId)
    /** Expone el flujo de movimientos económicos del contrato seleccionado. */
    fun abonos(contratoId: Int): Flow<List<AbonoEntity>> = repo.listarAbonos(contratoId)
    /** Expone el flujo de aplicaciones de abonos que cubren una renta. */
    fun aplicaciones(rentaId: Int): Flow<List<AplicacionAbonoEntity>> = repo.listarAplicaciones(rentaId)
    /** Expone el flujo de aplicaciones de todos los abonos del contrato. */
    fun aplicacionesContrato(contratoId: Int): Flow<List<AplicacionAbonoEntity>> =
        repo.listarAplicacionesContrato(contratoId)
    /** Expone el flujo observable de la garantía asociada al contrato. */
    fun garantia(contratoId: Int): Flow<List<GarantiaEntity>> = repo.observarGarantia(contratoId)

    /** Solicita la generación idempotente de la renta del periodo indicado. */
    fun generarRenta(contratoId: Int, periodo: String) = ejecutar("Renta generada o ya existente.") {
        repo.generarRenta(contratoId, periodo.trim())
    }
    /** Convierte el importe introducido a céntimos y solicita el alta validada del cargo. */
    fun registrarCargo(rentaId: Int, tipo: String, descripcion: String, monto: String) =
        ejecutar("Cargo registrado.") {
            repo.registrarCargo(rentaId, tipo, descripcion, DineroUtils.convertirACentimos(monto))
        }
    /** Convierte el importe introducido a céntimos y solicita la corrección del cargo existente. */
    fun editarCargo(id: Int, tipo: String, descripcion: String, monto: String) =
        ejecutar("Cargo corregido.") {
            repo.editarCargo(id, tipo, descripcion, DineroUtils.convertirACentimos(monto))
        }
    /** Solicita la anulación lógica de un cargo y la redistribución de aplicaciones. */
    fun anularCargo(id: Int) = ejecutar("Cargo anulado, aplicaciones recalculadas.") {
        repo.anularCargo(id)
    }
    /** Convierte el importe, normaliza el pagador opcional y solicita el registro del cobro efectivo. */
    fun registrarAbono(contratoId: Int, fecha: String, monto: String, medio: String, pagador: String) =
        ejecutar("Abono registrado y distribuido.") {
            repo.registrarAbono(contratoId, fecha.trim(), DineroUtils.convertirACentimos(monto), medio,
                pagador.trim().ifBlank { null })
        }
    /** Solicita una corrección trazable del abono conservando el movimiento anterior anulado. */
    fun corregirAbono(id: Int, fecha: String, monto: String, medio: String, pagador: String) =
        ejecutar("Abono corregido; anterior anulado.") {
            repo.corregirAbono(id, fecha.trim(), DineroUtils.convertirACentimos(monto), medio,
                pagador.trim().ifBlank { null })
        }
    /** Solicita la anulación de un abono efectivo y el recálculo de los saldos asociados. */
    fun anularAbono(id: Int) = ejecutar("Abono anulado y saldos recalculados.") {
        repo.anularAbono(id)
    }
    /** Convierte el importe y solicita el registro de una devolución del cobro original. */
    fun registrarDevolucion(id: Int, fecha: String, monto: String, medio: String) =
        ejecutar("Devolución registrada y aplicaciones recalculadas.") {
            repo.registrarDevolucion(id, fecha.trim(), DineroUtils.convertirACentimos(monto), medio)
        }
    /** Convierte el importe y solicita registrar una recepción efectiva de garantía. */
    fun recibirGarantia(contratoId: Int, monto: String) = ejecutar("Recepción registrada.") {
        repo.registrarRecepcionGarantia(contratoId, DineroUtils.convertirACentimos(monto))
    }
    /** Interpreta los importes opcionales y solicita devolver o aplicar el saldo de garantía. */
    fun liquidarGarantia(contratoId: Int, devolver: String, aplicar: String) =
        ejecutar("Liquidación registrada.") {
            /** Convierte un importe opcional a céntimos y representa un campo vacío como cero. */
            fun montoOpcional(texto: String): Long = if (texto.isBlank()) 0L else
                DineroUtils.convertirACentimos(texto)
            repo.liquidarGarantia(contratoId, montoOpcional(devolver), montoOpcional(aplicar))
        }
}

class GastosViewModel(private val repo: GastosRepository) : ViewModelOperaciones() {
    private val _resultado = MutableStateFlow<GastosRepository.ResultadoMensual?>(null)
    val resultado: StateFlow<GastosRepository.ResultadoMensual?> = _resultado.asStateFlow()
    private var consultaResultadoJob: Job? = null

    /** Expone el flujo de gastos de la propiedad seleccionada. */
    fun gastos(propiedadId: Int): Flow<List<GastoEntity>> = repo.listar(propiedadId)

    /** Cancela la consulta económica anterior y carga el resultado del nuevo periodo. */
    fun actualizarResultado(propiedadId: Int, periodo: String) {
        consultaResultadoJob?.cancel()
        _resultado.value = null
        consultaResultadoJob = viewModelScope.launch {
            try {
                _resultado.value = repo.resultadoMensual(propiedadId, periodo)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { informarError(mensajeError(e, "No se pudo consultar el resultado económico.")) }
        }
    }

    /** Cancela lecturas obsoletas, guarda el gasto y actualiza el resultado del periodo. */
    fun guardar(id: Int, propiedadId: Int, fecha: String, categoria: String,
                descripcion: String, monto: String, periodo: String) {
        // Evita que una consulta previa, todavía en curso, reemplace el resultado posmutación.
        consultaResultadoJob?.cancel()
        consultaResultadoJob = null
        ejecutar("Gasto guardado.") {
            YearMonth.parse(periodo)
            repo.guardar(id, propiedadId, fecha.trim(), categoria, descripcion,
                DineroUtils.convertirACentimos(monto))
            _resultado.value = repo.resultadoMensual(propiedadId, periodo)
        }
    }

    /** Cancela lecturas obsoletas, anula el gasto y vuelve a consultar el resumen económico. */
    fun anular(id: Int, propiedadId: Int, periodo: String) {
        consultaResultadoJob?.cancel()
        consultaResultadoJob = null
        ejecutar("Gasto anulado.") {
            repo.anular(id)
            _resultado.value = repo.resultadoMensual(propiedadId, periodo)
        }
    }
}

/** Informes y alertas derivados de movimientos Room, con rango mensual seleccionable. */
class ConsultasViewModel(
    private val consultas: ConsultasRepository,
    private val gastos: GastosRepository
) : ViewModelOperaciones() {
    data class MesComparado(
        val periodo: String,
        val ocupadas: Int,
        val total: Int,
        val ingresosCent: Long,
        val devolucionesCent: Long,
        val gastosCent: Long,
        val resultadoCent: Long,
        val deudaVencidaCent: Long
    )

    data class Informe(
        val contratoId: Int,
        val habitacionId: Int,
        val inquilinoId: Int,
        val desdePeriodo: String,
        val hastaPeriodo: String,
        val ocupacion: ConsultasRepository.Ocupacion,
        val resultado: GastosRepository.ResultadoMensual,
        val deudas: List<ConsultasRepository.DeudaVencida>,
        val movimientos: List<ConsultasRepository.MovimientoCuenta>,
        val abonosEfectivos: List<AbonoEntity>,
        val movimientosCobro: List<AbonoEntity>,
        val historialHabitacion: List<ContratoEntity>,
        val historialInquilino: List<ContratoEntity>,
        val evolucion: List<MesComparado>
    )

    private val _avisoCierre = MutableStateFlow<ConsultasRepository.AvisoCierre?>(null)
    val avisoCierre: StateFlow<ConsultasRepository.AvisoCierre?> = _avisoCierre.asStateFlow()
    private val _deudasAlerta = MutableStateFlow<List<ConsultasRepository.DeudaVencida>>(emptyList())
    val deudasAlerta: StateFlow<List<ConsultasRepository.DeudaVencida>> = _deudasAlerta.asStateFlow()
    private var alertaJob: Job? = null
    private var informeJob: Job? = null
    private var cierreJob: Job? = null

    /** Cancela la revisión previa y carga la deuda y garantía pendiente del contrato seleccionado. */
    fun revisarCierre(contratoId: Int) {
        cierreJob?.cancel()
        _avisoCierre.value = null
        cierreJob = viewModelScope.launch {
            try { _avisoCierre.value = consultas.avisoCierre(contratoId) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { informarError(mensajeError(e, "No se pudo revisar el cierre.")) }
        }
    }

    /** Cancela la consulta anterior y actualiza las deudas vencidas para la fecha de referencia. */
    fun cargarDeudasAlerta(fechaIso: String) {
        alertaJob?.cancel()
        _deudasAlerta.value = emptyList()
        alertaJob = viewModelScope.launch {
            try { _deudasAlerta.value = consultas.deudasVencidas(fechaIso) }
            catch (e: CancellationException) { throw e }
            catch (e: Exception) { informarError(mensajeError(e, "No se pudieron consultar las deudas vencidas.")) }
        }
    }

    private val _informe = MutableStateFlow<Informe?>(null)
    val informe: StateFlow<Informe?> = _informe.asStateFlow()

    /** Cancela el informe anterior y reúne ocupación, resultado, deuda, movimientos e historial para los filtros seleccionados. */
    fun consultar(propiedadId: Int, fecha: String, periodo: String,
                  desdePeriodo: String, hastaPeriodo: String,
                  contratoId: Int, habitacionId: Int, inquilinoId: Int) {
        informeJob?.cancel()
        _informe.value = null
        informeJob = viewModelScope.launch {
            try {
                val ocupacion = consultas.ocupacion(propiedadId, fecha.trim())
                val resultado = gastos.resultadoMensual(propiedadId, periodo.trim())
                val deudas = consultas.deudasVencidas(fecha.trim(), propiedadId)
                val movimientos = if (contratoId > 0) consultas.estadoCuenta(contratoId) else emptyList()
                val abonos = consultas.abonosEfectivos(propiedadId, periodo.trim())
                val movimientosCobro = consultas.movimientosCobro(propiedadId, periodo.trim())
                val historialHabitacion = if (habitacionId > 0)
                    consultas.historialHabitacion(habitacionId).first() else emptyList()
                val historialInquilino = if (inquilinoId > 0)
                    consultas.historialInquilino(inquilinoId).first() else emptyList()
                val evolucion = PeriodosUtils.rango(desdePeriodo.trim(), hastaPeriodo.trim()).map { textoMes ->
                    val mes = YearMonth.parse(textoMes)
                    val corteMes = mes.atEndOfMonth().toString()
                    val ocupacionMes = consultas.ocupacion(propiedadId, corteMes)
                    val resumenMes = gastos.resultadoMensual(propiedadId, textoMes)
                    val movimientosMes = consultas.movimientosCobro(propiedadId, textoMes)
                    val devolucionesMes = movimientosMes.filter { it.origen == "DEVOLUCION" }
                        .fold(0L) { total, item -> Math.addExact(total, item.montoCent) }
                    val deudaMes = consultas.deudasVencidas(corteMes, propiedadId)
                        .fold(0L) { total, item -> Math.addExact(total, item.saldoVencidoCent) }
                    MesComparado(textoMes, ocupacionMes.ocupadas, ocupacionMes.total,
                        resumenMes.abonosEfectivosCent, devolucionesMes, resumenMes.gastosCent,
                        resumenMes.resultadoCent, deudaMes)
                }
                _informe.value = Informe(contratoId, habitacionId, inquilinoId,
                    desdePeriodo, hastaPeriodo, ocupacion, resultado, deudas, movimientos,
                    abonos, movimientosCobro, historialHabitacion, historialInquilino, evolucion)
            } catch (e: CancellationException) { throw e }
            catch (e: Exception) { informarError(mensajeError(e, "No se pudo actualizar el informe.")) }
        }
    }
}
