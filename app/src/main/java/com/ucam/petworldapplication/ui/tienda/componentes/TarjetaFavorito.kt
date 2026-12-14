package com.ucam.petworldapplication.ui.tienda.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.tienda.formatearPrecio

/**
 * Fila de «Mis favoritos»: imagen, nombre, precio y un corazón relleno.
 * Al pulsar la tarjeta se abre el detalle; al pulsar el corazón se quita de favoritos.
 * No sabe nada de navegación ni de Room: avisa con alPulsar y alQuitarFavorito.
 */
@Composable
fun TarjetaFavorito(
    producto: Producto,
    alPulsar: () -> Unit,
    alQuitarFavorito: () -> Unit,
    modifier: Modifier = Modifier
) {
    val agotado = producto.stock <= 0
    val estadoTalkBack = stringResource(R.string.favoritos_estado_marcado)

    Card(onClick = alPulsar, modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Igual que en la Tienda: si está agotado, la imagen se ve atenuada
            AsyncImage(
                model = producto.imagen,
                contentDescription = stringResource(R.string.tienda_foto, producto.nombre),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .alpha(if (agotado) 0.5f else 1f)
            )

            // weight(1f): el texto ocupa todo el hueco que dejan la imagen y el corazón
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = producto.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = formatearPrecio(producto.precio),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                if (agotado) {
                    Text(
                        text = stringResource(R.string.tienda_agotado),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }

            // IconButton ya tiene una zona táctil de 48 dp.
            // Aquí el icono va solo (sin texto), así que SÍ necesita contentDescription
            IconButton(
                onClick = alQuitarFavorito,
                modifier = Modifier.semantics { stateDescription = estadoTalkBack }
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_favorito),
                    contentDescription = stringResource(R.string.favoritos_quitar),
                    tint = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}