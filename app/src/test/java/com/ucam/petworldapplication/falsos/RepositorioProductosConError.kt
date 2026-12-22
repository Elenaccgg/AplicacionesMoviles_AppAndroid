package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/**
 * Repositorio de productos que siempre falla al cargar, como si no hubiera conexión
 * ni nada guardado en el móvil (F7-03).
 * Para los casos con datos se usa RepositorioProductosFalso, que ya está en el código de la app.
 */
class RepositorioProductosConError : RepositorioProductos {

    private val error = Exception("Sin conexión")

    override suspend fun obtenerProductos(): Result<List<Producto>> = Result.failure(error)

    override suspend fun obtenerProducto(idProducto: String): Result<Producto> =
        Result.failure(error)

    // Los favoritos no se prueban con este repositorio: siempre están vacíos
    override fun observarEsFavorito(idProducto: String): Flow<Boolean> = flowOf(false)

    override suspend fun marcarFavorito(idProducto: String, esFavorito: Boolean) = Unit

    override fun observarFavoritos(): Flow<List<Producto>> = flowOf(emptyList())
}