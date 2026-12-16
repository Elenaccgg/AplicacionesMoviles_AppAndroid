package com.ucam.petworldapplication.ui.inicio

import com.google.firebase.Timestamp
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Producto

/**
 * Estado de la pantalla de Inicio (F7-12).
 *
 * Solo los animales recomendados son imprescindibles: si fallan, se muestra el error con
 * «Reintentar». El nombre, los productos y la próxima visita son extras: si no cargan,
 * esa parte no aparece y el resto de la pantalla se ve igual.
 */
data class EstadoInicio(
    val cargando: Boolean = true,
    val error: Boolean = false,
    val recomendados: List<Animal> = emptyList(),
    // Nombre del usuario para el saludo. null mientras carga o si falla: se saluda sin nombre
    val nombre: String? = null,
    // Productos con stock para la sección «Productos destacados»
    val productosDestacados: List<Producto> = emptyList(),
    val idsFavoritos: Set<String> = emptySet(),
    // La visita programada más cercana, o null si no hay ninguna
    val proximaVisita: ProximaVisita? = null
)

/** Lo que se muestra de la próxima visita. Los nombres son null si no se han podido cargar. */
data class ProximaVisita(
    val fechaHora: Timestamp,
    val nombreAnimal: String?,
    val nombreProtectora: String?
)