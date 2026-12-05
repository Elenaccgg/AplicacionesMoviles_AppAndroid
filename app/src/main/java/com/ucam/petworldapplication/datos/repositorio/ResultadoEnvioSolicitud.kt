package com.ucam.petworldapplication.datos.repositorio

/**
 * Lo que puede pasar al enviar una solicitud de adopción.
 * Se usa en vez de Result porque la pantalla muestra un mensaje distinto en cada caso.
 */
sealed interface ResultadoEnvioSolicitud {
    /** Guardada en Firestore. [idSolicitud] es el id del documento nuevo. */
    data class Enviada(val idSolicitud: String) : ResultadoEnvioSolicitud

    /** El usuario ya tiene una solicitud pendiente para ese animal: no se crea otra. */
    data object YaPendiente : ResultadoEnvioSolicitud

    /** No hay conexión: no se envía nada, para no dejar al usuario esperando. */
    data object SinConexion : ResultadoEnvioSolicitud

    /** Cualquier otro fallo (sesión caducada, reglas de Firestore...). */
    data object Error : ResultadoEnvioSolicitud
}