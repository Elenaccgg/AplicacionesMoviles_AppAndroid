package com.ucam.petworldapplication.datos.repositorio

/**
 * Lo que puede pasar al modificar o anular una visita (F5-08).
 * Sigue el mismo patrón que ResultadoCambioSolicitud (F5-06).
 */
sealed interface ResultadoCambioVisita {
    /** El cambio se ha guardado en Firestore. */
    data object Hecho : ResultadoCambioVisita

    /** La visita ya no se puede cambiar: ya ha pasado o ya estaba anulada. */
    data object NoModificable : ResultadoCambioVisita

    /** No hay conexión: no se cambia nada. */
    data object SinConexion : ResultadoCambioVisita

    /** Cualquier otro fallo (sesión caducada, la visita no existe, reglas de Firestore...). */
    data object Error : ResultadoCambioVisita
}