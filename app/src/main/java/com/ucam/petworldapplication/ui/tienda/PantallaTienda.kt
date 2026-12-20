package com.ucam.petworldapplication.ui.tienda

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.GrupoFiltro
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.componentes.PanelFiltros
import com.ucam.petworldapplication.ui.componentes.SinResultadosFiltros
import com.ucam.petworldapplication.ui.componentes.etiqueta
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.componentes.TarjetaProducto

/**
 * Pestaña Tienda: cuadrícula con todos los productos, también los agotados,
 * y filtros por tipo de animal y categoría (F6-04).
 * No conoce la navegación: avisa con alPulsarProducto y NavegacionApp abre el detalle.
 */
@Composable
fun PantallaTienda(
    alPulsarProducto: (idProducto: String) -> Unit,
    // F7-10: producto abierto al lado (solo en dos paneles) y si la lista va en tarjetas compactas
    idProductoElegido: String? = null,
    listaCompacta: Boolean = false,
    viewModel: TiendaViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val idsFavoritos by viewModel.idsFavoritos.collectAsStateWithLifecycle()

    ContenidoTienda(
        estado = estado,
        idsFavoritos = idsFavoritos,
        alPulsarProducto = alPulsarProducto,
        alCambiarFavorito = viewModel::marcarFavorito,
        alPulsarReintentar = viewModel::cargarProductos,
        accionesFiltros = AccionesFiltrosTienda(
            alPulsarTipoAnimal = viewModel::alternarTipoAnimal,
            alPulsarCategoria = viewModel::alternarCategoria,
            alLimpiar = viewModel::limpiarFiltros
        ),
        idProductoElegido = idProductoElegido,
        listaCompacta = listaCompacta
    )
}

/** Lo que pasa al pulsar cada chip o "Limpiar filtros", agrupado para no pasar tres funciones sueltas. */
private class AccionesFiltrosTienda(
    val alPulsarTipoAnimal: (Especie) -> Unit = {},
    val alPulsarCategoria: (CategoriaProducto) -> Unit = {},
    val alLimpiar: () -> Unit = {}
)

/** Separado de PantallaTienda para poder hacer previews sin ViewModel. */
@Composable
private fun ContenidoTienda(
    estado: EstadoTienda,
    idsFavoritos: Set<String>,
    alPulsarProducto: (String) -> Unit,
    alCambiarFavorito: (idProducto: String, esFavorito: Boolean) -> Unit,
    alPulsarReintentar: () -> Unit,
    accionesFiltros: AccionesFiltrosTienda,
    idProductoElegido: String? = null,
    listaCompacta: Boolean = false
) {
    // Es una pestaña, así que la barra superior no lleva flecha de volver
    Scaffold(
        topBar = { BarraSuperior(titulo = stringResource(R.string.tienda_titulo)) }
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            // Kotlin obliga a tratar los tres estados: no hay "else"
            when (estado) {
                EstadoTienda.Cargando ->
                    MensajeCargando(stringResource(R.string.tienda_cargando))

                EstadoTienda.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.tienda_error),
                        alPulsarReintentar = alPulsarReintentar
                    )

                is EstadoTienda.Exito ->
                    // Si la tienda no tiene productos, no tiene sentido mostrar los filtros
                    if (estado.tiendaSinProductos) {
                        MensajeVacio(
                            mensaje = stringResource(R.string.tienda_vacio),
                            icono = R.drawable.ic_tienda
                        )
                    } else {
                        CuadriculaProductos(
                            estado = estado,
                            idsFavoritos = idsFavoritos,
                            alPulsarProducto = alPulsarProducto,
                            alCambiarFavorito = alCambiarFavorito,
                            accionesFiltros = accionesFiltros,
                            idProductoElegido = idProductoElegido,
                            listaCompacta = listaCompacta
                        )
                    }
            }
        }
    }
}

