package com.ucam.petworldapplication.datos.repositorio

import android.net.Uri
import com.ucam.petworldapplication.datos.local.AlmacenFotos
import com.ucam.petworldapplication.datos.local.dao.DaoFotosSolicitud
import com.ucam.petworldapplication.datos.local.entidades.EntidadFotosSolicitud
import com.ucam.petworldapplication.datos.local.usarRoom
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

/**
 * Guarda las fotos del hogar en el móvil: los archivos con AlmacenFotos y,
 * una vez enviada la solicitud, sus rutas en Room (tabla fotos_solicitud).
 * El idUsuario lo pone esta clase, igual que RepositorioBorradoresRoom.
 */
class RepositorioFotosHogarRoom @Inject constructor(
    private val almacenFotos: AlmacenFotos,
    private val daoFotosSolicitud: DaoFotosSolicitud, // Hilt lo entrega con ModuloBaseDatos
    private val repositorioAcceso: RepositorioAcceso
) : RepositorioFotosHogar {

    override fun crearUriParaCamara(): Uri = almacenFotos.crearUriParaCamara()

    override suspend fun copiarFoto(uri: Uri): String? =
        almacenFotos.copiarAlAlmacenamientoInterno(uri)

    override suspend fun borrarFoto(ruta: String) {
        almacenFotos.borrar(ruta)
    }

    // Si un archivo ya no está (por ejemplo, se quitó la foto y la app se cerró antes de
    // guardar el borrador), no se devuelve: así no aparece una miniatura vacía
    override suspend fun filtrarExistentes(rutas: List<String>): List<String> =
        withContext(Dispatchers.IO) { rutas.filter { File(it).exists() } }

    override suspend fun obtenerFotosDeSolicitud(idSolicitud: String): List<String> {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return emptyList()
        val rutas = usarRoom(ETIQUETA_LOG, "leer las fotos de la solicitud") {
            daoFotosSolicitud.obtener(idUsuario, idSolicitud)?.rutasFotos
        } ?: return emptyList()
        return filtrarExistentes(rutas)
    }

    override suspend fun guardarFotosDeSolicitud(idSolicitud: String, rutas: List<String>) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "guardar las fotos de la solicitud") {
            daoFotosSolicitud.guardar(EntidadFotosSolicitud(idUsuario, idSolicitud, rutas))
        }
    }

    private companion object {
        const val ETIQUETA_LOG = "RepositorioFotosHogar"
    }
}