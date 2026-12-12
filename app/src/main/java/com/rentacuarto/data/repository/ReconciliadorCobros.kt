package com.rentacuarto.data.repository

import com.rentacuarto.data.local.RentaCuartoDatabase
import com.rentacuarto.data.local.entity.AplicacionAbonoEntity

/**
 * Recalcula las aplicaciones FIFO dentro de la transacción del llamador.
 * Las devoluciones reducen el importe disponible del abono original sin crear importes negativos.
 */
internal object ReconciliadorCobros {
    /** Reconstruye las aplicaciones FIFO de los cobros vigentes, descontando devoluciones y respetando las rentas no anuladas. */
    suspend fun redistribuir(database: RentaCuartoDatabase, contratoId: Int) {
        val rentas = database.rentaDao().listarAhora(contratoId).filterNot { it.anulada }
        val cargosVigentes = database.cargoServicioDao().listarPorContratoAhora(contratoId)
            .filterNot { it.anulado }.groupBy { it.rentaId }
        val partidas = rentas.map { renta ->
            val exigible = cargosVigentes[renta.id].orEmpty().fold(renta.rentaBaseCent) { total, cargo ->
                Math.addExact(total, cargo.montoCent)
            }
            CalculosCobros.RentaPendiente(renta.id, exigible, renta.fechaVencimiento)
        }
        val pagos = database.abonoDao().vigentesPorContrato(contratoId)
        val devueltoPorAbono = database.abonoDao().devolucionesPorContrato(contratoId)
            .filter { it.abonoReferenciaId != null }
            .groupBy { it.abonoReferenciaId!! }
            .mapValues { (_, filas) -> filas.fold(0L) { total, devolucion ->
                Math.addExact(total, devolucion.montoCent)
            } }
        val disponibles = pagos.mapNotNull { abono ->
            val devuelto = devueltoPorAbono[abono.id] ?: 0L
            val disponible = Math.subtractExact(abono.montoCent, devuelto)
            require(disponible >= 0L) { "Las devoluciones superan el abono original #${abono.id}." }
            if (disponible == 0L) null else CalculosCobros.AbonoDisponible(abono.id, disponible)
        }
        val nuevas = CalculosCobros.distribuir(partidas, disponibles)
        database.aplicacionAbonoDao().limpiarContrato(contratoId)
        nuevas.forEach { aplicacion ->
            database.aplicacionAbonoDao().insertar(AplicacionAbonoEntity(
                abonoId = aplicacion.abonoId,
                rentaId = aplicacion.rentaId,
                montoCent = aplicacion.montoCent
            ))
        }
    }
}
