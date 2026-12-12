package com.rentacuarto.data.repository

import androidx.room.withTransaction
import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.*
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth

/**
 * Núcleo de datos económicos (RF08–RF11, RF18, RF21).
 * Expuesto a CobrosViewModel y a las pantallas de Finanzas.
 * Las transacciones y la redistribución evitan estados incoherentes.
 */
class CobrosRepository(private val bd: RentaCuartoDatabase) {
    private val contratos = bd.contratoDao()
    private val rentas = bd.rentaDao()
    private val cargos = bd.cargoServicioDao()
    private val abonos = bd.abonoDao()
    private val aplicaciones = bd.aplicacionAbonoDao()
    private val garantias = bd.garantiaDao()

    /** Expone el flujo observable de rentas vinculadas al contrato indicado. */
    fun listarRentas(contratoId: Int): Flow<List<RentaEntity>> = rentas.listarPorContrato(contratoId)
    /** Expone el flujo observable de cargos asociados a una renta. */
    fun listarCargos(rentaId: Int): Flow<List<CargoServicioEntity>> = cargos.listarPorRenta(rentaId)
    /** Expone el flujo observable de movimientos económicos del contrato. */
    fun listarAbonos(contratoId: Int): Flow<List<AbonoEntity>> = abonos.listarPorContrato(contratoId)
    /** Expone el flujo de aplicaciones que cubren una renta concreta. */
    fun listarAplicaciones(rentaId: Int): Flow<List<AplicacionAbonoEntity>> = aplicaciones.listarPorRenta(rentaId)
    /** Expone el flujo de aplicaciones de todos los abonos de un contrato. */
    fun listarAplicacionesContrato(contratoId: Int): Flow<List<AplicacionAbonoEntity>> =
        aplicaciones.observarContrato(contratoId)
    /** Expone el flujo observable de la garantía asociada al contrato. */
    fun observarGarantia(contratoId: Int): Flow<List<GarantiaEntity>> = garantias.observar(contratoId)

    /** Devuelve el ID existente si el contrato-periodo ya fue generado. */
    suspend fun generarRenta(contratoId: Int, periodoIso: String): Long = bd.withTransaction {
        val periodo = YearMonth.parse(periodoIso)
        val contrato = contratos.buscarPorId(contratoId)
            ?: throw IllegalArgumentException("Contrato inexistente.")
        val primer = LocalDate.parse(contrato.primerVencimiento)
        require(!periodo.isBefore(YearMonth.from(primer))) { "Periodo anterior al primer vencimiento." }
        val vencimiento = periodo.atDay(minOf(primer.dayOfMonth, periodo.lengthOfMonth()))
        require(!vencimiento.isBefore(LocalDate.parse(contrato.fechaInicio))) { "Periodo fuera del contrato." }
        require(contrato.fechaFinReal == null ||
            !vencimiento.isAfter(LocalDate.parse(contrato.fechaFinReal))) {
            "No se genera renta después del fin real del contrato."
        }
        val existente = rentas.buscarPeriodo(contratoId, periodo.toString())
        if (existente != null) {
            existente.id.toLong()
        } else {
            val nueva = rentas.insertar(RentaEntity(contratoId=contratoId,periodo=periodo.toString(),
                fechaVencimiento=vencimiento.toString(),rentaBaseCent=contrato.rentaMensualCent))
            // Si un abono llegó antes de generar la renta, ahora debe aplicarse.
            ReconciliadorCobros.redistribuir(bd, contratoId)
            nueva
        }
    }

