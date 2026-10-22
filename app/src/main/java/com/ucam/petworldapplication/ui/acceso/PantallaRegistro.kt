package com.ucam.petworldapplication.ui.acceso

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaRegistro(
    alRegistrarse: () -> Unit,
    alIrALogin: () -> Unit
) {
    PantallaProvisional(titulo = "Registro") {
        Button(onClick = alRegistrarse) { Text("Registrarse (simulado)") }
        TextButton(onClick = alIrALogin) { Text("Ya tengo cuenta") }
    }
}