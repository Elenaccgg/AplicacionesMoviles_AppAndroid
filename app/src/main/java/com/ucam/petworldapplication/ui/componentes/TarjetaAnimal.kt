package com.ucam.petworldapplication.ui.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.ucam.petworldapplication.datos.modelo.Animal
import coil3.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import com.ucam.petworldapplication.R

/**
 * Tarjeta con la foto, el nombre, la especie y la edad aproximada de un animal.
 * No sabe nada de navegación: avisa con alPulsar y quien la use decide qué hacer.
 */
@Composable
fun TarjetaAnimal(
    animal: Animal,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(onClick = alPulsar, modifier = modifier) {
        // Hueco de la foto: cuando entre Coil se sustituye por una AsyncImage
        // La foto se descarga de la URL. Mientras carga (o si no hay URL) se ve el fondo gris
        AsyncImage(
            model = animal.fotos.firstOrNull(),
            contentDescription = stringResource(R.string.animales_protectora_foto, animal.nombre),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = animal.nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(animal.especie.etiqueta()),
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                text = textoEdad(animal.edadMeses),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}