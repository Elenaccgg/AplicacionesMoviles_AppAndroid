package com.ucam.petworldapplication.datos.acceso

interface RepositorioAcceso {

    // Crea la cuenta en Authentication y guarda el usuario en la colección "usuarios"
    suspend fun registrar(nombre: String, correo: String, contrasena: String): ResultadoAcceso
}