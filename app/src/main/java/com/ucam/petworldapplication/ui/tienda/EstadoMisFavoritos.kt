package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.modelo.Producto

/** Estados posibles de la pantalla «Mis favoritos» (F6-06). */
sealed interface EstadoMisFavoritos {
    data object Cargando : EstadoMisFavoritos
    data object Error : EstadoMisFavoritos

    /**
     * Los favoritos del usuario, primero los más recientes.
     * Si la lista está vacía, la pantalla muestra el estado vacío.
     */
    data class Exito(val productos: List<Producto>) : EstadoMisFavoritos
}