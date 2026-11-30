package com.ucam.petworldapplication.datos.modelo

/**
 * Respuestas del cuestionario de adopción.
 * Todas las propiedades tienen valor por defecto para que Firestore pueda leerlas con toObject.
 */
data class RespuestasSolicitud(
    val tipoVivienda: TipoVivienda = TipoVivienda.PISO,
    val tieneJardinOTerraza: Boolean = false,
    val esAlquiler: Boolean = false,
    val experienciaPrevia: String = "",
    val otrosAnimales: String = "",
    val horario: String = "",
    val motivo: String = ""
)