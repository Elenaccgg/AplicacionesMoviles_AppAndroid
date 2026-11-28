package com.ucam.petworldapplication.ui.protectoras

import com.ucam.petworldapplication.datos.modelo.Protectora
import org.maplibre.spatialk.geojson.Position

data class EstadoMapaProtectoras(
    val protectoras: List<Protectora> = emptyList(),
    val protectoraSeleccionada: Protectora? = null,
    val permisoUbicacionConcedido: Boolean = false,
    val ubicacionUsuario: Position? = null,
    val cargando: Boolean = false,
    val error: String? = null
)
