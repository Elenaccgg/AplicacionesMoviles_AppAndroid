package com.ucam.petworldapplication.datos.repositorio

/**
 * Lo que puede pasar al editar o cancelar una solicitud (F5-06).
 * Igual que ResultadoEnvioSolicitud, la pantalla muestra un mensaje distinto en cada caso.
 */
sealed interface ResultadoCambioSolicitud {
    /** El cambio se ha guardado en Firestore. */
    data object Hecho : ResultadoCambioSolicitud

    /** La solicitud ya no está pendiente (la protectora la ha aceptado o rechazado, o ya se canceló). */
    data object NoModificable : ResultadoCambioSolicitud

    /** No hay conexión: no se cambia nada. */
    data object SinConexion : ResultadoCambioSolicitud

    /** Cualquier otro fallo (sesión caducada, la solicitud no existe, reglas de Firestore...). */
    data object Error : ResultadoCambioSolicitud
}