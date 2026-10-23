package com.ucam.petworldapplication.ui.adopciones

import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaDetalleAnimal(
    idAnimal: String,
    alSolicitarAdopcion: (idAnimal: String) -> Unit,
    alReservarVisita: (idAnimal: String) -> Unit,
    alVerProtectora: (idProtectora: String) -> Unit
) {
    PantallaProvisional(titulo = "Detalle de animal", detalles = "idAnimal = $idAnimal") {
        Button(onClick = { alSolicitarAdopcion(idAnimal) }) { Text("Solicitar adopción") }
        OutlinedButton(onClick = { alReservarVisita(idAnimal) }) { Text("Reservar visita") }
        TextButton(onClick = { alVerProtectora("protectora-demo") }) { Text("Ver protectora en el mapa") }
    }
}
