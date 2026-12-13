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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription

/**
 * Tarjeta con la imagen, el nombre, la categoría, el precio y la disponibilidad de un producto.
 * Los agotados no se ocultan: se ven con la imagen atenuada y el texto "Agotado" destacado.
 * En la esquina de la imagen lleva un corazón para marcar o desmarcar el favorito (F6-06).
 * No sabe nada de navegación ni de Room: avisa con alPulsar y alCambiarFavorito.
 */
@Composable
fun TarjetaProducto(
    producto: Producto,
    esFavorito: Boolean,
    alPulsar: () -> Unit,
    alCambiarFavorito: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    // <= 0 y no == 0: si por error llegara un stock negativo, también se ve como agotado
    val agotado = producto.stock <= 0

    Card(onClick = alPulsar, modifier = modifier) {
        // Box pone sus hijos uno encima de otro: primero la imagen y encima el corazón
        Box {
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
            BotonFavoritoTarjeta(
                esFavorito = esFavorito,
                alCambiarFavorito = alCambiarFavorito,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
            )
        }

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
/**
 * Corazón en la esquina de la foto, dentro de un círculo semitransparente
 * para que se vea bien sobre cualquier imagen (clara u oscura).
 * Va solo, sin texto, así que lleva contentDescription y stateDescription para TalkBack.
 */
@Composable
private fun BotonFavoritoTarjeta(
    esFavorito: Boolean,
    alCambiarFavorito: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val estadoTalkBack = stringResource(
        if (esFavorito) R.string.favoritos_estado_marcado else R.string.favoritos_estado_no_marcado
    )

    Surface(
        shape = CircleShape,
        // Color del tema un poco transparente: se adapta al modo oscuro y deja intuir la foto
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
        modifier = modifier
    ) {
        // IconButton ya tiene una zona táctil de 48 dp y no abre el detalle al pulsarlo
        IconButton(
            onClick = { alCambiarFavorito(!esFavorito) },
            modifier = Modifier.semantics { stateDescription = estadoTalkBack }
        ) {
            Icon(
                painter = painterResource(
                    if (esFavorito) R.drawable.ic_favorito else R.drawable.ic_favorito_borde
                ),
                contentDescription = stringResource(
                    if (esFavorito) R.string.favoritos_quitar else R.string.favoritos_anadir
                ),
                tint = MaterialTheme.colorScheme.primary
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
                esFavorito = true,
                alPulsar = {},
                alCambiarFavorito = {},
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
                esFavorito = false,
                alPulsar = {},
                alCambiarFavorito = {},
                modifier = Modifier.width(180.dp)
            )
        }
    }
}