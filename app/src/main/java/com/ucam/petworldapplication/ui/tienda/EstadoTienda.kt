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
     * Si la lista está vacía, la pantalla muestra el mensaje de "no hay productos".
     */
    data class Exito(val productos: List<Producto>) : EstadoTienda
}