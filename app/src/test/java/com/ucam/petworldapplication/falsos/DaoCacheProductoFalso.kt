package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.entidades.EntidadCacheProducto

/**
 * Tabla cache_productos en memoria, para probar la caché sin una base de datos real (F7-03).
 * Con [falla] = true, todas las operaciones dan error, como si Room estuviera roto.
 * reemplazarTodos no se escribe aquí: se usa el de DaoCacheProducto (borrar y guardar).
 */
class DaoCacheProductoFalso(
    private val falla: Boolean = false
) : DaoCacheProducto {

    // La clave es el id, así que guardar un producto repetido lo sustituye, como en Room
    private val tabla = mutableMapOf<String, EntidadCacheProducto>()

    override suspend fun guardar(productos: List<EntidadCacheProducto>) {
        comprobarFallo()
        productos.forEach { tabla[it.id] = it }
    }

    override suspend fun borrarTodos() {
        comprobarFallo()
        tabla.clear()
    }

    override suspend fun obtenerTodos(): List<EntidadCacheProducto> {
        comprobarFallo()
        return tabla.values.sortedBy { it.id }
    }

    override suspend fun obtenerPorId(idProducto: String): EntidadCacheProducto? {
        comprobarFallo()
        return tabla[idProducto]
    }

    private fun comprobarFallo() {
        if (falla) throw IllegalStateException("Room no funciona")
    }
}