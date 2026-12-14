package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity
import com.ucam.petworldapplication.datos.modelo.AvisoStock

/**
 * Suscripción de un usuario a los avisos de reposición de stock de un producto agotado (tabla avisos_stock, F6-08).
 *
 * La clave compuesta idUsuario + idProducto garantiza que cada cuenta administre sus propios avisos en el dispositivo.
 */
@Entity(
    tableName = "avisos_stock",
    primaryKeys = ["idUsuario", "idProducto"]
)
data class EntidadAvisoStock(
    val idUsuario: String,
    val idProducto: String,
    val fechaSuscripcion: Long = System.currentTimeMillis()
)

fun EntidadAvisoStock.aAvisoStock(): AvisoStock = AvisoStock(
    idUsuario = idUsuario,
    idProducto = idProducto,
    fechaSuscripcion = fechaSuscripcion
)

fun AvisoStock.aEntidad(): EntidadAvisoStock = EntidadAvisoStock(
    idUsuario = idUsuario,
    idProducto = idProducto,
    fechaSuscripcion = fechaSuscripcion
)
