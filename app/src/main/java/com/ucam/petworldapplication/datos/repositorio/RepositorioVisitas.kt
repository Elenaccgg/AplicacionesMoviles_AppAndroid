package com.ucam.petworldapplication.datos.repositorio

import com.google.firebase.Timestamp
import com.ucam.petworldapplication.datos.modelo.Visita

/**
 * Acceso a las reservas de visitas a protectoras del usuario con sesión iniciada.
 * Las usan la reserva (F5-07), «Mis visitas» (F5-12) y su modificación y anulación (F5-08).
 */
interface RepositorioVisitas {

    /**
     * Crea una reserva de visita programada para [idAnimal] en la protectora [idProtectora].
     * Falla si no hay sesión iniciada o si ocurre un problema de conexión.
     */
    suspend fun crearVisita(
        idAnimal: String,
        idProtectora: String,
        fechaHora: Timestamp
    ): ResultadoEnvioVisita

    /**
     * Devuelve todas las visitas del usuario (programadas, pasadas y anuladas), sin ordenar.
     * Falla si no hay sesión o no se pueden leer los datos (F5-12).
     */
    suspend fun obtenerMisVisitas(): Result<List<Visita>>

    /**
     * Lee una visita del usuario directamente del servidor, para modificarla con sus datos reales (F5-08).
     * Falla si no existe, no es suya o no hay conexión.
     */
    suspend fun obtenerVisita(idVisita: String): Result<Visita>

    /** Cambia la fecha y hora de una visita, solo si sigue programada y no ha pasado (F5-08). */
    suspend fun cambiarFechaHora(idVisita: String, fechaHora: Timestamp): ResultadoCambioVisita

    /**
     * Anula una visita, solo si sigue programada y no ha pasado (F5-08).
     * No se borra: su estado pasa a CANCELADA y sigue en la lista como anulada.
     */
    suspend fun anularVisita(idVisita: String): ResultadoCambioVisita
}