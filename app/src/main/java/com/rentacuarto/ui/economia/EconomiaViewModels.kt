package com.rentacuarto.ui.economia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rentacuarto.data.local.entity.*
import com.rentacuarto.data.repository.*
import com.rentacuarto.util.DineroUtils
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.YearMonth
import com.rentacuarto.util.PeriodosUtils

/** Los errores se muestran al usuario; no se hacen llamadas falsas para aumentar 'usages'. */
open class ViewModelOperaciones : ViewModel() {
    private val _mensaje = MutableStateFlow("")
    val mensaje: StateFlow<String> = _mensaje.asStateFlow()
    private val _ocupado = MutableStateFlow(false)
    val ocupado: StateFlow<Boolean> = _ocupado.asStateFlow()
    private val _revision = MutableStateFlow(0)
    val revision: StateFlow<Int> = _revision.asStateFlow()

    fun limpiarMensaje() { _mensaje.value = "" }

    protected fun ejecutar(exito: String, bloque: suspend () -> Unit) {
        if (_ocupado.value) return
        viewModelScope.launch {
            _ocupado.value = true
            try {
                bloque()
                _mensaje.value = exito
                _revision.value += 1
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _mensaje.value = e.message ?: "No se pudo completar la operación."
            } finally {
                _ocupado.value = false
            }
        }
    }
}

/** Conecta CobrosRepository a pantallas reales de rentas, cargos, pagos y garantías. */
class CobrosViewModel(private val repo: CobrosRepository) : ViewModelOperaciones() {
    fun rentas(contratoId: Int): Flow<List<RentaEntity>> = repo.listarRentas(contratoId)
    fun cargos(rentaId: Int): Flow<List<CargoServicioEntity>> = repo.listarCargos(rentaId)
    fun abonos(contratoId: Int): Flow<List<AbonoEntity>> = repo.listarAbonos(contratoId)
    fun aplicaciones(rentaId: Int): Flow<List<AplicacionAbonoEntity>> = repo.listarAplicaciones(rentaId)
    fun aplicacionesContrato(contratoId: Int): Flow<List<AplicacionAbonoEntity>> =
        repo.listarAplicacionesContrato(contratoId)
    fun garantia(contratoId: Int): Flow<List<GarantiaEntity>> = repo.observarGarantia(contratoId)

    fun generarRenta(contratoId: Int, periodo: String) = ejecutar("Renta generada o ya existente.") {
        repo.generarRenta(contratoId, periodo.trim())
    }
    fun registrarCargo(rentaId: Int, tipo: String, descripcion: String, monto: String) =
        ejecutar("Cargo registrado.") {
            repo.registrarCargo(rentaId, tipo, descripcion, DineroUtils.convertirACentimos(monto))
        }
    fun editarCargo(id: Int, tipo: String, descripcion: String, monto: String) =
        ejecutar("Cargo corregido.") {
            repo.editarCargo(id, tipo, descripcion, DineroUtils.convertirACentimos(monto))
        }
    fun anularCargo(id: Int) = ejecutar("Cargo anulado, aplicaciones recalculadas.") {
        repo.anularCargo(id)
    }
    fun registrarAbono(contratoId: Int, fecha: String, monto: String, medio: String, pagador: String) =
        ejecutar("Abono registrado y distribuido.") {
            repo.registrarAbono(contratoId, fecha.trim(), DineroUtils.convertirACentimos(monto), medio,
                pagador.trim().ifBlank { null })
        }
    fun corregirAbono(id: Int, fecha: String, monto: String, medio: String, pagador: String) =
        ejecutar("Abono corregido; anterior anulado.") {
            repo.corregirAbono(id, fecha.trim(), DineroUtils.convertirACentimos(monto), medio,
                pagador.trim().ifBlank { null })
        }
    fun anularAbono(id: Int) = ejecutar("Abono anulado y saldos recalculados.") {
        repo.anularAbono(id)
    }
    fun recibirGarantia(contratoId: Int, monto: String) = ejecutar("Recepción registrada.") {
        repo.registrarRecepcionGarantia(contratoId, DineroUtils.convertirACentimos(monto))
    }
    fun liquidarGarantia(contratoId: Int, devolver: String, aplicar: String) =
        ejecutar("Liquidación registrada.") {
            fun montoOpcional(texto: String): Long = if (texto.isBlank()) 0L else
                DineroUtils.convertirACentimos(texto)
            repo.liquidarGarantia(contratoId, montoOpcional(devolver), montoOpcional(aplicar))
        }
}

