package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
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

    // Ids de los favoritos de ese usuario, primero los más recientes.
    // También es Flow: al desmarcar uno, la lista de «Mis favoritos» se actualiza sola
    @Query(
        "SELECT idProducto FROM productos_favoritos " +
                "WHERE idUsuario = :idUsuario ORDER BY fechaGuardado DESC"
    )
    fun observarIdsFavoritos(idUsuario: String): Flow<List<String>>
}