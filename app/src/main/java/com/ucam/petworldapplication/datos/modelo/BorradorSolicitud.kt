package com.ucam.petworldapplication.datos.modelo

/**
 * Respuestas a medio rellenar del cuestionario de solicitud de un animal (F5-03).
 *
 * Se diferencia de RespuestasSolicitud en que las preguntas de opción pueden ser null:
 * un borrador puede estar incompleto y una solicitud enviada no.
 * No lleva idUsuario: el repositorio lo añade con el usuario que tiene la sesión iniciada.
 */
data class BorradorSolicitud(
    val idAnimal: String,
    val tipoVivienda: TipoVivienda? = null,
    val tieneJardinOTerraza: Boolean? = null,
    val esAlquiler: Boolean? = null,
    val experienciaPrevia: String = "",
    val otrosAnimales: String = "",
    val horario: String = "",
    val motivo: String = "",
    // Rutas de las fotos del hogar guardadas en el móvil. Las rellenará la F5-04
    val rutasFotosHogar: List<String> = emptyList()
) {
    // true si no hay nada contestado: un borrador así no hace falta guardarlo
    val estaVacio: Boolean
        get() = tipoVivienda == null &&
                tieneJardinOTerraza == null &&
                esAlquiler == null &&
                experienciaPrevia.isBlank() &&
                otrosAnimales.isBlank() &&
                horario.isBlank() &&
                motivo.isBlank() &&
                rutasFotosHogar.isEmpty()
}