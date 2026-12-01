package com.ucam.petworldapplication.ui.adopciones

import com.ucam.petworldapplication.datos.modelo.Animal

/**
 * Los estados posibles de la pantalla de animales de una protectora.
 * Solo puede darse uno a la vez, así que es imposible estar "cargando" y "con error".
 */
sealed interface EstadoAnimalesProtectora {
    data object Cargando : EstadoAnimalesProtectora
    data object Error : EstadoAnimalesProtectora

    /**
     * Los animales ya cargados.
     * - [animales]: los que cumplen los filtros (todos, si no hay ninguno activo).
     * - [protectoraSinAnimales]: la protectora no tiene ningún animal disponible. Sirve para
     *   distinguir "no hay animales" de "ninguno cumple los filtros".
     */
    data class Exito(
        val animales: List<Animal>,
        val filtros: FiltrosAdopcion = FiltrosAdopcion(),
        val protectoraSinAnimales: Boolean = animales.isEmpty()
    ) : EstadoAnimalesProtectora
}