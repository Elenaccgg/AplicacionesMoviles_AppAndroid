package com.ucam.petworldapplication.datos.repositorio

import kotlinx.coroutines.flow.Flow

interface RepositorioAcceso {

    // Crea la cuenta en Authentication y guarda el usuario en la colección "usuarios"
    suspend fun registrar(nombre: String, correo: String, contrasena: String): ResultadoAcceso

    // Inicia sesión con una cuenta ya registrada y crea su documento en "usuarios" si falta
    suspend fun iniciarSesion(correo: String, contrasena: String): ResultadoAcceso

    // Envía un correo de restablecimiento de contraseña a [correo] (F2-06)
    suspend fun enviarCorreoRecuperacion(correo: String): ResultadoAcceso

    // Identificador del usuario con sesión iniciada, o null si no hay sesión.
    // Emite un valor nuevo cada vez que se inicia o se cierra sesión
    val idUsuarioActual: Flow<String?>

    // Cierra la sesión en este dispositivo
    fun cerrarSesion()

    // Lee el nombre y el correo del usuario con sesión iniciada desde "usuarios"
    suspend fun obtenerPerfil(): ResultadoPerfil
}
