package com.ucam.petworldapplication.ui.tienda.componentes

import android.content.res.Configuration
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.IconoFavorito
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.formatearPrecio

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
    modifier: Modifier = Modifier,
    // F7-10: igual que TarjetaAnimal, para la vista lista-detalle en pantallas anchas
    seleccionada: Boolean = false,
    compacta: Boolean = false
) {
    // <= 0 y no == 0: si por error llegara un stock negativo, también se ve como agotado
    val agotado = producto.stock <= 0

    Card(
        onClick = alPulsar,
        border = if (seleccionada) BorderStroke(3.dp, MaterialTheme.colorScheme.primary) else null,
        colors = if (seleccionada) {
            CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        } else {
            CardDefaults.cardColors()
        },
        // TalkBack anuncia el producto abierto al lado como seleccionado
        modifier = modifier.semantics { selected = seleccionada }
    ) {
        if (compacta) {
            // En fila y con la imagen pequeña: la grande ya se ve en el detalle de al lado
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.padding(start = 8.dp, top = 8.dp, bottom = 8.dp)
            ) {
                ImagenProducto(
                    producto = producto,
                    agotado = agotado,
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                DatosProducto(
                    producto = producto,
                    agotado = agotado,
                    nombreSiempreDosLineas = false,
                    modifier = Modifier.weight(1f)
                )
                // Sin el círculo de fondo: aquí no va encima de ninguna foto
                BotonFavoritoTarjeta(
                    esFavorito = esFavorito,
                    nombreProducto = producto.nombre,
                    alCambiarFavorito = alCambiarFavorito
                )
            }
        } else {
            // Box pone sus hijos uno encima de otro: primero la imagen y encima el corazón
            Box {
                // La imagen se descarga de la URL. Mientras carga (o si no hay URL) se ve el fondo gris
                ImagenProducto(
                    producto = producto,
                    agotado = agotado,
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f)
                )
                Surface(
                    shape = CircleShape,
                    // Color del tema un poco transparente: se adapta al modo oscuro y deja intuir la foto
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                ) {
                    BotonFavoritoTarjeta(
                        esFavorito = esFavorito,
                        nombreProducto = producto.nombre,
                        alCambiarFavorito = alCambiarFavorito
                    )
                }
            }
            // En la cuadrícula (no compacta) el nombre ocupa siempre 2 líneas (F7-12)
            DatosProducto(
                producto = producto,
                agotado = agotado,
                nombreSiempreDosLineas = true,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
private fun ImagenProducto(producto: Producto, agotado: Boolean, modifier: Modifier = Modifier) {
    AsyncImage(
        model = producto.imagen,
        contentDescription = stringResource(R.string.tienda_foto, producto.nombre),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .alpha(if (agotado) 0.5f else 1f)
    )
}

/**
 * Nombre, categoría, precio y disponibilidad.
 * [nombreSiempreDosLineas] (F7-12): en la cuadrícula el nombre ocupa siempre dos líneas, aunque
 * sea corto, para que todas las tarjetas de una fila midan lo mismo. En la fila compacta no hace falta.
 */
@Composable
private fun DatosProducto(
    producto: Producto,
    agotado: Boolean,
    nombreSiempreDosLineas: Boolean,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = producto.nombre,
            style = MaterialTheme.typography.titleMedium,
            minLines = if (nombreSiempreDosLineas) 2 else 1,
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

/**
 * Corazón para marcar o desmarcar el favorito. En la tarjeta grande va dentro de un círculo
 * semitransparente, encima de la foto; en la compacta, al final de la fila.
 * Va solo, sin texto, así que lleva contentDescription y stateDescription para TalkBack.
 */
@Composable
private fun BotonFavoritoTarjeta(
    esFavorito: Boolean,
    alCambiarFavorito: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    nombreProducto: String = ""
) {
    val estadoTalkBack = stringResource(
        if (esFavorito) R.string.favoritos_estado_marcado else R.string.favoritos_estado_no_marcado
    )

    // IconButton ya tiene una zona táctil de 48 dp y no abre el detalle al pulsarlo
    IconButton(
        onClick = { alCambiarFavorito(!esFavorito) },
        modifier = modifier.semantics { stateDescription = estadoTalkBack }
    ) {
        // El corazón «late» al marcarlo (F7-12)
        IconoFavorito(
            esFavorito = esFavorito,
            contentDescription = if (nombreProducto.isNotBlank()) {
                stringResource(
                    if (esFavorito) R.string.favoritos_quitar_producto else R.string.favoritos_anadir_producto,
                    nombreProducto
                )
            } else {
                stringResource(
                    if (esFavorito) R.string.favoritos_quitar else R.string.favoritos_anadir
                )
            },
            tint = MaterialTheme.colorScheme.primary
        )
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

@Preview(name = "Compacta y seleccionada", showBackground = true)
@Composable
private fun VistaPreviaTarjetaProductoCompacta() {
    PetWorldApplicationTheme {
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .width(340.dp)
                .padding(16.dp)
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
                compacta = true,
                seleccionada = true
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
                compacta = true
            )
        }
    }
}
