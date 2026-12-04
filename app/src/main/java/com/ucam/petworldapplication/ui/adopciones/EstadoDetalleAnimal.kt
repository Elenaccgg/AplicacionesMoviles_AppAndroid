package com.ucam.petworldapplication.ui.adopciones

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora

/**
 * Estados posibles de la pantalla de detalle de un animal.
 */
sealed interface EstadoDetalleAnimal {
    data object Cargando : EstadoDetalleAnimal
    data object Error : EstadoDetalleAnimal
    data object NoEncontrado : EstadoDetalleAnimal
    data class Exito(
        val animal: Animal,
        val protectora: Protectora? = null
    ) : EstadoDetalleAnimal
}
