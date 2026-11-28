package com.ucam.petworldapplication.datos.repositorio

// Datos básicos del usuario que se muestran en el Perfil
data class PerfilUsuario(
    val nombre: String,
    val correo: String
)

// Resultado de cargar el perfil: los datos o el motivo del error
sealed interface ResultadoPerfil {
    data class Exito(val perfil: PerfilUsuario) : ResultadoPerfil
    data class Error(val error: ErrorAcceso) : ResultadoPerfil
}