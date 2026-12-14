package com.ucam.petworldapplication.datos.modelo

/**
 * Modelo de dominio para una suscripción a aviso de reposición de stock (F6-08).
 */
data class AvisoStock(
    val idUsuario: String,
    val idProducto: String,
    val fechaSuscripcion: Long = System.currentTimeMillis()
)