@Composable
private fun CuadriculaProductos(
    estado: EstadoTienda.Exito,
    idsFavoritos: Set<String>,
    alPulsarProducto: (String) -> Unit,
    alCambiarFavorito: (idProducto: String, esFavorito: Boolean) -> Unit,
    accionesFiltros: AccionesFiltrosTienda,
    idProductoElegido: String?,
    listaCompacta: Boolean
) {
    // Adaptive: tantas columnas como quepan con al menos 160 dp cada una
    // (2 en móvil, más en horizontal o en tablet), igual que el catálogo de animales.
    // Compacta (F7-10): una columna de tarjetas en fila, más juntas
    LazyVerticalGrid(
        columns = if (listaCompacta) GridCells.Fixed(1) else GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(if (listaCompacta) 8.dp else 16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // F6-04: los filtros ocupan toda la fila y se desplazan junto con los productos
        item(span = { GridItemSpan(maxLineSpan) }, key = "filtros") {
            PanelFiltrosTienda(filtros = estado.filtros, acciones = accionesFiltros)
        }

        if (estado.productos.isEmpty()) {
            // Hay productos en la tienda, pero ninguno cumple los filtros
            item(span = { GridItemSpan(maxLineSpan) }, key = "sin_resultados") {
                SinResultadosFiltros(
                    mensaje = stringResource(R.string.tienda_sin_resultados),
                    alLimpiar = accionesFiltros.alLimpiar
                )
            }
        } else {
            // key = id: Compose identifica cada tarjeta y no se confunde si la lista cambia
            items(estado.productos, key = { it.id }) { producto ->
                TarjetaProducto(
                    producto = producto,
                    // in: ¿está el id de este producto entre los favoritos?
                    esFavorito = producto.id in idsFavoritos,
                    alPulsar = { alPulsarProducto(producto.id) },
                    // La tarjeta solo dice true o false; aquí se añade de qué producto es
                    alCambiarFavorito = { esFavorito ->
                        alCambiarFavorito(
                            producto.id,
                            esFavorito
                        )
                    },
                    seleccionada = producto.id == idProductoElegido,
                    compacta = listaCompacta
                )
            }
        }
    }
}

/** Los filtros de la Tienda (tipo de animal y categoría) dentro del panel común. */
@Composable
private fun PanelFiltrosTienda(filtros: FiltrosTienda, acciones: AccionesFiltrosTienda) {
    PanelFiltros(numeroActivos = filtros.numeroActivos, alLimpiar = acciones.alLimpiar) {
        GrupoFiltro(
            titulo = R.string.filtros_tipo_animal,
            opciones = Especie.entries,
            seleccionadas = filtros.tiposAnimal,
            etiqueta = { it.etiqueta() },
            alPulsar = acciones.alPulsarTipoAnimal
        )
        GrupoFiltro(
            titulo = R.string.filtros_categoria,
            opciones = CategoriaProducto.entries,
            seleccionadas = filtros.categorias,
            etiqueta = { it.etiqueta() },
            alPulsar = acciones.alPulsarCategoria
        )
    }
}

// ---------- Previews ----------

private val productosDePrueba = listOf(
    Producto(
        id = "1", nombre = "Pienso para perro adulto", precio = 12.5,
        categoria = CategoriaProducto.ALIMENTACION, tipoAnimal = Especie.PERRO, stock = 8
    ),
    Producto(
        id = "2", nombre = "Pelota mordedor", precio = 4.99,
        categoria = CategoriaProducto.JUGUETES, tipoAnimal = Especie.PERRO, stock = 0
    ),
    Producto(
        id = "3", nombre = "Champú suave", precio = 7.25,
        categoria = CategoriaProducto.HIGIENE, stock = 3
    ),
    Producto(
        id = "4", nombre = "Rascador", precio = 15.0,
        categoria = CategoriaProducto.ACCESORIOS, tipoAnimal = Especie.GATO, stock = 5
    )
)

@Composable
private fun VistaPrevia(estado: EstadoTienda) {
    PetWorldApplicationTheme {
        ContenidoTienda(
            estado = estado,
            // El producto "1" sale marcado, para ver los dos corazones en la vista previa
            idsFavoritos = setOf("1"),
            alPulsarProducto = {},
            // _ significa «este parámetro no lo uso»: no hace nada con los dos que recibe
            alCambiarFavorito = { _, _ -> },
            alPulsarReintentar = {},
            accionesFiltros = AccionesFiltrosTienda()
        )
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaTienda() {
    VistaPrevia(EstadoTienda.Exito(productosDePrueba))
}

@Preview(name = "Con filtros", showBackground = true)
@Composable
private fun VistaPreviaTiendaConFiltros() {
    // Filtro "Gato": sale el rascador y también el champú, que sirve para cualquier animal
    VistaPrevia(
        EstadoTienda.Exito(
            productos = productosDePrueba.filter { it.id == "3" || it.id == "4" },
            filtros = FiltrosTienda(tiposAnimal = setOf(Especie.GATO)),
            tiendaSinProductos = false
        )
    )
}

@Preview(name = "Sin resultados", showBackground = true)
@Composable
private fun VistaPreviaTiendaSinResultados() {
    VistaPrevia(
        EstadoTienda.Exito(
            productos = emptyList(),
            filtros = FiltrosTienda(
                tiposAnimal = setOf(Especie.CONEJO),
                categorias = setOf(CategoriaProducto.SALUD)
            ),
            tiendaSinProductos = false
        )
    )
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaTiendaCargando() {
    VistaPrevia(EstadoTienda.Cargando)
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaTiendaError() {
    VistaPrevia(EstadoTienda.Error)
}

@Preview(name = "Vacía", showBackground = true)
@Composable
private fun VistaPreviaTiendaVacia() {
    VistaPrevia(EstadoTienda.Exito(emptyList()))
}