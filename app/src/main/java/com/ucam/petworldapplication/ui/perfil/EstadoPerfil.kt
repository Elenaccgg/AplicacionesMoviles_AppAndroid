package com.ucam.petworldapplication.ui.perfil

import androidx.annotation.StringRes

data class EstadoPerfil(
    // Empieza en true porque los datos se piden nada más abrir el Perfil
    val cargando: Boolean = true,
    val nombre: String = "",
    val correo: String = "",
    @StringRes val error: Int? = null
)
