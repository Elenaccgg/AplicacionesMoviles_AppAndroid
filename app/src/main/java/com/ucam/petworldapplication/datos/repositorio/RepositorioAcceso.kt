package com.ucam.petworldapplication.datos.repositorio

interface RepositorioAcceso {

    // Crea la cuenta en Authentication y guarda el usuario en la colección "usuarios"
    suspend fun registrar(nombre: String, correo: String, contrasena: String): ResultadoAcceso

    // Inicia sesión con una cuenta ya registrada y crea su documento en "usuarios" si falta
    suspend fun iniciarSesion(correo: String, contrasena: String): ResultadoAcceso
}