package com.ucam.petworldapplication.datos.repositorio

import com.google.firebase.Timestamp

/**
 * Acceso a las reservas de visitas a protectoras (Fase 5).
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
}
