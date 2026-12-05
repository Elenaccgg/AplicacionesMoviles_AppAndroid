package com.ucam.petworldapplication.ui.inicio

import com.ucam.petworldapplication.datos.modelo.Animal

/**
 * Estados posibles de la pantalla de Inicio.
 */
sealed interface EstadoInicio {
    data object Cargando : EstadoInicio
    data object Error : EstadoInicio
    data class Exito(val recomendados: List<Animal>) : EstadoInicio
}
