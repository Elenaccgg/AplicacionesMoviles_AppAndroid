package com.ucam.petworldapplication.ui.acceso

// Validación compartida por el registro y el inicio de sesión
private val REGEX_CORREO = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")

internal fun esCorreoValido(correo: String): Boolean = REGEX_CORREO.matches(correo)

