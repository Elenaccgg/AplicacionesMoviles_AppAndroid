package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud

/**
 * Último estado conocido de cada solicitud del usuario, guardado en el móvil (F6-09).
 *
 * Lo usa WorkerAvisosSolicitudes para saber si la protectora ha cambiado el estado
 * desde la última comprobación. Cada cuenta tiene sus propios estados.
 */
interface RepositorioEstadosSolicitudes {

    /**
     * Estados guardados (id de la solicitud -> estado), o null si todavía no se ha
     * guardado nada para este usuario o no hay sesión.
     */
    suspend fun obtenerEstadosConocidos(): Map<String, EstadoSolicitud>?

    /** Sustituye los estados guardados por [estados]. */
    suspend fun guardarEstados(estados: Map<String, EstadoSolicitud>)
}