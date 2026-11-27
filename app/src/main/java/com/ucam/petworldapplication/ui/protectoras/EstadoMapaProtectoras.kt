package com.ucam.petworldapplication.ui.protectoras

import com.ucam.petworldapplication.datos.modelo.Protectora

data class EstadoMapaProtectoras(
    val protectoras: List<Protectora> = emptyList(),
    val protectoraSeleccionada: Protectora? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
