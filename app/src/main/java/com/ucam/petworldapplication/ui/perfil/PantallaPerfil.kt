package com.ucam.petworldapplication.ui.perfil

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaPerfil(
    alAbrirAjustes: () -> Unit
) {
    PantallaProvisional(titulo = "Perfil") {
        OutlinedButton(onClick = alAbrirAjustes) { Text("Ajustes") }
    }
}