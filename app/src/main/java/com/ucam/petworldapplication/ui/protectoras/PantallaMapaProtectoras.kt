package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit
) {
    PantallaProvisional(
        titulo = "Mapa de protectoras",
        detalles = "idProtectora = ${idProtectora ?: "ninguna"}"
    ) {
        // Provisional: Andrés lo sustituirá por los marcadores del mapa (#11)
        Button(onClick = { alPulsarProtectora("protectora-01") }) {
            Text("Ver animales de una protectora")
        }
    }
}