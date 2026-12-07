package com.rentacuarto.util

import java.time.YearMonth

/** Devuelve los últimos seis periodos, desde el más antiguo hasta el seleccionado. */
object PeriodosUtils {
    fun ultimosSeis(periodo: String): List<String> {
        val mes = YearMonth.parse(periodo)
        return (5 downTo 0).map { mes.minusMonths(it.toLong()).toString() }
    }
}
