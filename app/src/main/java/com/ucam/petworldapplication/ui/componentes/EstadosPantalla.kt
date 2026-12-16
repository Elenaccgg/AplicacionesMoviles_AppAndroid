package com.ucam.petworldapplication.ui.componentes

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

/**
 * Estado vacío: la misma ilustración que el panel de la vista lista-detalle (un icono en un
 * círculo con huellas alrededor), un título opcional, el [mensaje] y, si se pasa
 * [alPulsarAccion], un botón que invita a hacer algo (por ejemplo, «Ir a la tienda»).
 *
 * Si la pantalla es baja (móvil en horizontal), se quita la ilustración para que quepan
 * el texto y el botón, y se puede desplazar si aun así no cabe.
 */
@Composable
fun MensajeVacio(
    mensaje: String,
    modifier: Modifier = Modifier,
    titulo: String? = null,
    @DrawableRes icono: Int = R.drawable.ic_adopciones,
    textoAccion: String? = null,
    alPulsarAccion: (() -> Unit)? = null
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        // Dentro de una lista la altura no tiene límite: ahí no se puede desplazar por dentro
        val alturaLimitada = constraints.hasBoundedHeight
        val conIlustracion = !alturaLimitada || maxHeight >= 420.dp

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .then(if (alturaLimitada) Modifier.verticalScroll(rememberScrollState()) else Modifier)
                .widthIn(max = 400.dp)
                .padding(24.dp)
        ) {
            if (conIlustracion) {
                IlustracionHuellas(icono = icono, tamano = 150.dp)
            }
            // TalkBack lee el título y el texto juntos, de una vez
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .padding(top = 8.dp)
                    .semantics(mergeDescendants = true) {}
            ) {
                if (titulo != null) {
                    Text(
                        text = titulo,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = TextAlign.Center
                    )
                }
                Text(
                    text = mensaje,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
            if (textoAccion != null && alPulsarAccion != null) {
                FilledTonalButton(
                    onClick = alPulsarAccion,
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .heightIn(min = 48.dp)
                ) {
                    Text(textoAccion)
                }
            }
        }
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

@Preview(name = "Vacío con título y botón", showBackground = true, heightDp = 600)
@Preview(
    name = "Vacío con título y botón (oscuro)",
    showBackground = true,
    heightDp = 600,
    uiMode = Configuration.UI_MODE_NIGHT_YES
)
@Preview(name = "Vacío en horizontal", showBackground = true, widthDp = 800, heightDp = 300)
@Composable
private fun VistaPreviaMensajeVacioConAccion() {
    PetWorldApplicationTheme {
        Surface {
            MensajeVacio(
                titulo = "Guarda lo que te guste",
                mensaje = "Pulsa el corazón en la ficha de un producto para guardarlo aquí",
                icono = R.drawable.ic_favorito_borde,
                textoAccion = "Ir a la tienda",
                alPulsarAccion = {}
            )
        }
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaMensajeCargando() {
    PetWorldApplicationTheme {
        MensajeCargando(descripcion = "Cargando animales")
    }
}