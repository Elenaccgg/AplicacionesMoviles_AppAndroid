package com.ucam.petworldapplication.ui.acceso

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaLogin(
    alIniciarSesion: () -> Unit,
    alIrARegistro: () -> Unit
) {
    PantallaProvisional(titulo = "Login") {
        Button(onClick = alIniciarSesion) { Text("Entrar (simulado)") }
        TextButton(onClick = alIrARegistro) { Text("Crear una cuenta") }
    }
}
