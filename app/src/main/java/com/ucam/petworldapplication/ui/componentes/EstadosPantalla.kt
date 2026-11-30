package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

// Mensajes comunes para los tres estados de una pantalla que carga datos.
// Cada pantalla pasa su propio texto desde strings.xml.

/** Indicador de carga centrado. [descripcion] es lo que lee TalkBack (por ejemplo, «Cargando animales»). */
@Composable
fun MensajeCargando(
    descripcion: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

/** Mensaje de error centrado. Si se pasa [alPulsarReintentar], muestra el botón «Reintentar». */
@Composable
fun MensajeError(
    mensaje: String,
    modifier: Modifier = Modifier,
    alPulsarReintentar: (() -> Unit)? = null
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        if (alPulsarReintentar != null) {
            Button(
                onClick = alPulsarReintentar,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.comun_reintentar))
            }
        }
    }
}

/** Mensaje centrado para cuando no hay nada que mostrar. */
@Composable
fun MensajeVacio(
    mensaje: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(name = "Error claro", showBackground = true)
@Preview(name = "Error oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaMensajeError() {
    PetWorldApplicationTheme {
        MensajeError(
            mensaje = "No se han podido cargar los animales. Inténtalo de nuevo",
            alPulsarReintentar = {}
        )
    }
}

@Preview(name = "Vacío", showBackground = true)
@Composable
private fun VistaPreviaMensajeVacio() {
    PetWorldApplicationTheme {
        MensajeVacio(mensaje = "Esta protectora no tiene animales disponibles ahora mismo")
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaMensajeCargando() {
    PetWorldApplicationTheme {
        MensajeCargando(descripcion = "Cargando animales")
    }
}