package com.ucam.petworldapplication.ui.solicitudes.componentes

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.ui.componentes.TarjetaPetWorld
import com.ucam.petworldapplication.ui.solicitudes.SolicitudConAnimal
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import java.text.DateFormat

/** Una solicitud en «Mis solicitudes»: foto y nombre del animal, fecha y estado. */
@Composable
fun TarjetaSolicitud(
    elemento: SolicitudConAnimal,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val animal = elemento.animal
    val solicitud = elemento.solicitud

    TarjetaPetWorld(alPulsar = alPulsar, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = animal?.fotos?.firstOrNull(),
                contentDescription = null, // el nombre ya aparece al lado
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = animal?.nombre ?: stringResource(R.string.mis_solicitudes_animal_desconocido),
                    style = MaterialTheme.typography.titleMedium
                )
                solicitud.fechaCreacion?.let { fecha ->
                    Text(
                        text = stringResource(R.string.mis_solicitudes_fecha, formatearFecha(fecha)),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            EtiquetaEstado(estado = solicitud.estado)
        }
    }
}

/** Pastilla con el estado de la solicitud, con un color distinto para cada uno. */
@Composable
private fun EtiquetaEstado(estado: EstadoSolicitud) {
    val (fondo, texto) = coloresEstado(estado)
    Surface(color = fondo, contentColor = texto, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = stringResource(estado.etiqueta()),
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

// Colores del tema: pendiente en canela (terciario), aceptada en el color principal,
// rechazada en rojo y cancelada en gris
@Composable
private fun coloresEstado(estado: EstadoSolicitud): Pair<Color, Color> {
    val colores = MaterialTheme.colorScheme
    return when (estado) {
        EstadoSolicitud.PENDIENTE -> colores.tertiaryContainer to colores.onTertiaryContainer
        EstadoSolicitud.ACEPTADA -> colores.primaryContainer to colores.onPrimaryContainer
        EstadoSolicitud.RECHAZADA -> colores.errorContainer to colores.onErrorContainer
        EstadoSolicitud.CANCELADA -> colores.surfaceContainerHighest to colores.onSurfaceVariant
    }
}

private fun EstadoSolicitud.etiqueta(): Int = when (this) {
    EstadoSolicitud.PENDIENTE -> R.string.estado_solicitud_pendiente
    EstadoSolicitud.ACEPTADA -> R.string.estado_solicitud_aceptada
    EstadoSolicitud.RECHAZADA -> R.string.estado_solicitud_rechazada
    EstadoSolicitud.CANCELADA -> R.string.estado_solicitud_cancelada
}

// Fecha en el formato del idioma del móvil, por ejemplo "5 dic 2026"
private fun formatearFecha(fecha: Timestamp): String =
    DateFormat.getDateInstance(DateFormat.MEDIUM).format(fecha.toDate())

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaTarjetaSolicitud() {
    PetWorldApplicationTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EstadoSolicitud.entries.forEach { estado ->
                    TarjetaSolicitud(
                        elemento = SolicitudConAnimal(
                            solicitud = Solicitud(estado = estado, fechaCreacion = Timestamp.now()),
                            animal = Animal(id = "1", nombre = "Luna")
                        ),
                        alPulsar = {}
                    )
                }
            }
        }
    }
}