package com.ucam.petworldapplication.datos.repositorio

import com.ucam.petworldapplication.datos.local.dao.DaoAvisoStock
import com.ucam.petworldapplication.datos.local.entidades.EntidadAvisoStock
import com.ucam.petworldapplication.datos.local.entidades.aAvisoStock
import com.ucam.petworldapplication.datos.local.usarRoom
import com.ucam.petworldapplication.datos.modelo.AvisoStock
import kotlinx.coroutines.flow.first
import javax.inject.Inject

/**
 * Guarda las suscripciones a avisos de reposición de stock en Room (tabla avisos_stock).
 */
class RepositorioAvisosStockRoom @Inject constructor(
    private val daoAvisoStock: DaoAvisoStock,
    private val repositorioAcceso: RepositorioAcceso
) : RepositorioAvisosStock {

    override suspend fun estaSuscrito(idProducto: String): Boolean {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return false
        return usarRoom(ETIQUETA_LOG, "comprobar suscripcion a stock") {
            daoAvisoStock.estaSuscrito(idUsuario, idProducto)
        } ?: false
    }

    override suspend fun suscribirse(idProducto: String) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "suscribirse a aviso de stock") {
            daoAvisoStock.guardar(EntidadAvisoStock(idUsuario = idUsuario, idProducto = idProducto))
        }
    }

    override suspend fun desuscribirse(idProducto: String) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        usarRoom(ETIQUETA_LOG, "desuscribirse de aviso de stock") {
            daoAvisoStock.borrar(idUsuario, idProducto)
        }
    }

    override suspend fun obtenerMisAvisos(): List<AvisoStock> {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return emptyList()
        return usarRoom(ETIQUETA_LOG, "obtener mis avisos de stock") {
            daoAvisoStock.obtenerPorUsuario(idUsuario).map { it.aAvisoStock() }
        } ?: emptyList()
    }

    // Si Room falla, se supone que sí quedan: así no se cancela el trabajo por error
    override suspend fun quedanAvisos(): Boolean =
        usarRoom(ETIQUETA_LOG, "comprobar si quedan avisos de stock") {
            daoAvisoStock.quedanAvisos()
        } ?: true

    override suspend fun eliminarAviso(idUsuario: String, idProducto: String) {
        usarRoom(ETIQUETA_LOG, "eliminar aviso tras notificar") {
            daoAvisoStock.borrar(idUsuario, idProducto)
        }
    }

    private companion object {
        const val ETIQUETA_LOG = "RepositorioAvisosStock"
    }
}
