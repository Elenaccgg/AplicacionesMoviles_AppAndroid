package com.ucam.petworldapplication.ui.tienda

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.componentes.TarjetaFavorito

/**
 * «Mis favoritos» (F6-06): productos marcados como favoritos, primero los más recientes.
 * Se abre desde el Perfil. La lista se actualiza sola: al quitar uno, desaparece.
 */
@Composable
fun PantallaMisFavoritos(
    alVolver: () -> Unit,
    alPulsarProducto: (idProducto: String) -> Unit,
    alIrATienda: () -> Unit,
    viewModel: MisFavoritosViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoMisFavoritos(
        estado = estado,
        alVolver = alVolver,
        alPulsarProducto = alPulsarProducto,
        alQuitarFavorito = viewModel::quitarFavorito,
        alIrATienda = alIrATienda
    )
}

// Solo dibuja lo que le dice el estado. Al no depender del ViewModel,
// se puede ver en la vista previa sin Room
@Composable
private fun ContenidoMisFavoritos(
    estado: EstadoMisFavoritos,
    alVolver: () -> Unit,
    alPulsarProducto: (String) -> Unit,
    alQuitarFavorito: (String) -> Unit,
    alIrATienda: () -> Unit
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.mis_favoritos_titulo),
                alVolver = alVolver
            )
        }
    ) { margenes ->
        Column(
            modifier = Modifier
                .padding(margenes)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (estado) {
                EstadoMisFavoritos.Cargando ->
                    MensajeCargando(stringResource(R.string.mis_favoritos_cargando))

                EstadoMisFavoritos.Error ->
                    MensajeError(mensaje = stringResource(R.string.mis_favoritos_error))

                is EstadoMisFavoritos.Exito ->
                    if (estado.productos.isEmpty()) {
                        SinFavoritos(alIrATienda = alIrATienda)
                    } else {
                        // En pantallas anchas la lista no pasa de 600 dp y queda centrada
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // key = id: Compose sabe qué fila es cada producto,
                            // así al quitar uno solo desaparece ese
                            items(estado.productos, key = { it.id }) { producto ->
                                TarjetaFavorito(
                                    producto = producto,
                                    alPulsar = { alPulsarProducto(producto.id) },
                                    alQuitarFavorito = { alQuitarFavorito(producto.id) },
                                    // Las filas se deslizan suavemente al quitar una
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }
                    }
            }
        }
    }
}

/**
 * Sin favoritos: explica cómo añadirlos e invita a ir a la Tienda.
 * No usa MensajeVacio porque ocupa toda la pantalla y dejaría el botón fuera (igual que «Mis visitas»).
 */
@Composable
private fun SinFavoritos(alIrATienda: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.mis_favoritos_vacio),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = alIrATienda) {
            Text(stringResource(R.string.mis_favoritos_ir_tienda))
        }
    }
}

// ---------- Previews ----------

// Uno disponible y otro agotado, con los mismos ids que docs/datos
private val favoritosEjemplo = listOf(
    Producto(
        id = "producto-01",
        nombre = "Pienso adulto para perro",
        precio = 24.9,
        categoria = CategoriaProducto.ALIMENTACION,
        stock = 40
    ),
    Producto(
        id = "producto-12",
        nombre = "Arnés y correa para gatos",
        precio = 15.95,
        categoria = CategoriaProducto.ACCESORIOS,
        stock = 0
    )
)

@Composable
private fun VistaPrevia(estado: EstadoMisFavoritos) {
    PetWorldApplicationTheme {
        ContenidoMisFavoritos(
            estado = estado,
            alVolver = {},
            alPulsarProducto = {},
            alQuitarFavorito = {},
            alIrATienda = {}
        )
    }
}

@Preview(name = "Con favoritos claro", showBackground = true)
@Preview(name = "Con favoritos oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaConFavoritos() {
    VistaPrevia(EstadoMisFavoritos.Exito(favoritosEjemplo))
}

@Preview(name = "Vacío", showBackground = true)
@Composable
private fun VistaPreviaVacio() {
    VistaPrevia(EstadoMisFavoritos.Exito(emptyList()))
}