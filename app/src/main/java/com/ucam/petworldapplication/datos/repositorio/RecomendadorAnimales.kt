package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.Animal
import javax.inject.Inject

/**
 * Estrategia extensible para filtrar y ordenar animales recomendados en la pantalla de Inicio.
 */
interface RecomendadorAnimales {
    fun recomendar(animales: List<Animal>): List<Animal>
}

/**
 * Estrategia por defecto: recomienda los animales marcados como destacados y disponibles.
 */
class RecomendadorDestacados @Inject constructor() : RecomendadorAnimales {
    override fun recomendar(animales: List<Animal>): List<Animal> {
        return animales.filter { it.destacado && it.disponible }
    }
}
