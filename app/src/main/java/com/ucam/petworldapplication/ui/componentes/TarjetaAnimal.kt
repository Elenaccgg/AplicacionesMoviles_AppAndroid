package com.ucam.petworldapplication.ui.componentes

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CardDefaults
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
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
 *
 * F7-10, en la vista lista-detalle de pantallas anchas:
 * - [seleccionada]: es el animal cuya ficha está abierta al lado. Se marca con borde y fondo
 *   del color del tema, y TalkBack lo anuncia como seleccionado.
 * - [compacta]: versión en fila con la foto pequeña, para no repetir la foto grande de la ficha.
 */
@Composable
fun TarjetaAnimal(
    animal: Animal,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier,
    seleccionada: Boolean = false,
    compacta: Boolean = false
) {
    Card(
        onClick = alPulsar,
        border = if (seleccionada) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
        colors = if (seleccionada) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        },
        modifier = modifier.semantics { selected = seleccionada }
    ) {
        if (compacta) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                FotoAnimal(
                    animal = animal,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                )
                DatosAnimal(animal = animal, modifier = Modifier.weight(1f))
            }
        } else {
            // La foto se descarga de la URL. Mientras carga (o si no hay URL) se ve el fondo gris
            FotoAnimal(
                animal = animal,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
            )
            DatosAnimal(animal = animal, modifier = Modifier.padding(12.dp))
        }
    }
}

@Composable
private fun FotoAnimal(animal: Animal, modifier: Modifier = Modifier) {
    AsyncImage(
        model = animal.fotos.firstOrNull(),
        contentDescription = stringResource(R.string.animales_protectora_foto, animal.nombre),
        contentScale = ContentScale.Crop,
        modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant)
    )
}

@Composable
private fun DatosAnimal(animal: Animal, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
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

@Preview(name = "Compacta y seleccionada", showBackground = true)
@Composable
private fun VistaPreviaTarjetaAnimalCompacta() {
    PetWorldApplicationTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(320.dp)
                .padding(16.dp)
        ) {
            TarjetaAnimal(
                animal = Animal(id = "1", nombre = "Bruno", especie = Especie.PERRO, edadMeses = 36),
                alPulsar = {},
                compacta = true,
                seleccionada = true
            )
            TarjetaAnimal(
                animal = Animal(id = "2", nombre = "Salem", especie = Especie.GATO, edadMeses = 24),
                alPulsar = {},
                compacta = true
            )
        }
    }
}