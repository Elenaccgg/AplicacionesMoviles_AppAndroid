package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud

/**
 * Acceso a las solicitudes de adopción del usuario con sesión iniciada.
 * Las usan el cuestionario (crear y editar) y «Mis solicitudes» (listar y cancelar).
 */
interface RepositorioSolicitudes {

    /**
     * Crea una solicitud pendiente para [idAnimal]. Antes comprueba que el usuario
     * no tenga ya una pendiente para ese animal.
     */
    suspend fun crearSolicitud(
        idAnimal: String,
        idProtectora: String,
        respuestas: RespuestasSolicitud
    ): ResultadoEnvioSolicitud

    /**
     * Devuelve las solicitudes del usuario, de la más reciente a la más antigua.
     * Falla si no hay sesión o no se pueden leer los datos.
     */
    suspend fun obtenerMisSolicitudes(): Result<List<Solicitud>>

    /** Devuelve una solicitud del usuario, para rellenar el cuestionario al editarla (F5-06). */
    suspend fun obtenerSolicitud(idSolicitud: String): Result<Solicitud>

    /** Cambia las respuestas de una solicitud, solo si sigue pendiente (F5-06). */
    suspend fun actualizarRespuestas(
        idSolicitud: String,
        respuestas: RespuestasSolicitud
    ): ResultadoCambioSolicitud

    /**
     * Marca la solicitud como cancelada, solo si sigue pendiente (F5-06).
     * No se borra el documento: así se conserva en el historial.
     */
    suspend fun cancelarSolicitud(idSolicitud: String): ResultadoCambioSolicitud
}