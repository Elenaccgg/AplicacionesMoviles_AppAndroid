package com.ucam.petworldapplication.datos.modelo

import com.google.firebase.Timestamp
import com.google.firebase.firestore.ServerTimestamp

/**
 * Modelo de datos para las reservas de visitas a protectoras.
 * Todos los campos tienen valores por defecto para permitir la deserialización de Firestore con toObject<Visita>().
 */
data class Visita(
    val id: String = "",
    val idUsuario: String = "",
    val idAnimal: String = "",
    val idProtectora: String = "",
    val fechaHora: Timestamp? = null,
    val estado: EstadoVisita = EstadoVisita.PROGRAMADA,
    @ServerTimestamp val fechaCreacion: Timestamp? = null
) {
    /**
     * Indica si la fecha y hora programada de la visita ya ha transcurrido.
     */
    val esPasada: Boolean
        get() = fechaHora?.let { it.seconds < (System.currentTimeMillis() / 1000) } == true
}
