package com.ucam.petworldapplication.ui.acceso

import androidx.annotation.StringRes

data class EstadoLogin(
    val correo: String = "",
    val contrasena: String = "",
    @param:StringRes val errorCorreo: Int? = null,
    @param:StringRes val errorContrasena: Int? = null,
    @param:StringRes val errorGeneral: Int? = null,
    val cargando: Boolean = false,
    val sesionIniciada: Boolean = false,

    // Recuperación de contraseña (F2-06)
    val mostrarDialogoRecuperacion: Boolean = false,
    val correoRecuperacion: String = "",
    @param:StringRes val errorCorreoRecuperacion: Int? = null,
    val enviandoRecuperacion: Boolean = false,
    val recuperacionEnviada: Boolean = false
)
