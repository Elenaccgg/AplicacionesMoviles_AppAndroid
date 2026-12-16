package com.ucam.petworldapplication.ui.perfil

import androidx.annotation.StringRes

data class EstadoPerfil(
    // Empieza en true porque los datos se piden nada más abrir el Perfil
    val cargando: Boolean = true,
    val nombre: String = "",
    val correo: String = "",
    @StringRes val error: Int? = null,
    // Ruta de la foto de perfil en el móvil, o null si no tiene (se ve la imagen por defecto)
    val rutaFoto: String? = null,
    // Error al guardar la foto. Va aparte de "error" para no tapar el resto del perfil
    @StringRes val errorFoto: Int? = null,
    // Contadores de la cabecera (F7-12). null mientras cargan o si no se han podido leer:
    // entonces se ve un guion, sin mensaje de error, porque no son imprescindibles
    val numSolicitudes: Int? = null,
    val numVisitasProximas: Int? = null,
    val numFavoritos: Int? = null
)