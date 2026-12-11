package com.rentacuarto.util

import java.time.YearMonth

/** Utilidades puras para periodos mensuales inclusivos. */
object PeriodosUtils {
    /** Devuelve los últimos seis periodos, desde el más antiguo hasta el seleccionado. */
    fun ultimosSeis(periodo: String): List<String> {
        val mes = YearMonth.parse(periodo)
        return (5 downTo 0).map { mes.minusMonths(it.toLong()).toString() }
    }

    /** Devuelve todos los meses de [desde, hasta], ambos incluidos y en orden cronológico. */
    fun rango(desde: String, hasta: String): List<String> {
        val inicio = YearMonth.parse(desde)
        val fin = YearMonth.parse(hasta)
        require(!fin.isBefore(inicio)) { "El periodo final no puede ser anterior al inicial." }
        val salida = mutableListOf<String>()
        var actual = inicio
        while (!actual.isAfter(fin)) {
            salida += actual.toString()
            actual = actual.plusMonths(1)
        }
        return salida
    }
}
