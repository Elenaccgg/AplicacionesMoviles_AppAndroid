package com.ucam.petworldapplication.datos.modelo

data class Protectora(
    val id: String = "",
    val nombre: String = "",
    val direccion: String = "",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val telefono: String = "",
    val email: String = "",
    val horario: String = "",
    val distanciaKm: Float? = null
)
