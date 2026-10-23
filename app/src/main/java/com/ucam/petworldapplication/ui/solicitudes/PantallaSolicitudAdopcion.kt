package com.ucam.petworldapplication.ui.solicitudes

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import com.ucam.petworldapplication.ui.componentes.PantallaProvisional

@Composable
fun PantallaSolicitudAdopcion(
    idAnimal: String,
    idSolicitud: String?,
    alTerminar: () -> Unit
) {
    val modo = if (idSolicitud == null) "Nueva solicitud" else "Editar solicitud $idSolicitud"
    PantallaProvisional(
        titulo = "Solicitud de adopción",
        detalles = "$modo · idAnimal = $idAnimal"
    ) {
        Button(onClick = alTerminar) { Text("Enviar (simulado)") }
    }
}