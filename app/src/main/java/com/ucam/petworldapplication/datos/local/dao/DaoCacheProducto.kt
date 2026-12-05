package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ucam.petworldapplication.datos.local.entidades.EntidadCacheProducto

/**
 * Consultas sobre la tabla cache_productos.
 *
 * Room genera el código de estas funciones al compilar. Todas son suspend:
 * Room no deja usar la base de datos en el hilo de la pantalla, para no congelarla.
 */
@Dao
interface DaoCacheProducto {

    // ---------- Guardar ----------

    // Inserta los productos. Si ya hay uno con el mismo id, lo sustituye por el nuevo
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(productos: List<EntidadCacheProducto>)

    @Query("DELETE FROM cache_productos")
    suspend fun borrarTodos()

    // ---------- Reemplazar ----------

    // Deja en la caché exactamente los productos recién descargados.
    // Así desaparecen los que se hayan quitado de la tienda
    @Transaction
    suspend fun reemplazarTodos(productos: List<EntidadCacheProducto>) {
        borrarTodos()
        guardar(productos)
    }

    // ---------- Consultar ----------

    // Ordenados por id, igual que los devuelve Firestore, para que la tienda
    // se vea en el mismo orden con y sin conexión
    @Query("SELECT * FROM cache_productos ORDER BY id")
    suspend fun obtenerTodos(): List<EntidadCacheProducto>

    // Devuelve null si ese producto no está guardado
    @Query("SELECT * FROM cache_productos WHERE id = :idProducto")
    suspend fun obtenerPorId(idProducto: String): EntidadCacheProducto?
}