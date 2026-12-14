package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.local.entidades.EntidadAvisoStock

/**
 * Acceso a las suscripciones de avisos de stock de productos agotados del usuario (F6-08).
 */
interface RepositorioAvisosStock {

    /** Devuelve true si el usuario actual está suscrito al aviso de stock de este producto. */
    suspend fun estaSuscrito(idProducto: String): Boolean

    /** Suscribe al usuario actual al aviso de stock de un producto. */
    suspend fun suscribirse(idProducto: String)

    /** Elimina la suscripción del usuario actual al aviso de stock de un producto. */
    suspend fun desuscribirse(idProducto: String)

    /** Devuelve las suscripciones del usuario con sesión iniciada (para el Worker de comprobación). */
    suspend fun obtenerMisAvisos(): List<EntidadAvisoStock>

    /** Devuelve todas las suscripciones registradas en el móvil. */
    suspend fun obtenerTodosLosAvisos(): List<EntidadAvisoStock>

    /** Borra la suscripción del producto especificado para un usuario (tras notificarlo). */
    suspend fun eliminarAviso(idUsuario: String, idProducto: String)
}
