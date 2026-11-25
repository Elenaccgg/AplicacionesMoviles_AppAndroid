package com.ucam.petworldapplication.ui.adopciones

import com.ucam.petworldapplication.datos.modelo.Animal

/**
 * Los estados posibles de la pantalla de animales de una protectora.
 * Solo puede darse uno a la vez, así que es imposible estar "cargando" y "con error".
 * "Sin animales" no es un estado aparte: es Exito con la lista vacía.
 */
sealed interface EstadoAnimalesProtectora {
    data object Cargando : EstadoAnimalesProtectora
    data object Error : EstadoAnimalesProtectora
    data class Exito(val animales: List<Animal>) : EstadoAnimalesProtectora
}