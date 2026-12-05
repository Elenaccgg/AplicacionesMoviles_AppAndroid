package com.ucam.petworldapplication.datos.recomendaciones

import com.ucam.petworldapplication.datos.modelo.Animal
import javax.inject.Inject

/**
 * Estrategia extensible para filtrar y ordenar animales recomendados en la pantalla de Inicio.
 *
 * Implementa el patrón Estrategia (*Strategy Pattern*): permite que los criterios de recomendación
 * (destacados, recién llegados, mayor tiempo en refugio) puedan intercambiarse sin modificar la UI ni el ViewModel.
 */
interface RecomendadorAnimales {
    fun recomendar(animales: List<Animal>): List<Animal>
}

/**
 * Estrategia por defecto: recomienda los animales marcados como destacados y disponibles.
 * Nota: `obtenerAnimalesDestacados()` del repositorio ya filtra por destacado y disponible;
 * esta clase encapsula el criterio dentro de la estrategia de recomendaciones para mantener
 * el principio de responsabilidad única y permitir futuros cambios de algoritmo.
 */
class RecomendadorDestacados @Inject constructor() : RecomendadorAnimales {
    override fun recomendar(animales: List<Animal>): List<Animal> {
        return animales.filter { it.destacado && it.disponible }
    }
}
