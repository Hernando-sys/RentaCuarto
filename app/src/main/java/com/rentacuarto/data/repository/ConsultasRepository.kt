package com.rentacuarto.data.repository

import androidx.room.withTransaction
import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.AbonoEntity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.YearMonth

/** Consultas derivadas; la fecha de corte nunca se sustituye silenciosamente por hoy. */
class ConsultasRepository(private val bd: RentaCuartoDatabase) {
    data class Ocupacion(
        val propiedadId: Int,
        val fecha: String,
        val total: Int,
        val ocupadas: Int,
        val disponibles: Int
    )
    data class MovimientoCuenta(
        val fecha: String,
        val concepto: String,
        val importeCent: Long,
        val saldoAcumuladoCent: Long,
        val referenciaId: Int
    )
    data class DeudaVencida(val contratoId: Int, val saldoVencidoCent: Long)
    data class AvisoCierre(val deudaCent: Long, val garantiaSinLiquidarCent: Long)

    /** Calcula la deuda pendiente y el importe de garantía todavía sin liquidar antes de finalizar un contrato. */
    suspend fun avisoCierre(contratoId: Int): AvisoCierre = bd.withTransaction {
        require(bd.contratoDao().buscarPorId(contratoId) != null) { "Contrato inexistente." }
        val rentas = bd.rentaDao().listarAhora(contratoId).filterNot { it.anulada }
        val rentasIds = rentas.map { it.id }.toSet()
        val cargos = bd.cargoServicioDao().listarPorContratoAhora(contratoId)
            .filter { !it.anulado && it.rentaId in rentasIds }
        val exigible = rentas.fold(0L) { total, renta -> Math.addExact(total, renta.rentaBaseCent) }
        val totalExigible = cargos.fold(exigible) { total, cargo -> Math.addExact(total, cargo.montoCent) }
        val pagos = bd.abonoDao().vigentesPorContrato(contratoId)
            .fold(0L) { total, abono -> Math.addExact(total, abono.montoCent) }
        val devoluciones = bd.abonoDao().devolucionesPorContrato(contratoId)
            .fold(0L) { total, item -> Math.addExact(total, item.montoCent) }
        val pagadoNeto = Math.subtractExact(pagos, devoluciones)
        val garantia = bd.garantiaDao().buscarPorContrato(contratoId)
        val sinLiquidar = if (garantia == null) 0L else
            Math.subtractExact(garantia.recibidoCent, Math.addExact(garantia.devueltoCent, garantia.aplicadoCent))
        AvisoCierre(maxOf(0L, Math.subtractExact(totalExigible, pagadoNeto)), sinLiquidar)
    }

    /** Expone el historial contractual observable de una habitación. */
    fun historialHabitacion(habitacionId: Int) = bd.contratoDao().historialHabitacion(habitacionId)
    /** Expone el historial contractual observable de un inquilino. */
    fun historialInquilino(inquilinoId: Int) = bd.contratoDao().historialInquilino(inquilinoId)

    /** Ocupación puntual según intervalos contractuales y todas las habitaciones del inmueble. */
    suspend fun ocupacion(propiedadId: Int, fechaIso: String): Ocupacion {
        LocalDate.parse(fechaIso)
        require(bd.propiedadDao().buscarPorId(propiedadId) != null) { "Propiedad inexistente." }
        val habitaciones = bd.habitacionDao().listarPorPropiedad(propiedadId).first()
        val ocupadas = bd.contratoDao().habitacionesOcupadas(fechaIso).first().toSet()
        val totalOcupadas = habitaciones.count { it.id in ocupadas }
        return Ocupacion(propiedadId, fechaIso, habitaciones.size, totalOcupadas,
            habitaciones.size - totalOcupadas)
    }

    /**
     * Estado de cuenta ordenado de forma determinista. Las devoluciones restauran saldo
     * y las aplicaciones internas de garantía se identifican sin contabilizarse como cobros efectivos.
     */
    suspend fun estadoCuenta(contratoId: Int): List<MovimientoCuenta> = bd.withTransaction {
        require(bd.contratoDao().buscarPorId(contratoId) != null) { "Contrato inexistente." }
        data class Evento(val fecha: String, val orden: Int, val ref: Int, val nombre: String, val importe: Long)
        val rentas = bd.rentaDao().listarAhora(contratoId).filterNot { it.anulada }
        val rentasIds = rentas.map { it.id }.toSet()
        val cargos = bd.cargoServicioDao().listarPorContratoAhora(contratoId)
            .filter { !it.anulado && it.rentaId in rentasIds }.groupBy { it.rentaId }
        val lista = mutableListOf<Evento>()
        for (renta in rentas) {
            lista += Evento(renta.fechaVencimiento, 0, renta.id, "Renta ${renta.periodo}", renta.rentaBaseCent)
            for (cargo in cargos[renta.id].orEmpty()) {
                lista += Evento(renta.fechaVencimiento, 1, cargo.id, "Cargo: ${cargo.tipo}", cargo.montoCent)
            }
        }
        for (abono in bd.abonoDao().vigentesPorContrato(contratoId)) {
            lista += Evento(abono.fecha, 2, abono.id,
                if (abono.origen == "GARANTIA") "Aplicación interna de garantía" else "Abono (${abono.medio})",
                Math.negateExact(abono.montoCent))
        }
        for (devolucion in bd.abonoDao().devolucionesPorContrato(contratoId)) {
            lista += Evento(devolucion.fecha, 3, devolucion.id,
                "Devolución del abono #${devolucion.abonoReferenciaId}", devolucion.montoCent)
        }
        var acumulado = 0L
        lista.sortedWith(compareBy({ it.fecha }, { it.orden }, { it.ref })).map { evento ->
            acumulado = Math.addExact(acumulado, evento.importe)
            MovimientoCuenta(evento.fecha, evento.nombre, evento.importe, acumulado, evento.ref)
        }
    }

