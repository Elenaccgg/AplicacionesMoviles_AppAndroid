package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.ucam.petworldapplication.datos.local.entidades.EntidadBorradorSolicitud

/**
 * Consultas sobre la tabla borradores_solicitud.
 *
 * Todas reciben el idUsuario: así una cuenta nunca lee ni borra
 * el borrador de otra que use el mismo móvil.
 */
@Dao
interface DaoBorradorSolicitud {

    // Guarda el borrador. Si ese usuario ya tenía uno para ese animal, lo sustituye:
    // así nunca hay dos borradores del mismo animal para la misma cuenta
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(borrador: EntidadBorradorSolicitud)

    // Devuelve null si ese usuario no tiene borrador para ese animal
    @Query(
        "SELECT * FROM borradores_solicitud " +
                "WHERE idUsuario = :idUsuario AND idAnimal = :idAnimal"
    )
    suspend fun obtener(idUsuario: String, idAnimal: String): EntidadBorradorSolicitud?

    // Si no hay borrador, no hace nada (no da error)
    @Query(
        "DELETE FROM borradores_solicitud " +
                "WHERE idUsuario = :idUsuario AND idAnimal = :idAnimal"
    )
    suspend fun borrar(idUsuario: String, idAnimal: String)
}