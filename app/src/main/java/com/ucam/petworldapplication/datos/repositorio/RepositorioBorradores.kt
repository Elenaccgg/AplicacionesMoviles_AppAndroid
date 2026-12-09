package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud

/**
 * Borradores del cuestionario de solicitud del usuario con sesión iniciada (F5-03).
 * Cada cuenta tiene como mucho un borrador por animal.
 *
 * Un borrador no es imprescindible: si algo falla, estas funciones no dan error,
 * se comportan como si no hubiera borrador y el cuestionario sigue funcionando.
 */
interface RepositorioBorradores {

    // Devuelve el borrador de ese animal, o null si no hay (o no hay sesión)
    suspend fun obtenerBorrador(idAnimal: String): BorradorSolicitud?

    // Guarda el borrador, sustituyendo al anterior de ese animal.
    // Si está vacío, borra el que hubiera: así no quedan borradores en blanco
    suspend fun guardarBorrador(borrador: BorradorSolicitud)

    // Borra el borrador de ese animal, por ejemplo al enviar la solicitud
    suspend fun borrarBorrador(idAnimal: String)
}