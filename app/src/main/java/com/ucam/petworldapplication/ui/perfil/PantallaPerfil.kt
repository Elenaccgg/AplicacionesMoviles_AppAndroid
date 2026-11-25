package com.ucam.petworldapplication.ui.perfil

import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaPerfil(
    alAbrirAjustes: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    PantallaProvisional(titulo = "Perfil") {
        OutlinedButton(onClick = alAbrirAjustes) { Text("Ajustes") }
        // Provisional (F2-04): el botón definitivo está en Ajustes (F2-05)
        OutlinedButton(onClick = alCerrarSesion) { Text("Cerrar sesión") }
    }
}