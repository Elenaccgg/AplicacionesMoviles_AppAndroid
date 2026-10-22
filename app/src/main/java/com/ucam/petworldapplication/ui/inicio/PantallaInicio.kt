package com.ucam.petworldapplication.ui.inicio

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaInicio(
    alPulsarAnimal: (idAnimal: String) -> Unit,
    alAbrirMapa: () -> Unit
) {
    PantallaProvisional(titulo = "Inicio") {
        Button(onClick = { alPulsarAnimal("animal-demo") }) { Text("Ver animal destacado") }
        OutlinedButton(onClick = alAbrirMapa) { Text("Ver mapa de protectoras") }
    }
}
