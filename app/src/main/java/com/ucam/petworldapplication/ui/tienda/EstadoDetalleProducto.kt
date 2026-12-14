package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.modelo.Producto

/**
 * Estados posibles de la pantalla de detalle de un producto.
 * Solo puede darse uno a la vez.
 */
sealed interface EstadoDetalleProducto {
    data object Cargando : EstadoDetalleProducto
    data object Error : EstadoDetalleProducto
    data object NoEncontrado : EstadoDetalleProducto

    /** El producto ya cargado, también si está agotado (stock = 0). */
    data class Exito(
        val producto: Producto,
        val suscritoAvisoStock: Boolean = false
    ) : EstadoDetalleProducto
}
