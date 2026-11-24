package com.ucam.petworldapplication.ui.acceso

import androidx.annotation.StringRes

data class EstadoLogin(
    val correo: String = "",
    val contrasena: String = "",
    @StringRes val errorCorreo: Int? = null,
    @StringRes val errorContrasena: Int? = null,
    @StringRes val errorGeneral: Int? = null,
    val cargando: Boolean = false,
    val sesionIniciada: Boolean = false
)