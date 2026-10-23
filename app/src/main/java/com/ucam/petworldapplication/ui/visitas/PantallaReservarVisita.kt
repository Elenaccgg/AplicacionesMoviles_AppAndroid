package com.ucam.petworldapplication.ui.visitas

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaReservarVisita(
    idAnimal: String,
    idVisita: String?,
    alTerminar: () -> Unit
) {
    val modo = if (idVisita == null) "Nueva visita" else "Modificar visita $idVisita"
    PantallaProvisional(titulo = "Reservar visita", detalles = "$modo · idAnimal = $idAnimal") {
        Button(onClick = alTerminar) { Text("Confirmar (simulado)") }
    }
}