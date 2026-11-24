package com.ucam.petworldapplication.datos.repositorio

enum class ErrorAcceso {
    CORREO_YA_REGISTRADO,
    CORREO_NO_VALIDO,
    CONTRASENA_DEBIL,
    CREDENCIALES_INCORRECTAS,
    DEMASIADOS_INTENTOS,
    SIN_CONEXION,
    DESCONOCIDO
}

sealed interface ResultadoAcceso {
    data object Exito : ResultadoAcceso
    data class Error(val tipo: ErrorAcceso) : ResultadoAcceso
}