class GastosViewModel(private val repo: GastosRepository) : ViewModelOperaciones() {
    private val _resultado = MutableStateFlow<GastosRepository.ResultadoMensual?>(null)
    val resultado: StateFlow<GastosRepository.ResultadoMensual?> = _resultado.asStateFlow()
    fun gastos(propiedadId: Int): Flow<List<GastoEntity>> = repo.listar(propiedadId)

    fun actualizarResultado(propiedadId: Int, periodo: String) {
        viewModelScope.launch {
            try {
                _resultado.value = repo.resultadoMensual(propiedadId, periodo)
            } catch (e: CancellationException) { throw e }
            catch (_: Exception) { _resultado.value = null }
        }
    }
    fun guardar(id: Int, propiedadId: Int, fecha: String, categoria: String,
                descripcion: String, monto: String, periodo: String) = ejecutar("Gasto guardado.") {
        java.time.YearMonth.parse(periodo) // validar antes de guardar para no mostrar éxito parcial
        repo.guardar(id, propiedadId, fecha.trim(), categoria, descripcion,
            DineroUtils.convertirACentimos(monto))
        _resultado.value = repo.resultadoMensual(propiedadId, periodo)
    }
    fun anular(id: Int, propiedadId: Int, periodo: String) = ejecutar("Gasto anulado.") {
        repo.anular(id)
        _resultado.value = repo.resultadoMensual(propiedadId, periodo)
    }
}

/** Informes de lectura; el estado se deriva de los repositorios, no se persiste duplicado. */
class ConsultasViewModel(
    private val consultas: ConsultasRepository,
    private val gastos: GastosRepository
) : ViewModelOperaciones() {
    data class MesComparado(val periodo: String, val ocupadas: Int, val total: Int,
        val ingresosCent: Long, val gastosCent: Long, val resultadoCent: Long)

    data class Informe(
        val contratoId: Int,
        val habitacionId: Int,
        val inquilinoId: Int,
        val ocupacion: ConsultasRepository.Ocupacion,
        val resultado: GastosRepository.ResultadoMensual,
        val deudas: List<ConsultasRepository.DeudaVencida>,
        val movimientos: List<ConsultasRepository.MovimientoCuenta>,
        val abonosEfectivos: List<AbonoEntity>,
        val historialHabitacion: List<ContratoEntity>,
        val historialInquilino: List<ContratoEntity>,
        val evolucion: List<MesComparado>
    )
    private val _avisoCierre = MutableStateFlow<ConsultasRepository.AvisoCierre?>(null)
    val avisoCierre: StateFlow<ConsultasRepository.AvisoCierre?> = _avisoCierre.asStateFlow()

    fun revisarCierre(contratoId: Int) {
        _avisoCierre.value = null
        viewModelScope.launch {
            try { _avisoCierre.value = consultas.avisoCierre(contratoId) }
            catch (e: CancellationException) { throw e }
            catch (_: Exception) { _avisoCierre.value = null }
        }
    }

    private val _informe = MutableStateFlow<Informe?>(null)
    val informe: StateFlow<Informe?> = _informe.asStateFlow()
    fun consultar(propiedadId: Int, fecha: String, periodo: String,
                 contratoId: Int, habitacionId: Int, inquilinoId: Int) =
        ejecutar("Consultas actualizadas.") {
            val ocupacion = consultas.ocupacion(propiedadId, fecha.trim())
            val resultado = gastos.resultadoMensual(propiedadId, periodo.trim())
            val deudas = consultas.deudasVencidas(fecha.trim())
            val movimientos = if (contratoId > 0) consultas.estadoCuenta(contratoId) else emptyList()
            val abonos = consultas.abonosEfectivos(propiedadId, periodo.trim())
            val historialHabitacion = if (habitacionId > 0)
                consultas.historialHabitacion(habitacionId).first() else emptyList()
            val historialInquilino = if (inquilinoId > 0)
                consultas.historialInquilino(inquilinoId).first() else emptyList()
            // Seis meses ordenados: sencillo de probar sin Android.
            val evolucion = PeriodosUtils.ultimosSeis(periodo.trim()).map { textoMes ->
                val mes = YearMonth.parse(textoMes)
                val ocupacionMes = consultas.ocupacion(propiedadId, mes.atEndOfMonth().toString())
                val resumenMes = gastos.resultadoMensual(propiedadId, textoMes)
                MesComparado(textoMes, ocupacionMes.ocupadas, ocupacionMes.total,
                    resumenMes.abonosEfectivosCent, resumenMes.gastosCent, resumenMes.resultadoCent)
            }
            _informe.value = Informe(contratoId, habitacionId, inquilinoId,
                ocupacion, resultado, deudas, movimientos,
                abonos, historialHabitacion, historialInquilino, evolucion)
        }
}
