package com.rentacuarto.util

/** Catálogo único de categorías admitidas para los gastos de una propiedad (RN13). */
object CategoriasGasto {
    val valores: List<String> = listOf(
        "Servicios básicos",
        "Impuestos y arbitrios",
        "Mantenimiento y reparaciones",
        "Limpieza",
        "Equipamiento",
        "Otros"
    )

    private val conjunto: Set<String> = valores.toSet()

    /** Comprueba si una categoría pertenece al catálogo autorizado para registrar gastos. */
    fun contiene(categoria: String): Boolean = categoria in conjunto
}
