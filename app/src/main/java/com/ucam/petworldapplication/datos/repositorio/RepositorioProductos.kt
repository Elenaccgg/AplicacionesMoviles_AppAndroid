package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.Producto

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
}