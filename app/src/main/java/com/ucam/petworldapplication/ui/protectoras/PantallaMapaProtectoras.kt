package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?
) {
    PantallaProvisional(
        titulo = "Mapa de protectoras",
        detalles = "idProtectora = ${idProtectora ?: "ninguna"}"
    )
}