    /**
     * Fotografía de deuda a una fecha: solo vencimientos anteriores al corte y movimientos
     * de cobro/devolución con fecha menor o igual al corte. Las ediciones posteriores de cargos
     * no se pueden reconstruir porque el UML no modela versiones temporales de cargos.
     */
    suspend fun deudasVencidas(fechaIso: String, propiedadId: Int? = null): List<DeudaVencida> =
        bd.withTransaction {
            val corte = LocalDate.parse(fechaIso)
            val resultado = mutableListOf<DeudaVencida>()
            for (contrato in bd.contratoDao().todosAhora()) {
                if (propiedadId != null) {
                    val habitacion = bd.habitacionDao().buscarPorId(contrato.habitacionId) ?: continue
                    if (habitacion.propiedadId != propiedadId) continue
                }
                val rentas = bd.rentaDao().listarAhora(contrato.id).filterNot { it.anulada }
                if (rentas.isEmpty()) continue
                val rentasIds = rentas.map { it.id }.toSet()
                val cargos = bd.cargoServicioDao().listarPorContratoAhora(contrato.id)
                    .filter { !it.anulado && it.rentaId in rentasIds }.groupBy { it.rentaId }
                val partidas = rentas.map { renta ->
                    val exigible = cargos[renta.id].orEmpty().fold(renta.rentaBaseCent) { total, cargo ->
                        Math.addExact(total, cargo.montoCent)
                    }
                    CalculosCobros.RentaPendiente(renta.id, exigible, renta.fechaVencimiento)
                }
                val pagos = bd.abonoDao().vigentesPorContrato(contrato.id)
                    .filter { !LocalDate.parse(it.fecha).isAfter(corte) }
                val devueltoPorAbono = bd.abonoDao().devolucionesPorContrato(contrato.id)
                    .filter { !LocalDate.parse(it.fecha).isAfter(corte) }
                    .filter { it.abonoReferenciaId != null }
                    .groupBy { it.abonoReferenciaId!! }
                    .mapValues { (_, filas) -> filas.fold(0L) { total, item -> Math.addExact(total, item.montoCent) } }
                val disponibles = pagos.mapNotNull { abono ->
                    val devuelto = devueltoPorAbono[abono.id] ?: 0L
                    val disponible = Math.subtractExact(abono.montoCent, devuelto)
                    require(disponible >= 0L) { "Las devoluciones exceden el abono original #${abono.id}." }
                    if (disponible == 0L) null else CalculosCobros.AbonoDisponible(abono.id, disponible)
                }
                val aplicado = CalculosCobros.distribuir(partidas, disponibles)
                    .groupBy { it.rentaId }
                    .mapValues { (_, filas) -> filas.fold(0L) { total, item -> Math.addExact(total, item.montoCent) } }
                var vencido = 0L
                for (renta in partidas) {
                    if (LocalDate.parse(renta.vencimiento).isBefore(corte)) {
                        val saldo = Math.subtractExact(renta.exigibleCent, aplicado[renta.rentaId] ?: 0L)
                        vencido = Math.addExact(vencido, saldo)
                    }
                }
                if (vencido > 0L) resultado += DeudaVencida(contrato.id, vencido)
            }
            resultado
        }

    /** Consulta los cobros efectivos de una propiedad dentro del mes indicado, excluyendo devoluciones y garantía. */
    suspend fun abonosEfectivos(propiedadId: Int, periodoIso: String): List<AbonoEntity> {
        val mes = YearMonth.parse(periodoIso)
        return bd.abonoDao().listarEfectivosPropiedadMes(propiedadId,
            mes.atDay(1).toString(), mes.plusMonths(1).atDay(1).toString())
    }

    /** Movimientos para RF14; cada origen se conserva identificable. */
    suspend fun movimientosCobro(propiedadId: Int, periodoIso: String): List<AbonoEntity> {
        val mes = YearMonth.parse(periodoIso)
        return bd.abonoDao().listarMovimientosPropiedadMes(propiedadId,
            mes.atDay(1).toString(), mes.plusMonths(1).atDay(1).toString())
    }
}
