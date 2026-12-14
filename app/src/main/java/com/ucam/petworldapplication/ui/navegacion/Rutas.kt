package com.ucam.petworldapplication.ui.navegacion

import kotlinx.serialization.Serializable

// Grafos: agrupan pantallas relacionadas
@Serializable
data object GrafoAcceso
@Serializable
data object GrafoPrincipal

// Acceso
@Serializable
data object RutaLogin
@Serializable
data object RutaRegistro

// Inicio y adopciones
@Serializable
data object RutaInicio

@Serializable
data class RutaAnimalesProtectora(val idProtectora: String)

@Serializable
data class RutaDetalleAnimal(val idAnimal: String)
@Serializable
data class RutaMapaProtectoras(val idProtectora: String? = null)
@Serializable
data class RutaSolicitudAdopcion(val idAnimal: String, val idSolicitud: String? = null)
@Serializable
data class RutaReservarVisita(val idAnimal: String, val idVisita: String? = null)

// Tienda
@Serializable
data object RutaTienda
@Serializable
data class RutaDetalleProducto(val idProducto: String)

// Cuenta
@Serializable
data object RutaPerfil
@Serializable
data object RutaAjustes
@Serializable
data object RutaMisSolicitudes
@Serializable
data object RutaMisVisitas
@Serializable
data object RutaMisFavoritos