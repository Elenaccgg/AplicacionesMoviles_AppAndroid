package com.ucam.petworldapplication.datos.modelo

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.Exclude
import com.google.firebase.firestore.ServerTimestamp

/**
 * Solicitud de adopción de un animal, guardada en la colección `solicitudes`.
 *
 * - [id] lo rellena Firestore al leer el documento (@DocumentId) y no se guarda como campo.
 * - [idProtectora] se guarda para mostrar la protectora en «Mis solicitudes» sin otra consulta.
 * - [fechaCreacion] la pone el servidor al crear el documento (@ServerTimestamp).
 */
data class Solicitud(
    @DocumentId val id: String = "",
    val idUsuario: String = "",
    val idAnimal: String = "",
    val idProtectora: String = "",
    val respuestas: RespuestasSolicitud = RespuestasSolicitud(),
    val estado: EstadoSolicitud = EstadoSolicitud.PENDIENTE,
    @ServerTimestamp val fechaCreacion: Timestamp? = null
) {
    /** Solo se pueden editar o cancelar las solicitudes pendientes (F5-06). No se guarda en Firestore. */
    @get:Exclude
    val sePuedeModificar: Boolean
        get() = estado == EstadoSolicitud.PENDIENTE
}