package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ucam.petworldapplication.ui.componentes.PantallaMapa

@Composable
fun PantallaMapaProtectoras(
    modifier: Modifier = Modifier,
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit
) {
    PantallaMapa(
        modifier = modifier,
        titulo = "Mapa de protectoras",
        detalles = "idProtectora = ${idProtectora ?: "ninguna"}"
    ) {
        Button(onClick = { alPulsarProtectora("protectora-01") }) {
            Text("Ver animales de una protectora")
        }
    }
}
