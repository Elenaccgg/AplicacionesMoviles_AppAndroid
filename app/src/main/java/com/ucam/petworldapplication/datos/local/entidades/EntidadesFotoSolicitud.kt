package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity

/**
 * Fotos del hogar de una solicitud ya enviada (tabla fotos_solicitud, F5-04).
 *
 * Las fotos no se suben a Firestore (haría falta Firebase Storage, que puede exigir
 * el plan de pago), así que sus rutas se guardan aquí, en el móvil, para volver a
 * verlas al editar la solicitud. Mientras se rellena el cuestionario, van en el borrador.
 *
 * La clave es la pareja idUsuario + idSolicitud, para que dos cuentas no se mezclen.
 */
@Entity(
    tableName = "fotos_solicitud",
    primaryKeys = ["idUsuario", "idSolicitud"]
)
data class EntidadFotosSolicitud(
    val idUsuario: String,
    val idSolicitud: String,
    // Se guarda como un solo texto con el conversor de las fotos
    val rutasFotos: List<String>
)