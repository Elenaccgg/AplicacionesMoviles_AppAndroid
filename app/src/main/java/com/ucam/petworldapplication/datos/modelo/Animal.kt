package com.ucam.petworldapplication.datos.modelo

data class Animal(
    val id: String = "",
    val nombre: String = "",
    val especie: Especie = Especie.OTRO,
    val raza: String = "",
    val edadMeses: Int = 0,
    val tamano: Tamano = Tamano.MEDIANO,
    val sexo: Sexo = Sexo.MACHO,
    val descripcion: String = "",
    val caracter: String = "",
    val estadoSalud: String = "",
    val fotos: List<String> = emptyList(),
    val idProtectora: String = "",
    val disponible: Boolean = true,
    val destacado: Boolean = false
)
