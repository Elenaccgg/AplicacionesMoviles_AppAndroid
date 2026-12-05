package com.ucam.petworldapplication.ui.tienda.componentes

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.formatearPrecio

/**
 * Tarjeta con la imagen, el nombre, la categoría, el precio y la disponibilidad de un producto.
 * Los agotados no se ocultan: se ven con la imagen atenuada y el texto "Agotado" destacado.
 * No sabe nada de navegación: avisa con alPulsar y quien la use decide qué hacer.
 */
@Composable
fun TarjetaProducto(
    producto: Producto,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // <= 0 y no == 0: si por error llegara un stock negativo, también se ve como agotado
    val agotado = producto.stock <= 0

    Card(onClick = alPulsar, modifier = modifier) {
        // La imagen se descarga de la URL. Mientras carga (o si no hay URL) se ve el fondo gris
        AsyncImage(
            model = producto.imagen,
            contentDescription = stringResource(R.string.tienda_foto, producto.nombre),
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 3f)
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .alpha(if (agotado) 0.5f else 1f)
        )
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = producto.nombre,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(producto.categoria.etiqueta()),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = formatearPrecio(producto.precio),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary
            )
            // Disponibilidad: en color de error y en negrita si está agotado
            Text(
                text = stringResource(
                    if (agotado) R.string.tienda_agotado else R.string.tienda_disponible
                ),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (agotado) FontWeight.Bold else null,
                color = if (agotado) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaTarjetaProducto() {
    PetWorldApplicationTheme {
        // Una disponible y otra agotada, para comparar
        Row(
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            TarjetaProducto(
                producto = Producto(
                    id = "1",
                    nombre = "Pienso para perro adulto",
                    precio = 12.5,
                    categoria = CategoriaProducto.ALIMENTACION,
                    stock = 8
                ),
                alPulsar = {},
                modifier = Modifier.width(180.dp)
            )
            TarjetaProducto(
                producto = Producto(
                    id = "2",
                    nombre = "Pelota mordedor",
                    precio = 4.99,
                    categoria = CategoriaProducto.JUGUETES,
                    stock = 0
                ),
                alPulsar = {},
                modifier = Modifier.width(180.dp)
            )
        }
    }
}