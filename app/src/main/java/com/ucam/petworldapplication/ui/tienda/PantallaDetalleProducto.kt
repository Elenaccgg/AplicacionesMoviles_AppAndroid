package com.ucam.petworldapplication.ui.tienda

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.componentes.SolicitadorPermisoNotificaciones
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.componentes.AccionesProducto
import com.ucam.petworldapplication.ui.tienda.componentes.InfoPrincipalProducto
import com.ucam.petworldapplication.ui.tienda.componentes.SeccionesDetalleProducto

/**
 * Ficha de un producto de la Tienda. Se usa como pantalla propia (RutaDetalleProducto,
 * desde «Mis favoritos») y, en pantallas anchas, como panel de detalle junto a la Tienda (F7-01).
 * [alVolver] es null cuando la lista se ve al lado: entonces no hay flecha de volver.
 */
@Composable
fun PantallaDetalleProducto(
    idProducto: String,
    alVolver: (() -> Unit)?,
    modifier: Modifier = Modifier,
    // key = idProducto: cada producto tiene su propio ViewModel, aunque se elijan varios seguidos
    viewModel: DetalleProductoViewModel =
        hiltViewModel<DetalleProductoViewModel, DetalleProductoViewModel.Fabrica>(key = idProducto) { fabrica ->
            fabrica.crear(idProducto)
        }
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val esFavorito by viewModel.esFavorito.collectAsStateWithLifecycle()

    var solicitarPermisoNotificaciones by remember { mutableStateOf(false) }

    SolicitadorPermisoNotificaciones(
        solicitar = solicitarPermisoNotificaciones,
        alResponderPermiso = { concedido ->
            solicitarPermisoNotificaciones = false
            if (concedido) {
                viewModel.alternarSuscripcionStock()
            }
        }
    )

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.detalle_producto_titulo),
                alVolver = alVolver
            )
        },
        modifier = modifier
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            when (val estadoActual = estado) {
                EstadoDetalleProducto.Cargando ->
                    MensajeCargando(stringResource(R.string.detalle_producto_cargando))

                EstadoDetalleProducto.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.detalle_producto_error),
                        alPulsarReintentar = viewModel::cargarProducto
                    )

                EstadoDetalleProducto.NoEncontrado ->
                    MensajeVacio(
                        mensaje = stringResource(R.string.detalle_producto_no_encontrado),
                        icono = R.drawable.ic_tienda
                    )

                is EstadoDetalleProducto.Exito ->
                    ContenidoDetalleProducto(
                        producto = estadoActual.producto,
                        suscritoAvisoStock = estadoActual.suscritoAvisoStock,
                        alAlternarAvisoStock = {
                            // Al desuscribirse no hace falta pedir permiso; solo se solicita al suscribirse
                            if (estadoActual.suscritoAvisoStock) {
                                viewModel.alternarSuscripcionStock()
                            } else {
                                solicitarPermisoNotificaciones = true
                            }
                        },
                        esFavorito = esFavorito,
                        alCambiarFavorito = viewModel::marcarFavorito
                    )
            }
        }
    }
}

@Composable
private fun ContenidoDetalleProducto(
    producto: Producto,
    suscritoAvisoStock: Boolean = false,
    alAlternarAvisoStock: () -> Unit = {},
    esFavorito: Boolean,
    alCambiarFavorito: (Boolean) -> Unit
) {
    // F7-01: se mira el ancho disponible y no el de la ventana. Así, cuando la ficha va en
    // el panel de detalle junto a la lista (tablet en horizontal), solo usa 2 columnas si caben
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val esPantallaAncha = maxWidth >= ANCHO_DOS_COLUMNAS

        if (esPantallaAncha) {
            // Pantalla ancha (tablet o móvil en horizontal): 2 columnas
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    // Arriba y no centrada: así la foto empieza a la altura del nombre (F7-12)
                    contentAlignment = Alignment.TopCenter
                ) {
                    ImagenProducto(producto = producto)
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoPrincipalProducto(producto = producto)
                    SeccionesDetalleProducto(producto = producto)
                    AccionesProducto(
                        producto = producto,
                        suscritoAvisoStock = suscritoAvisoStock,
                        alAlternarAvisoStock = alAlternarAvisoStock,
                        esFavorito = esFavorito,
                        alCambiarFavorito = alCambiarFavorito
                    )
                }
            }
        } else {
            // Móvil en vertical: 1 columna con scroll
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                ImagenProducto(
                    producto = producto,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    InfoPrincipalProducto(producto = producto)
                    SeccionesDetalleProducto(producto = producto)
                    AccionesProducto(
                        producto = producto,
                        suscritoAvisoStock = suscritoAvisoStock,
                        alAlternarAvisoStock = alAlternarAvisoStock,
                        esFavorito = esFavorito,
                        alCambiarFavorito = alCambiarFavorito
                    )
                }
            }
        }
    }
}

// A partir de este ancho, la ficha se reparte en 2 columnas (el mismo límite que una ventana mediana)
private val ANCHO_DOS_COLUMNAS: Dp = 600.dp

/** Imagen del producto. Si está agotado se ve atenuada, igual que en la tarjeta de la Tienda. */
@Composable
private fun ImagenProducto(producto: Producto, modifier: Modifier = Modifier) {
    val agotado = producto.stock <= 0

    AsyncImage(
        model = producto.imagen,
        contentDescription = stringResource(R.string.tienda_foto, producto.nombre),
        contentScale = ContentScale.Crop,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(4f / 3f)
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .alpha(if (agotado) 0.5f else 1f)
    )
}

// ---------- Previews ----------

// Mismos datos que producto-01 de docs/datos
private val productoEjemplo = Producto(
    id = "producto-01",
    nombre = "Pienso adulto para perro",
    descripcion = "Pienso completo con pollo y arroz para perros adultos. Saco de 3 kg.",
    precio = 24.9,
    categoria = CategoriaProducto.ALIMENTACION,
    tipoAnimal = Especie.PERRO,
    imagen = "https://images.unsplash.com/photo-1591946559594-8c6d3b7391eb?w=800&q=80&auto=format&fit=crop",
    stock = 40
)

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaDetalleProducto() {
    PetWorldApplicationTheme {
        ContenidoDetalleProducto(
            producto = productoEjemplo,
            esFavorito = false,
            alCambiarFavorito = {}
        )
    }
}

@Preview(name = "Agotado claro", showBackground = true)
@Preview(name = "Agotado oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaDetalleProductoAgotado() {
    PetWorldApplicationTheme {
        // Sin tipo de animal, para ver también "Todos los animales"
        ContenidoDetalleProducto(
            producto = productoEjemplo.copy(stock = 0, tipoAnimal = null),
            suscritoAvisoStock = false,
            esFavorito = true,
            alCambiarFavorito = {}
        )
    }
}

@Preview(name = "Agotado suscrito", showBackground = true)
@Composable
private fun VistaPreviaDetalleProductoAgotadoSuscrito() {
    PetWorldApplicationTheme {
        ContenidoDetalleProducto(
            producto = productoEjemplo.copy(stock = 0, tipoAnimal = null),
            suscritoAvisoStock = true,
            esFavorito = true,
            alCambiarFavorito = {}
        )
    }
}