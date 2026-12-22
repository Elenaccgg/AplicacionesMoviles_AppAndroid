package com.ucam.petworldapplication.falsos

import android.net.Uri
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotosHogar

/**
 * Fotos del hogar en memoria, sin archivos reales (F7-03).
 * - [archivos]: rutas de las fotos que «existen» en el móvil.
 * - [fotosPorSolicitud]: las fotos asociadas a cada solicitud enviada.
 * Usa Uri de Android, así que las pruebas que lo usan van con Robolectric.
 */
class RepositorioFotosHogarFalso(
    archivosIniciales: Set<String> = emptySet(),
    fotosPorSolicitudIniciales: Map<String, List<String>> = emptyMap()
) : RepositorioFotosHogar {

    val archivos = archivosIniciales.toMutableSet()
    val fotosPorSolicitud = fotosPorSolicitudIniciales.toMutableMap()

    override fun crearUriParaCamara(): Uri = Uri.parse("content://prueba/foto-camara.jpg")

    override suspend fun copiarFoto(uri: Uri): String {
        val ruta = "/fotos/hogar-${archivos.size + 1}.jpg"
        archivos.add(ruta)
        return ruta
    }

    override suspend fun borrarFoto(ruta: String) {
        archivos.remove(ruta)
    }

    override suspend fun filtrarExistentes(rutas: List<String>): List<String> = rutas.filter { it in archivos }

    override suspend fun obtenerFotosDeSolicitud(idSolicitud: String): List<String> =
        fotosPorSolicitud[idSolicitud].orEmpty()

    override suspend fun guardarFotosDeSolicitud(idSolicitud: String, rutas: List<String>) {
        fotosPorSolicitud[idSolicitud] = rutas
    }
}