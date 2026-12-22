package com.ucam.petworldapplication.falsos

import com.ucam.petworldapplication.datos.modelo.AvisoStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock

/**
 * Avisos de stock guardados en memoria, para un único usuario (F7-03).
 * [suscritosAlEmpezar]: ids de los productos que ya tienen aviso al empezar la prueba.
 */
class RepositorioAvisosStockFalso(
    suscritosAlEmpezar: Set<String> = emptySet()
) : RepositorioAvisosStock {

    private val idsSuscritos = suscritosAlEmpezar.toMutableSet()

    override suspend fun estaSuscrito(idProducto: String): Boolean = idProducto in idsSuscritos

    override suspend fun suscribirse(idProducto: String) {
        idsSuscritos.add(idProducto)
    }

    override suspend fun desuscribirse(idProducto: String) {
        idsSuscritos.remove(idProducto)
    }

    override suspend fun obtenerMisAvisos(): List<AvisoStock> =
        idsSuscritos.map { AvisoStock(idUsuario = "usuario-prueba", idProducto = it) }

    override suspend fun quedanAvisos(): Boolean = idsSuscritos.isNotEmpty()

    override suspend fun eliminarAviso(idUsuario: String, idProducto: String) {
        idsSuscritos.remove(idProducto)
    }
}