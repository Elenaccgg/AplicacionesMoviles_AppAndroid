package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud

/**
 * Acceso a las solicitudes de adopción del usuario con sesión iniciada.
 * «Mis solicitudes» (F5-09) y editar y cancelar (F5-06) añadirán aquí sus funciones.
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
}