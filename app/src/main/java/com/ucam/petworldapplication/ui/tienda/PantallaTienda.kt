package com.ucam.petworldapplication.ui.tienda

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaTienda(
    alPulsarProducto: (idProducto: String) -> Unit
) {
    PantallaProvisional(titulo = "Tienda") {
        Button(onClick = { alPulsarProducto("producto-demo") }) { Text("Ver un producto") }
    }
}