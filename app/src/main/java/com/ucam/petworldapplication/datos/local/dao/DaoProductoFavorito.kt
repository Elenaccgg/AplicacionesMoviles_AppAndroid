package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ucam.petworldapplication.datos.local.entidades.EntidadCacheProducto
import com.ucam.petworldapplication.datos.local.entidades.EntidadProductoFavorito
import kotlinx.coroutines.flow.Flow

/**
 * Consultas sobre la tabla productos_favoritos.
 *
 * Todas reciben el idUsuario: así una cuenta nunca ve ni toca
 * los favoritos de otra que use el mismo móvil.
 */
@Dao
interface DaoProductoFavorito {

    // Marca un favorito. Si ya estaba marcado, no hace nada (IGNORE),
    // así se conserva la fecha en que se marcó la primera vez
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun anadir(favorito: EntidadProductoFavorito)

    // Desmarca un favorito. Si no estaba, no hace nada (no da error)
    @Query(
        "DELETE FROM productos_favoritos " +
                "WHERE idUsuario = :idUsuario AND idProducto = :idProducto"
    )
    suspend fun quitar(idUsuario: String, idProducto: String)

    // true si ese producto es favorito de ese usuario.
    // Devuelve un Flow: avisa solo cada vez que cambia (para pintar el corazón)
    @Query(
        "SELECT EXISTS(SELECT 1 FROM productos_favoritos " +
                "WHERE idUsuario = :idUsuario AND idProducto = :idProducto)"
    )
    fun observarEsFavorito(idUsuario: String, idProducto: String): Flow<Boolean>

    // Productos favoritos de ese usuario, con todos sus datos, primero los más recientes.
    // Junta las dos tablas (JOIN): qué productos son favoritos sale de productos_favoritos,
    // y sus datos (nombre, precio, imagen...) de cache_productos.
    // Room vigila las dos tablas: si cambia cualquiera de ellas, el Flow emite la lista nueva
    @Query(
        "SELECT p.* FROM cache_productos p " +
                "INNER JOIN productos_favoritos f ON p.id = f.idProducto " +
                "WHERE f.idUsuario = :idUsuario " +
                "ORDER BY f.fechaGuardado DESC"
    )
    fun observarProductosFavoritos(idUsuario: String): Flow<List<EntidadCacheProducto>>
}