    /** Inserta un cargo y recalcula todas las aplicaciones del contrato. */
    suspend fun registrarCargo(rentaId: Int, tipo: String, descripcion: String, montoCent: Long): Long =
        bd.withTransaction {
            require(tipo.isNotBlank() && montoCent > 0L) { "Tipo e importe de cargo inválidos." }
            val renta = rentas.buscarPorId(rentaId) ?: error("Renta inexistente.")
            validarGarantiaSinLiquidar(renta.contratoId)
            require(!renta.anulada) { "No se agregan cargos a una renta anulada por cierre contractual." }
            val contrato = contratos.buscarPorId(renta.contratoId) ?: error("Contrato inexistente.")
            require(contrato.fechaFinReal == null || !LocalDate.parse(renta.fechaVencimiento).isAfter(
                LocalDate.parse(contrato.fechaFinReal))) {
                "No se agregan cargos a rentas posteriores al cierre contractual."
            }
            val id = cargos.insertar(CargoServicioEntity(rentaId=rentaId,
                tipo=tipo.trim(),descripcion=descripcion.trim(),montoCent=montoCent))
            ReconciliadorCobros.redistribuir(bd, renta.contratoId)
            id
        }

    /** Modifica un cargo vigente y redistribuye los abonos del contrato dentro de la misma transacción. */
    suspend fun editarCargo(id: Int, tipo: String, descripcion: String, montoCent: Long) = bd.withTransaction {
        require(tipo.isNotBlank() && montoCent > 0L) { "Tipo e importe de cargo inválidos." }
        val actual = cargos.buscarPorId(id) ?: error("Cargo inexistente.")
        require(!actual.anulado) { "No se puede editar un cargo anulado." }
        val renta = rentas.buscarPorId(actual.rentaId) ?: error("Renta inexistente.")
        require(!renta.anulada) { "No se modifica un cargo de una renta anulada por cierre contractual." }
        val contratoId = renta.contratoId
        validarGarantiaSinLiquidar(contratoId)
        cargos.actualizar(actual.copy(tipo=tipo.trim(),descripcion=descripcion.trim(),montoCent=montoCent))
        ReconciliadorCobros.redistribuir(bd, contratoId)
    }

    /** Anula lógicamente un cargo y vuelve a calcular la distribución de abonos del contrato. */
    suspend fun anularCargo(id: Int) = bd.withTransaction {
        val actual = cargos.buscarPorId(id) ?: error("Cargo inexistente.")
        require(!actual.anulado) { "El cargo ya está anulado." }
        val renta = rentas.buscarPorId(actual.rentaId) ?: error("Renta inexistente.")
        require(!renta.anulada) { "No se modifica un cargo de una renta anulada por cierre contractual." }
        val contratoId = renta.contratoId
        validarGarantiaSinLiquidar(contratoId)
        cargos.actualizar(actual.copy(anulado=true))
        ReconciliadorCobros.redistribuir(bd, contratoId)
    }

    /** Registra un cobro efectivo validado y redistribuye su importe mediante FIFO. */
    suspend fun registrarAbono(contratoId: Int, fechaIso: String, montoCent: Long,
                              medio: String, pagador: String?=null): Long = bd.withTransaction {
        require(contratos.buscarPorId(contratoId) != null) { "Contrato inexistente." }
        require(montoCent > 0L && medio.isNotBlank() &&
            medio.trim().uppercase() !in setOf("INTERNO", "GARANTIA")) {
            "Importe o medio inválido para un abono efectivo."
        }
        validarFechaMovimiento(fechaIso)
        val id=abonos.insertar(AbonoEntity(contratoId=contratoId,fecha=fechaIso,
            montoCent=montoCent,medio=medio.trim().uppercase(),origen="EFECTIVO",
            pagador=pagador?.trim()?.ifEmpty { null }))
        ReconciliadorCobros.redistribuir(bd, contratoId)
        id
    }

