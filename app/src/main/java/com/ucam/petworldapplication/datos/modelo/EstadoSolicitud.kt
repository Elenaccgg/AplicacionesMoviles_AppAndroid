package com.ucam.petworldapplication.datos.modelo

    /**
     * Estado de una solicitud de adopción.
     * La protectora lo cambia a mano desde la consola de Firestore (ACEPTADA o RECHAZADA).
     * Cancelar no borra el documento: lo marca como CANCELADA para conservar el historial.
     */
    enum class EstadoSolicitud {
        PENDIENTE,
        ACEPTADA,
        RECHAZADA,
        CANCELADA
    }
