package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.ucam.petworldapplication.ui.componentes.MapaBase

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier
) {
    MapaBase(
        modifier = modifier
    ) {
        Button(onClick = { alPulsarProtectora("protectora-01") }) {
            Text("Ver animales de una protectora")
        }
    }
}
