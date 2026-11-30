package com.ucam.petworldapplication.datos.modelo

/**
 * Estados posibles de una reserva de visita a una protectora.
 * Anular una visita no la borra de la base de datos, sino que cambia su estado a CANCELADA.
 */
enum class EstadoVisita {
    PROGRAMADA,
    CANCELADA
}
