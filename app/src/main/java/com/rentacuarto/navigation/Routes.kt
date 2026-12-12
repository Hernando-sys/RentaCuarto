package com.rentacuarto.navigation

/** Navegación de módulos operativos y económicos de RentaCuarto v1.1.0. */
sealed class Routes(val ruta: String) {
    object Inicio : Routes("inicio")
    object Alertas : Routes("alertas")
    object Propiedades : Routes("propiedades")
    object CrearPropiedad : Routes("crearPropiedad")
    object DetallePropiedad : Routes("detallePropiedad/{idPropiedad}") {
        /** Construye la ruta de detalle de propiedad con el identificador recibido. */
        fun crearRuta(id: Int) = "detallePropiedad/$id"
    }
    object ActualizarPropiedad : Routes("actualizarPropiedad/{idPropiedad}") {
        /** Construye la ruta de edición de propiedad con el identificador recibido. */
        fun crearRuta(id: Int) = "actualizarPropiedad/$id"
    }
    object CrearHabitacion : Routes("crearHabitacion/{idPropiedad}") {
        /** Construye la ruta de alta de habitación asociada a la propiedad recibida. */
        fun crearRuta(id: Int) = "crearHabitacion/$id"
    }
    object ActualizarHabitacion : Routes("actualizarHabitacion/{idHabitacion}") {
        /** Construye la ruta de edición de habitación con el identificador recibido. */
        fun crearRuta(id: Int) = "actualizarHabitacion/$id"
    }
    object Inquilinos : Routes("inquilinos")
    object CrearInquilino : Routes("crearInquilino")
    object ActualizarInquilino : Routes("actualizarInquilino/{idInquilino}") {
        /** Construye la ruta de edición de inquilino con el identificador recibido. */
        fun crearRuta(id: Int) = "actualizarInquilino/$id"
    }
    object Economia : Routes("economia")
    object Cobros : Routes("cobros/{idContrato}") {
        /** Construye la ruta de cobros del contrato recibido; usa cero como valor predeterminado. */
        fun crearRuta(id: Int = 0) = "cobros/$id"
    }
    object Garantias : Routes("garantias/{idContrato}") {
        /** Construye la ruta de garantía del contrato recibido; usa cero como valor predeterminado. */
        fun crearRuta(id: Int = 0) = "garantias/$id"
    }
    object Gastos : Routes("gastos")
    object Informes : Routes("informes/{idContrato}") {
        /** Construye la ruta de informes del contrato recibido; usa cero como valor predeterminado. */
        fun crearRuta(id: Int = 0) = "informes/$id"
    }
    object Contratos : Routes("contratos")
    object CrearContrato : Routes("crearContrato/{idHabitacion}") {
        /** Construye la ruta de alta de contrato para la habitación recibida; usa cero como valor predeterminado. */
        fun crearRuta(id: Int = 0) = "crearContrato/$id"
    }
    object DetalleContrato : Routes("detalleContrato/{idContrato}") {
        /** Construye la ruta de detalle contractual con el identificador recibido. */
        fun crearRuta(id: Int) = "detalleContrato/$id"
    }
    object FinalizarContrato : Routes("finalizarContrato/{idContrato}") {
        /** Construye la ruta de finalización contractual con el identificador recibido. */
        fun crearRuta(id: Int) = "finalizarContrato/$id"
    }
}
