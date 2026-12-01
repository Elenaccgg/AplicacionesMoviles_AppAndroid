package com.ucam.petworldapplication.ui.solicitudes.componentes

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.componentes.textoEdad
import com.ucam.petworldapplication.ui.solicitudes.CargaAnimal
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

/** Foto y datos del animal al que corresponde la solicitud, o su carga o error. */
@Composable
fun CabeceraAnimal(
    carga: CargaAnimal,
    alReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    when (carga) {
        CargaAnimal.Cargando -> MensajeCargando(
            descripcion = stringResource(R.string.solicitud_cargando_animal),
            modifier = modifier
                .fillMaxWidth()
                .height(72.dp)
        )

        CargaAnimal.Error -> MensajeError(
            mensaje = stringResource(R.string.solicitud_error_animal),
            alPulsarReintentar = alReintentar,
            modifier = modifier.fillMaxWidth()
        )

        is CargaAnimal.Listo -> Row(
            modifier = modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AsyncImage(
                model = carga.animal.fotos.firstOrNull(),
                contentDescription = stringResource(R.string.solicitud_foto_animal, carga.animal.nombre),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceVariant)
            )
            Column {
                Text(
                    text = stringResource(R.string.solicitud_para, carga.animal.nombre),
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "${stringResource(carga.animal.especie.etiqueta())} · ${textoEdad(carga.animal.edadMeses)}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaCabeceraAnimal() {
    PetWorldApplicationTheme {
        Surface {
            CabeceraAnimal(
                carga = CargaAnimal.Listo(
                    Animal(id = "1", nombre = "Luna", especie = Especie.PERRO, edadMeses = 24)
                ),
                alReintentar = {}
            )
        }
    }
}