package com.ucam.petworldapplication.datos.repositorio

import android.net.Uri

/**
 * Fotos del hogar del cuestionario de solicitud (F5-04).
 *
 * Los archivos los gestiona AlmacenFotos (el mismo que la foto de perfil). Este repositorio
 * añade lo propio de las solicitudes: recordar qué fotos tiene cada solicitud enviada.
 * Las fotos solo quedan en el móvil: no se suben a Firestore.
 */
interface RepositorioFotosHogar {

    /** Uri donde la app de cámara guardará la foto. */
    fun crearUriParaCamara(): Uri

    /** Copia la foto a la carpeta privada de la app y devuelve su ruta, o null si falla. */
    suspend fun copiarFoto(uri: Uri): String?

    /** Borra el archivo de una foto. */
    suspend fun borrarFoto(ruta: String)

    /** Devuelve solo las rutas cuyo archivo sigue en el móvil. */
    suspend fun filtrarExistentes(rutas: List<String>): List<String>

    /** Rutas de las fotos de una solicitud enviada. Lista vacía si no tiene. */
    suspend fun obtenerFotosDeSolicitud(idSolicitud: String): List<String>

    /** Guarda (o sustituye) las rutas de las fotos de una solicitud enviada. */
    suspend fun guardarFotosDeSolicitud(idSolicitud: String, rutas: List<String>)
}