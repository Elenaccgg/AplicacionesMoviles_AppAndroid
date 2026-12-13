package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.Producto
import kotlinx.coroutines.flow.Flow

/**
 * Contrato para obtener los productos de la tienda.
 *
 * Igual que RepositorioAnimales: las funciones son suspend (se esperan sin bloquear
 * la pantalla) y devuelven Result, para que un fallo llegue al ViewModel como valor
 * y no cierre la app.
 */
interface RepositorioProductos {
    /**
     * Devuelve todos los productos, también los agotados (stock = 0).
     * Decidir qué hacer con un producto agotado es cosa de la pantalla o del aviso de stock.
     * Falla solo si no se pueden leer los datos.
     */
    suspend fun obtenerProductos(): Result<List<Producto>>

    /**
     * Devuelve un producto por su id, para abrir su detalle.
     * Falla si el producto no existe o si no se pueden leer los datos.
     */
    suspend fun obtenerProducto(idProducto: String): Result<Producto>

    // ---------- Favoritos ----------
    // Se guardan en Room con el idUsuario de la sesión: cada cuenta tiene los suyos.
    // El repositorio pone el idUsuario, así que el ViewModel no tiene que saberlo.

    /**
     * true si el producto es favorito del usuario con sesión iniciada.
     * Es un Flow: emite un valor nuevo cada vez que se marca o desmarca.
     * Sin sesión, emite false.
     */
    fun observarEsFavorito(idProducto: String): Flow<Boolean>

    /**
     * Marca (esFavorito = true) o desmarca (false) un producto como favorito.
     * Sin sesión, no hace nada.
     */
    suspend fun marcarFavorito(idProducto: String, esFavorito: Boolean)

    /**
     * Favoritos del usuario con sesión iniciada, primero los más recientes.
     * Es un Flow: al desmarcar uno, emite la lista sin él.
     * Sin sesión, emite una lista vacía.
     */
    fun observarFavoritos(): Flow<List<Producto>>
}