    /** Corrección trazable: anula el movimiento previo, conserva su fila e inserta el nuevo. */
    suspend fun corregirAbono(id: Int, fechaIso: String, montoCent: Long,
                             medio: String, pagador: String?=null): Long = bd.withTransaction {
        val previo=abonos.buscarPorId(id) ?: error("Abono inexistente.")
        require(!previo.anulado && previo.origen=="EFECTIVO") {
            "Solo pueden corregirse abonos efectivos vigentes."
        }
        require(abonos.devolucionesPorAbono(id).isEmpty()) {
            "No se corrige un abono que ya tiene devoluciones registradas."
        }
        require(montoCent > 0L && medio.isNotBlank() &&
            medio.trim().uppercase() !in setOf("INTERNO", "GARANTIA")) {
            "Importe o medio inválido para un abono efectivo."
        }
        validarFechaMovimiento(fechaIso)
        abonos.actualizar(previo.copy(anulado=true))
        val nuevo=abonos.insertar(previo.copy(id=0,fecha=fechaIso,montoCent=montoCent,
            medio=medio.trim().uppercase(),pagador=pagador?.trim()?.ifEmpty { null },anulado=false))
        ReconciliadorCobros.redistribuir(bd, previo.contratoId)
        nuevo
    }

    /** Anula un abono efectivo sin borrar su antecedente y recalcula las aplicaciones del contrato. */
    suspend fun anularAbono(id: Int) = bd.withTransaction {
        val actual=abonos.buscarPorId(id) ?: error("Abono inexistente.")
        require(!actual.anulado && actual.origen=="EFECTIVO") {
            "No se puede anular un movimiento interno o ya anulado."
        }
        require(abonos.devolucionesPorAbono(id).isEmpty()) {
            "No se anula un abono que ya tiene devoluciones registradas."
        }
        abonos.actualizar(actual.copy(anulado=true))
        ReconciliadorCobros.redistribuir(bd, actual.contratoId)
    }

    /**
     * Registra una devolución parcial/total de un abono efectivo.
     * El importe se almacena positivo y se referencia al cobro original.
     */
    suspend fun registrarDevolucion(abonoId: Int, fechaIso: String, montoCent: Long, medio: String) =
        bd.withTransaction {
            val original = abonos.buscarPorId(abonoId) ?: error("Abono inexistente.")
            require(!original.anulado && original.origen == "EFECTIVO") {
                "Solo se puede devolver un abono efectivo vigente."
            }
            validarFechaMovimiento(fechaIso)
            require(!LocalDate.parse(fechaIso).isBefore(LocalDate.parse(original.fecha))) {
                "La devolución no puede ser anterior al cobro original."
            }
            require(montoCent > 0L && medio.isNotBlank() &&
                medio.trim().uppercase() !in setOf("INTERNO", "GARANTIA", "DEVOLUCION")) {
                "El importe y medio de devolución son obligatorios y deben corresponder a un medio real."
            }
            val devuelto = abonos.devolucionesPorAbono(abonoId).fold(0L) { total, fila ->
                Math.addExact(total, fila.montoCent)
            }
            require(Math.addExact(devuelto, montoCent) <= original.montoCent) {
                "La devolución acumulada no puede superar el abono original."
            }
            abonos.insertar(AbonoEntity(
                contratoId = original.contratoId,
                abonoReferenciaId = original.id,
                fecha = fechaIso,
                montoCent = montoCent,
                medio = medio.trim().uppercase(),
                origen = "DEVOLUCION",
                pagador = original.pagador
            ))
            ReconciliadorCobros.redistribuir(bd, original.contratoId)
        }

    /** Registro de dinero recibido por garantía, distinto a un abono de renta. */
    suspend fun registrarRecepcionGarantia(contratoId: Int, montoCent: Long) = bd.withTransaction {
        require(montoCent > 0L) { "La recepción debe ser mayor a cero." }
        val garantia=garantias.buscarPorContrato(contratoId) ?: error("No hay garantía pactada.")
        require(!garantia.cerrado) { "La garantía está liquidada." }
        val suma=Math.addExact(garantia.recibidoCent,montoCent)
        require(suma <= garantia.pactadoCent) { "La recepción excede el pacto de garantía." }
        garantias.actualizar(garantia.copy(recibidoCent=suma))
    }

