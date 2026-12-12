package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ucam.petworldapplication.datos.local.entidades.EntidadFotosSolicitud

/**
 * Consultas sobre la tabla fotos_solicitud (F5-04).
 * Todas reciben el idUsuario, igual que DaoBorradorSolicitud.
 */
@Dao
interface DaoFotosSolicitud {

    // Si la solicitud ya tenía fotos guardadas, se sustituyen por las nuevas
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(fotos: EntidadFotosSolicitud)

    // Devuelve null si esa solicitud no tiene fotos guardadas en este móvil
    @Query(
        "SELECT * FROM fotos_solicitud " +
                "WHERE idUsuario = :idUsuario AND idSolicitud = :idSolicitud"
    )
    suspend fun obtener(idUsuario: String, idSolicitud: String): EntidadFotosSolicitud?
}