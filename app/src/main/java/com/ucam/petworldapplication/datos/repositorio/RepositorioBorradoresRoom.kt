package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.local.dao.DaoBorradorSolicitud
import com.ucam.petworldapplication.datos.local.entidades.aBorrador
import com.ucam.petworldapplication.datos.local.entidades.aEntidad
import com.ucam.petworldapplication.datos.modelo.BorradorSolicitud
import com.ucam.petworldapplication.datos.remoto.usarRoom
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Guarda los borradores en Room (tabla borradores_solicitud).
 *
 * El idUsuario lo pone esta clase con el usuario que tiene la sesión iniciada,
 * igual que RepositorioFotoPerfilDataStore: así el ViewModel no tiene que saberlo
 * y dos cuentas en el mismo móvil no se mezclan.
 */
class RepositorioBorradoresRoom @Inject constructor(
    private val daoBorradorSolicitud: DaoBorradorSolicitud, // Hilt lo entrega con ModuloBaseDatos
    private val repositorioAcceso: RepositorioAcceso
) : RepositorioBorradores {

    override suspend fun obtenerBorrador(idAnimal: String): BorradorSolicitud? {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return null
        return usarRoom(ETIQUETA_LOG, "leer el borrador") {
            daoBorradorSolicitud.obtener(idUsuario, idAnimal)?.aBorrador()
        }
    }

    override suspend fun guardarBorrador(borrador: BorradorSolicitud) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "guardar el borrador") {
            if (borrador.estaVacio) {
                // Si el usuario lo ha borrado todo, no se guarda un borrador en blanco
                daoBorradorSolicitud.borrar(idUsuario, borrador.idAnimal)
            } else {
                daoBorradorSolicitud.guardar(borrador.aEntidad(idUsuario))
            }
        }
    }

    override suspend fun borrarBorrador(idAnimal: String) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "borrar el borrador") {
            daoBorradorSolicitud.borrar(idUsuario, idAnimal)
        }
    }

    private companion object {
        const val ETIQUETA_LOG = "RepositorioBorradores"
    }
}