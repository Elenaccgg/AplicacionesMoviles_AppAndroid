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
import android.content.res.Configuration
import androidx.compose.foundation.layout.width
import androidx.compose.ui.tooling.preview.Preview
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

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

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaTarjetaAnimal() {
    PetWorldApplicationTheme {
        TarjetaAnimal(
            animal = Animal(id = "1", nombre = "Bruno", especie = Especie.PERRO, edadMeses = 36),
            alPulsar = {},
            modifier = Modifier.width(180.dp)
        )
    }
}