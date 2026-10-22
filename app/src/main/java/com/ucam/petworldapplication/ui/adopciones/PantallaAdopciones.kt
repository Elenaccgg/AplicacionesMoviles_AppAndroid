package com.ucam.petworldapplication.ui.adopciones

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaAdopciones(
    alPulsarAnimal: (idAnimal: String) -> Unit
) {
    PantallaProvisional(titulo = "Adopciones") {
        Button(onClick = { alPulsarAnimal("animal-demo") }) { Text("Ver un animal") }
    }
}
