package com.ucam.petworldapplication.ui.acceso

import androidx.annotation.StringRes

data class EstadoRegistro(
    val nombre: String = "",
    val correo: String = "",
    val contrasena: String = "",
    @StringRes val errorNombre: Int? = null,
    @StringRes val errorCorreo: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val errorGeneral: Int? = null,
    val cargando: Boolean = false,
    val registroCompletado: Boolean = false
)