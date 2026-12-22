package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioSolicitud
import com.ucam.petworldapplication.datos.repositorio.ResultadoEnvioSolicitud

/**
 * Solicitudes de adopción guardadas en memoria, para un único usuario (F7-03).
 *
 * Se comporta como el de Firestore: no deja enviar una segunda solicitud pendiente para el
 * mismo animal y solo deja editar o cancelar las pendientes.
 * - [sinConexion]: todas las operaciones fallan como si no hubiera red.
 * - [solicitudes]: lo que hay guardado, para comprobarlo después en la prueba.
 */
class RepositorioSolicitudesFalso(
    solicitudesIniciales: List<Solicitud> = emptyList(),
    var sinConexion: Boolean = false
) : RepositorioSolicitudes {

    val solicitudes = solicitudesIniciales.toMutableList()

    override suspend fun crearSolicitud(
        idAnimal: String,
        idProtectora: String,
        respuestas: RespuestasSolicitud
    ): ResultadoEnvioSolicitud {
        if (sinConexion) return ResultadoEnvioSolicitud.SinConexion
        val yaPendiente = solicitudes.any {
            it.idAnimal == idAnimal && it.estado == EstadoSolicitud.PENDIENTE
        }
        if (yaPendiente) return ResultadoEnvioSolicitud.YaPendiente

        val nueva = Solicitud(
            id = "solicitud-${solicitudes.size + 1}",
            idUsuario = "usuario-prueba",
            idAnimal = idAnimal,
            idProtectora = idProtectora,
            respuestas = respuestas
        )
        solicitudes.add(nueva)
        return ResultadoEnvioSolicitud.Enviada(nueva.id)
    }

    override suspend fun obtenerMisSolicitudes(): Result<List<Solicitud>> =
        if (sinConexion) Result.failure(Exception("Sin conexión")) else Result.success(solicitudes.toList())

    override suspend fun obtenerSolicitud(idSolicitud: String): Result<Solicitud> {
        if (sinConexion) return Result.failure(Exception("Sin conexión"))
        val solicitud = solicitudes.firstOrNull { it.id == idSolicitud }
            ?: return Result.failure(NoSuchElementException("No existe la solicitud $idSolicitud"))
        return Result.success(solicitud)
    }

    override suspend fun actualizarRespuestas(
        idSolicitud: String,
        respuestas: RespuestasSolicitud
    ): ResultadoCambioSolicitud = cambiar(idSolicitud) { it.copy(respuestas = respuestas) }

    override suspend fun cancelarSolicitud(idSolicitud: String): ResultadoCambioSolicitud =
        cambiar(idSolicitud) { it.copy(estado = EstadoSolicitud.CANCELADA) }

    // Igual que la transacción de Firestore: solo cambia la solicitud si sigue pendiente
    private fun cambiar(idSolicitud: String, cambio: (Solicitud) -> Solicitud): ResultadoCambioSolicitud {
        if (sinConexion) return ResultadoCambioSolicitud.SinConexion
        val indice = solicitudes.indexOfFirst { it.id == idSolicitud }
        if (indice == -1) return ResultadoCambioSolicitud.Error
        if (!solicitudes[indice].sePuedeModificar) return ResultadoCambioSolicitud.NoModificable
        solicitudes[indice] = cambio(solicitudes[indice])
        return ResultadoCambioSolicitud.Hecho
    }
}