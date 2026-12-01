package com.ucam.petworldapplication.ui.adopciones

import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Tamano

/** Rangos de edad del filtro, calculados a partir de edadMeses. */
enum class RangoEdad {
    CACHORRO, // menos de 1 año
    ADULTO,   // de 1 a 7 años
    SENIOR;   // 8 años o más

    companion object {
        fun de(edadMeses: Int): RangoEdad = when {
            edadMeses < 12 -> CACHORRO
            edadMeses < 96 -> ADULTO
            else -> SENIOR
        }
    }
}

/**
 * Filtros elegidos en la pantalla de animales de una protectora.
 *
 * Un conjunto vacío significa "sin filtrar por eso". Dentro de un mismo grupo basta con
 * cumplir una opción (perro o gato) y entre grupos hay que cumplirlas todas (perro y pequeño).
 */
data class FiltrosAdopcion(
    val especies: Set<Especie> = emptySet(),
    val tamanos: Set<Tamano> = emptySet(),
    val edades: Set<RangoEdad> = emptySet()
) {
    val numeroActivos: Int
        get() = especies.size + tamanos.size + edades.size

    val hayAlguno: Boolean
        get() = numeroActivos > 0

    fun cumple(animal: Animal): Boolean =
        (especies.isEmpty() || animal.especie in especies) &&
                (tamanos.isEmpty() || animal.tamano in tamanos) &&
                (edades.isEmpty() || RangoEdad.de(animal.edadMeses) in edades)
}

/** Añade la opción si no estaba y la quita si ya estaba (como pulsar un chip). */
fun <T> Set<T>.alternar(opcion: T): Set<T> =
    if (opcion in this) this - opcion else this + opcion