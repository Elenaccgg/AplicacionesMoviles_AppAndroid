package com.ucam.petworldapplication.ui.tienda

import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto

/**
 * Filtros elegidos en la Tienda.
 *
 * Un conjunto vacío significa "sin filtrar por eso". Dentro de un grupo basta con cumplir
 * una opción (perro o gato) y entre grupos hay que cumplir las dos (perro y juguetes).
 */
data class FiltrosTienda(
    val tiposAnimal: Set<Especie> = emptySet(),
    val categorias: Set<CategoriaProducto> = emptySet()
) {
    val numeroActivos: Int
        get() = tiposAnimal.size + categorias.size

    val hayAlguno: Boolean
        get() = numeroActivos > 0

    fun cumple(producto: Producto): Boolean =
        (tiposAnimal.isEmpty() || producto.tipoAnimal == null || producto.tipoAnimal in tiposAnimal) &&
                (categorias.isEmpty() || producto.categoria in categorias)
}