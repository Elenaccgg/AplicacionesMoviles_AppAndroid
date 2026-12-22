package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud
import com.ucam.petworldapplication.datos.repositorio.RepositorioBorradores

/**
 * Borradores de solicitud guardados en memoria, uno por animal (F7-03).
 * [borradores] es público para comprobar en la prueba qué se ha guardado.
 */
class RepositorioBorradoresFalso(
    vararg borradoresIniciales: BorradorSolicitud
) : RepositorioBorradores {

    val borradores = borradoresIniciales.associateBy { it.idAnimal }.toMutableMap()

    override suspend fun obtenerBorrador(idAnimal: String): BorradorSolicitud? = borradores[idAnimal]

    override suspend fun guardarBorrador(borrador: BorradorSolicitud) {
        borradores[borrador.idAnimal] = borrador
    }

    override suspend fun borrarBorrador(idAnimal: String) {
        borradores.remove(idAnimal)
    }
}