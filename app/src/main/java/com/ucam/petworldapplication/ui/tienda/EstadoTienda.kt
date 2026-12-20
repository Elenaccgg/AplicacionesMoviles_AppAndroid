package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.modelo.Producto

/**
 * Los estados posibles de la pantalla de la Tienda.
 * Solo puede darse uno a la vez, así que es imposible estar "cargando" y "con error".
 */
sealed interface EstadoTienda {
    data object Cargando : EstadoTienda
    data object Error : EstadoTienda

    /**
     * Los productos ya cargados, también los agotados (stock = 0).
     * - [productos]: los que cumplen los filtros (todos, si no hay ninguno activo).
     * - [filtros]: los filtros elegidos, para pintar los chips marcados y el número.
     * - [tiendaSinProductos]: la tienda no tiene ningún producto. Sirve para distinguir
     *   "no hay productos" de "ninguno cumple los filtros".
     */
    data class Exito(
        val productos: List<Producto>,
        val filtros: FiltrosTienda = FiltrosTienda(),
        val tiendaSinProductos: Boolean = productos.isEmpty()
    ) : EstadoTienda
}