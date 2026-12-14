package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import javax.inject.Inject

/**
 * Implementación con datos escritos en el código, para previews y pruebas.
 * Son datos reales de docs/datos (mismos ids). Cubre los casos que hay que probar:
 * categorías distintas, un producto agotado (stock = 0) y uno sin tipo de animal.
 *
 * @Inject constructor() permite que Hilt sepa crear esta clase.
 */
class RepositorioProductosFalso @Inject constructor() : RepositorioProductos {
    private val productos = listOf(
        Producto(
            id = "producto-01",
            nombre = "Pienso adulto para perro",
            descripcion = "Pienso completo con pollo y arroz para perros adultos. Saco de 3 kg.",
            precio = 24.9,
            categoria = CategoriaProducto.ALIMENTACION,
            tipoAnimal = Especie.PERRO,
            imagen = "https://images.unsplash.com/photo-1591946559594-8c6d3b7391eb?w=800&q=80&auto=format&fit=crop",
            stock = 40
        ),
        Producto(
            id = "producto-08",
            nombre = "Pez de peluche con catnip",
            descripcion = "Pez relleno de hierba gatera para jugar y arañar.",
            precio = 7.9,
            categoria = CategoriaProducto.JUGUETES,
            tipoAnimal = Especie.GATO,
            imagen = "https://images.unsplash.com/photo-1545249390-6bdfa286032f?w=800&q=80&auto=format&fit=crop",
            stock = 18
        ),
        Producto(
            id = "producto-12",
            nombre = "Arnés y correa para gatos",
            descripcion = "Conjunto ligero y ajustable para pasear gatos con seguridad.",
            precio = 15.95,
            categoria = CategoriaProducto.ACCESORIOS,
            tipoAnimal = Especie.GATO,
            imagen = "https://images.unsplash.com/photo-1669891286005-8e32cc879a3f?w=800&q=80&auto=format&fit=crop",
            stock = 0
        ),
        Producto(
            id = "producto-13",
            nombre = "Toalla de secado rápido",
            descripcion = "Toalla de microfibra muy absorbente, válida para perros, gatos y conejos.",
            precio = 9.9,
            categoria = CategoriaProducto.HIGIENE,
            tipoAnimal = null,
            imagen = "https://images.unsplash.com/photo-1611173622933-91942d394b04?w=800&q=80&auto=format&fit=crop",
            stock = 22
        )
    )

    override suspend fun obtenerProductos(): Result<List<Producto>> =
        Result.success(productos)

    override suspend fun obtenerProducto(idProducto: String): Result<Producto> {
        val producto = productos.firstOrNull { it.id == idProducto }
        return if (producto != null) {
            Result.success(producto)
        } else {
            Result.failure(NoSuchElementException("No existe el producto $idProducto"))
        }
    }

    // Favoritos en memoria: se pierden al cerrar la app (solo es para pruebas y previews)
    private val idsFavoritos = MutableStateFlow<Set<String>>(emptySet())

    override fun observarEsFavorito(idProducto: String): Flow<Boolean> =
        idsFavoritos.map { idProducto in it }

    override suspend fun marcarFavorito(idProducto: String, esFavorito: Boolean) {
        idsFavoritos.update { ids -> if (esFavorito) ids + idProducto else ids - idProducto }
    }

    override fun observarFavoritos(): Flow<List<Producto>> =
        idsFavoritos.map { ids -> productos.filter { it.id in ids } }
}