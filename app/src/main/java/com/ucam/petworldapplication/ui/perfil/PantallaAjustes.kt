package com.ucam.petworldapplication.ui.perfil

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaAjustes(
    alCerrarSesion: () -> Unit
) {
    PantallaProvisional(titulo = "Ajustes") {
        Button(onClick = alCerrarSesion) { Text("Cerrar sesión") }
    }
}