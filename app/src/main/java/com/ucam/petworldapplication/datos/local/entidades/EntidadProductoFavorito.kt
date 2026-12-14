package com.ucam.petworldapplication.datos.local.entidades

import androidx.room.Entity

/**
 * Tabla productos_favoritos: qué productos ha marcado como favoritos cada usuario.
 *
 * La clave es la pareja (idUsuario, idProducto):
 * - Cada cuenta tiene sus propios favoritos, aunque usen el mismo móvil.
 * - Un usuario no puede tener el mismo producto dos veces.
 *
 * Solo guardamos el id del producto, no sus datos (nombre, precio...).
 * Esos datos ya están en cache_productos y en Firestore, y así no se quedan desactualizados.
 */
@Entity(
    tableName = "productos_favoritos",
    primaryKeys = ["idUsuario", "idProducto"]
)
data class EntidadProductoFavorito(
    val idUsuario: String,
    val idProducto: String,
    // Momento en que se marcó (milisegundos). Sirve para mostrar primero los más recientes
    val fechaGuardado: Long = System.currentTimeMillis()
)