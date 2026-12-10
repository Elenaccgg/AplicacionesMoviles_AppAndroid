package com.ucam.petworldapplication.ui.visitas.componentes

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.modelo.Visita
import com.ucam.petworldapplication.ui.componentes.TarjetaPetWorld
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.visitas.VisitaConDetalles
import java.text.DateFormat
import java.util.Date

/**
 * Una visita en «Mis visitas»: foto y nombre del animal, protectora, fecha y hora, y estado.
 *
 * [acciones] es un hueco para botones debajo de la tarjeta: lo usarán «Modificar» y «Anular»
 * (F5-08) y «Ver QR» (F7-02). Si no se pasa nada, la tarjeta no muestra esa fila.
 */
@Composable
fun TarjetaVisita(
    elemento: VisitaConDetalles,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    acciones: (@Composable RowScope.() -> Unit)? = null
) {
    val visita = elemento.visita
    val animal = elemento.animal

    TarjetaPetWorld(alPulsar = alPulsar, modifier = modifier.fillMaxWidth()) {
        Column {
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
                        text = animal?.nombre ?: stringResource(R.string.mis_visitas_animal_desconocido),
                        style = MaterialTheme.typography.titleMedium
                    )
                    elemento.protectora?.let { protectora ->
                        Text(
                            text = protectora.nombre,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    visita.fechaHora?.let { fechaHora ->
                        Text(
                            text = formatearFechaHora(fechaHora),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
                EtiquetaEstadoVisita(visita = visita)
            }

            if (acciones != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 4.dp, end = 4.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically,
                    content = acciones
                )
            }
        }
    }
}

/** Pastilla con el estado: programada, pasada o anulada. */
@Composable
private fun EtiquetaEstadoVisita(visita: Visita) {
    val colores = MaterialTheme.colorScheme
    val (texto, fondo, contenido) = when {
        visita.estado == EstadoVisita.CANCELADA ->
            Triple(R.string.estado_visita_anulada, colores.errorContainer, colores.onErrorContainer)
        visita.esPasada ->
            Triple(R.string.estado_visita_pasada, colores.surfaceContainerHighest, colores.onSurfaceVariant)
        else ->
            Triple(R.string.estado_visita_programada, colores.primaryContainer, colores.onPrimaryContainer)
    }
    EtiquetaColor(texto = stringResource(texto), fondo = fondo, contenido = contenido)
}

@Composable
private fun EtiquetaColor(texto: String, fondo: Color, contenido: Color) {
    Surface(color = fondo, contentColor = contenido, shape = RoundedCornerShape(8.dp)) {
        Text(
            text = texto,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}

// Fecha y hora en el formato del idioma del móvil, por ejemplo "12 dic 2026, 10:30"
private fun formatearFechaHora(fechaHora: Timestamp): String =
    DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT).format(fechaHora.toDate())

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaTarjetaVisita() {
    val manana = Timestamp(Date(System.currentTimeMillis() + 86_400_000L))
    val ayer = Timestamp(Date(System.currentTimeMillis() - 86_400_000L))
    val protectora = Protectora(id = "p1", nombre = "Huellas de Murcia")
    PetWorldApplicationTheme {
        Surface {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TarjetaVisita(
                    elemento = VisitaConDetalles(
                        Visita(fechaHora = manana, estado = EstadoVisita.PROGRAMADA),
                        Animal(id = "1", nombre = "Luna"),
                        protectora
                    ),
                    alPulsar = {},
                    acciones = { TextButton(onClick = {}) { Text("Acción") } }
                )
                TarjetaVisita(
                    elemento = VisitaConDetalles(
                        Visita(fechaHora = ayer, estado = EstadoVisita.PROGRAMADA),
                        Animal(id = "2", nombre = "Bruno"),
                        protectora
                    ),
                    alPulsar = {}
                )
                TarjetaVisita(
                    elemento = VisitaConDetalles(
                        Visita(fechaHora = manana, estado = EstadoVisita.CANCELADA),
                        null,
                        null
                    ),
                    alPulsar = {}
                )
            }
        }
    }
}