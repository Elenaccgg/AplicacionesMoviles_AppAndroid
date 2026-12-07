package com.ucam.petworldapplication.datos.repositorio

/**
 * Lo que puede pasar al reservar una visita a una protectora (F5-07).
 */
sealed interface ResultadoEnvioVisita {
    /** Creada en Firestore. [idVisita] es el id del documento nuevo. */
    data class Creada(val idVisita: String) : ResultadoEnvioVisita

    /** No hay conexión: no se envía nada. */
    data object SinConexion : ResultadoEnvioVisita

    /** Cualquier otro fallo (sesión caducada, error de servidor...). */
    data object Error : ResultadoEnvioVisita
}
