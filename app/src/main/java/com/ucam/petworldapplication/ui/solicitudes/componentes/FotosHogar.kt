package com.ucam.petworldapplication.ui.solicitudes.componentes

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.solicitudes.MAX_FOTOS_HOGAR
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import java.io.File

/**
 * Sección «Fotos del hogar» del cuestionario (F5-04): miniaturas de las fotos
 * añadidas, cada una con su botón para quitarla, y el botón «Añadir foto».
 *
 * No elige las fotos: al pulsar «Añadir foto» la pantalla abre SelectorFoto.
 */
@OptIn(ExperimentalLayoutApi::class) // FlowRow todavía se marca como experimental
@Composable
fun FotosHogar(
    rutas: List<String>,
    anadiendo: Boolean,
    habilitado: Boolean,
    @StringRes error: Int?,
    alPulsarAnadir: () -> Unit,
    alQuitar: (String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = stringResource(R.string.solicitud_fotos_titulo),
            style = MaterialTheme.typography.titleSmall,
            modifier = Modifier.semantics { heading() }
        )
        Text(
            text = stringResource(R.string.solicitud_fotos_explicacion, MAX_FOTOS_HOGAR),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // FlowRow: las miniaturas pasan a la línea siguiente si no caben,
        // así se ven bien en móvil y en ventana ancha
        if (rutas.isNotEmpty() || anadiendo) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                rutas.forEachIndexed { indice, ruta ->
                    MiniaturaFoto(
                        ruta = ruta,
                        numero = indice + 1,
                        habilitado = habilitado,
                        alQuitar = { alQuitar(ruta) }
                    )
                }
                // Hueco con indicador mientras se copia la foto
                if (anadiendo) {
                    Box(
                        modifier = Modifier
                            .size(TAMANO_MINIATURA)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(32.dp))
                    }
                }
            }
        }

        OutlinedButton(
            onClick = alPulsarAnadir,
            enabled = habilitado && rutas.size < MAX_FOTOS_HOGAR && !anadiendo
        ) {
            Text(
                stringResource(
                    R.string.solicitud_fotos_anadir,
                    rutas.size,
                    MAX_FOTOS_HOGAR
                )
            )
        }

        if (error != null) {
            Text(
                text = stringResource(error),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}

// Miniatura cuadrada con un botón redondo arriba a la derecha para quitar la foto
@Composable
private fun MiniaturaFoto(
    ruta: String,
    numero: Int,
    habilitado: Boolean,
    alQuitar: () -> Unit
) {
    Box(modifier = Modifier.size(TAMANO_MINIATURA)) {
        AsyncImage(
            model = File(ruta), // Coil también carga archivos del móvil, como en el perfil
            contentDescription = stringResource(R.string.solicitud_fotos_miniatura, numero),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(TAMANO_MINIATURA)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        // IconButton mide 48 dp: así el área táctil cumple el mínimo de accesibilidad
        IconButton(
            onClick = alQuitar,
            enabled = habilitado,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_cerrar),
                contentDescription = stringResource(R.string.solicitud_fotos_quitar, numero),
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.85f))
                    .padding(4.dp)
                    .size(20.dp)
            )
        }
    }
}

private val TAMANO_MINIATURA = 96.dp

// ---------- Previews ----------
// En las previews no hay archivos, así que las miniaturas salen en gris

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaFotosHogar() {
    PetWorldApplicationTheme {
        FotosHogar(
            rutas = listOf("a.jpg", "b.jpg"),
            anadiendo = true,
            habilitado = true,
            error = null,
            alPulsarAnadir = {},
            alQuitar = {}
        )
    }
}

@Preview(name = "Sin fotos y con error", showBackground = true)
@Composable
private fun VistaPreviaFotosHogarError() {
    PetWorldApplicationTheme {
        FotosHogar(
            rutas = emptyList(),
            anadiendo = false,
            habilitado = true,
            error = R.string.solicitud_error_foto,
            alPulsarAnadir = {},
            alQuitar = {}
        )
    }
}