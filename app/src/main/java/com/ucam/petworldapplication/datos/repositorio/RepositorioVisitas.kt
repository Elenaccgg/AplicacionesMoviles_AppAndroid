package com.ucam.petworldapplication.datos.repositorio

import com.google.firebase.Timestamp
import com.ucam.petworldapplication.datos.modelo.Visita

/**
 * Acceso a las reservas de visitas a protectoras del usuario con sesión iniciada.
 * Las usan la reserva (F5-07) y «Mis visitas» (F5-12).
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
}