    /** Devolución y aplicación internas, sin contaminar los cobros EFECTIVOS. */
    suspend fun liquidarGarantia(contratoId: Int, devolverCent: Long, aplicarCent: Long) = bd.withTransaction {
        require(devolverCent >= 0L && aplicarCent >= 0L &&
            Math.addExact(devolverCent, aplicarCent) > 0L) {
            "Indica devolución o aplicación positiva."
        }
        val contrato=contratos.buscarPorId(contratoId) ?: error("Contrato inexistente.")
        require(contrato.fechaFinReal != null) { "Primero finaliza el contrato." }
        val garantia=garantias.buscarPorContrato(contratoId) ?: error("No hay garantía pactada.")
        require(!garantia.cerrado) { "La garantía ya fue liquidada." }
        val nuevoDevuelto=Math.addExact(garantia.devueltoCent,devolverCent)
        val nuevoAplicado=Math.addExact(garantia.aplicadoCent,aplicarCent)
        require(Math.addExact(nuevoDevuelto,nuevoAplicado) <= garantia.recibidoCent) {
            "La devolución y aplicación exceden el monto recibido."
        }
        if (aplicarCent>0L) {
            val rentasContrato = rentas.listarAhora(contratoId).filterNot { it.anulada }
            val rentasActivasIds = rentasContrato.map { it.id }.toSet()
            val extras = cargos.listarPorContratoAhora(contratoId)
                .filter { !it.anulado && it.rentaId in rentasActivasIds }
            val exigible = rentasContrato.fold(0L) { acc, renta -> Math.addExact(acc, renta.rentaBaseCent) }
            val totalExigible = extras.fold(exigible) { acc, cargo -> Math.addExact(acc, cargo.montoCent) }
            val pagos = abonos.vigentesPorContrato(contratoId).fold(0L) { acc, abono ->
                Math.addExact(acc, abono.montoCent)
            }
            val devoluciones = abonos.devolucionesPorContrato(contratoId).fold(0L) { acc, devolucion ->
                Math.addExact(acc, devolucion.montoCent)
            }
            val pagado = Math.subtractExact(pagos, devoluciones)
            val deudaPendiente = maxOf(0L, Math.subtractExact(totalExigible, pagado))
            require(aplicarCent <= deudaPendiente) {
                "No se puede aplicar más garantía que la deuda registrada."
            }
        }
        garantias.actualizar(garantia.copy(devueltoCent=nuevoDevuelto,aplicadoCent=nuevoAplicado,
            cerrado=(Math.addExact(nuevoDevuelto,nuevoAplicado)==garantia.recibidoCent)))
        if (aplicarCent>0L) {
            abonos.insertar(AbonoEntity(contratoId=contratoId,garantiaId=garantia.id,
                fecha=LocalDate.now().toString(),montoCent=aplicarCent,
                medio="INTERNO",origen="GARANTIA"))
            ReconciliadorCobros.redistribuir(bd, contratoId)
        }
    }

    /** Un cargo no puede reescribirse retroactivamente después de disponer de la garantía. */
    private suspend fun validarGarantiaSinLiquidar(contratoId: Int) {
        val garantia = garantias.buscarPorContrato(contratoId) ?: return
        require(garantia.devueltoCent == 0L && garantia.aplicadoCent == 0L && !garantia.cerrado) {
            "La garantía ya fue liquidada total o parcialmente; no se pueden alterar cargos históricos del contrato."
        }
    }

    /** Rechaza fechas de movimiento futuras para mantener la cronología admitida por las reglas de negocio. */
    private fun validarFechaMovimiento(fechaIso: String) {
        val fecha = LocalDate.parse(fechaIso)
        require(!fecha.isAfter(LocalDate.now())) { "La fecha del movimiento no puede ser futura." }
    }
}
