package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ucam.petworldapplication.datos.local.entidades.EntidadAvisoStock

/**
 * Consultas sobre la tabla avisos_stock (F6-08).
 * Todas las consultas de usuario reciben idUsuario para aislamiento de cuentas.
 */
@Dao
interface DaoAvisoStock {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(aviso: EntidadAvisoStock)

    @Query("DELETE FROM avisos_stock WHERE idUsuario = :idUsuario AND idProducto = :idProducto")
    suspend fun borrar(idUsuario: String, idProducto: String)

    @Query("SELECT EXISTS(SELECT 1 FROM avisos_stock WHERE idUsuario = :idUsuario AND idProducto = :idProducto)")
    suspend fun estaSuscrito(idUsuario: String, idProducto: String): Boolean

    @Query("SELECT * FROM avisos_stock WHERE idUsuario = :idUsuario")
    suspend fun obtenerPorUsuario(idUsuario: String): List<EntidadAvisoStock>

    // true si queda algún aviso en el móvil, de cualquier cuenta
    @Query("SELECT EXISTS(SELECT 1 FROM avisos_stock)")
    suspend fun quedanAvisos(): Boolean
}
