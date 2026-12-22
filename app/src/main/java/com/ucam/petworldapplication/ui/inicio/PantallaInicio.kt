package com.ucam.petworldapplication.ui.inicio

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.componentes.TarjetaAnimal
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.tienda.componentes.TarjetaProducto
import java.text.DateFormat
import java.util.Date

/** A dónde lleva cada cosa que se puede pulsar en el Inicio. Se agrupan para no pasar diez parámetros. */
data class AccionesInicio(
    val alPulsarAnimal: (idAnimal: String) -> Unit = {},
    val alPulsarProducto: (idProducto: String) -> Unit = {},
    val alAbrirAdopciones: () -> Unit = {},
    val alAbrirTienda: () -> Unit = {},
    val alAbrirMisSolicitudes: () -> Unit = {},
    val alAbrirMisFavoritos: () -> Unit = {},
    val alAbrirMisVisitas: () -> Unit = {}
)

@Composable
fun PantallaInicio(
    acciones: AccionesInicio,
    modifier: Modifier = Modifier,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Al volver de reservar, modificar o anular una visita, la tarjeta se pone al día
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refrescarProximaVisita()
    }

    ContenidoInicio(
        estado = estado,
        acciones = acciones,
        alCambiarFavorito = viewModel::marcarFavorito,
        alPulsarReintentar = viewModel::cargarInicio,
        modifier = modifier
    )
}

@Composable
private fun ContenidoInicio(
    estado: EstadoInicio,
    acciones: AccionesInicio,
    alCambiarFavorito: (idProducto: String, esFavorito: Boolean) -> Unit,
    alPulsarReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Surface da a los textos el color del tema (como en el Perfil, no hay Scaffold)
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = modifier.fillMaxSize()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            CabeceraInicio(nombre = estado.nombre)

            Column(
                // En pantallas anchas el contenido no pasa de 840 dp y queda centrado
                verticalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier
                    .widthIn(max = 840.dp)
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp)
            ) {
                AccesosRapidos(acciones)

                estado.proximaVisita?.let { visita ->
                    TarjetaProximaVisita(visita = visita, alPulsar = acciones.alAbrirMisVisitas)
                }

                SeccionRecomendados(
                    estado = estado,
                    alPulsarAnimal = acciones.alPulsarAnimal,
                    alPulsarReintentar = alPulsarReintentar,
                    alVerAdopciones = acciones.alAbrirAdopciones
                )

                if (estado.productosDestacados.isNotEmpty()) {
                    SeccionProductos(
                        productos = estado.productosDestacados,
                        idsFavoritos = estado.idsFavoritos,
                        alPulsarProducto = acciones.alPulsarProducto,
                        alCambiarFavorito = alCambiarFavorito,
                        alVerTienda = acciones.alAbrirTienda
                    )
                }
            }
        }
    }
}

/** Franja de color con el logotipo y el saludo. Llega hasta arriba, por detrás de la barra de estado. */
@Composable
private fun CabeceraInicio(nombre: String?) {
    val colorTexto = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .statusBarsPadding()
                .widthIn(max = 840.dp)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 28.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                // El logotipo es decoración: el nombre de la app ya está escrito al lado
                Image(
                    painter = painterResource(R.drawable.logo_petworld),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = stringResource(R.string.inicio_titulo),
                    style = MaterialTheme.typography.titleLarge,
                    color = colorTexto
                )
            }
            Text(
                text = if (nombre != null) {
                    stringResource(R.string.inicio_saludo, nombre)
                } else {
                    stringResource(R.string.inicio_saludo_sin_nombre)
                },
                style = MaterialTheme.typography.headlineMedium,
                color = colorTexto,
                modifier = Modifier.semantics { heading() }
            )
            Text(
                text = stringResource(R.string.inicio_subtitulo),
                style = MaterialTheme.typography.bodyLarge,
                color = colorTexto
            )
        }
    }
}

/** Cuatro botones grandes a las partes más usadas de la app. */
@Composable
private fun AccesosRapidos(acciones: AccionesInicio) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        AccesoRapido(R.drawable.ic_adopciones, R.string.inicio_acceso_adoptar, R.string.inicio_acceso_adoptar_descripcion, acciones.alAbrirAdopciones, Modifier.weight(1f))
        AccesoRapido(R.drawable.ic_tienda, R.string.inicio_acceso_tienda, R.string.inicio_acceso_tienda_descripcion, acciones.alAbrirTienda, Modifier.weight(1f))
        AccesoRapido(R.drawable.ic_solicitudes, R.string.inicio_acceso_solicitudes, R.string.inicio_acceso_solicitudes_descripcion, acciones.alAbrirMisSolicitudes, Modifier.weight(1f))
        AccesoRapido(R.drawable.ic_favorito_borde, R.string.inicio_acceso_favoritos, R.string.inicio_acceso_favoritos_descripcion, acciones.alAbrirMisFavoritos, Modifier.weight(1f))
    }
}

@Composable
private fun AccesoRapido(
    @DrawableRes icono: Int,
    @StringRes texto: Int,
    @StringRes descripcion: Int,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val etiqueta = stringResource(descripcion)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClickLabel = etiqueta, role = Role.Button, onClick = alPulsar)
            .padding(vertical = 4.dp)
    ) {
        // El icono es decoración: TalkBack lee el texto de debajo
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(width = 64.dp, height = 52.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
        ) {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(26.dp)
            )
        }
        Text(
            text = stringResource(texto),
            style = MaterialTheme.typography.labelMedium,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Tarjeta canela con la visita más cercana. Al pulsarla se abre «Mis visitas». */
@Composable
private fun TarjetaProximaVisita(visita: ProximaVisita, alPulsar: () -> Unit) {
    val colorTexto = MaterialTheme.colorScheme.onTertiaryContainer
    // «Bruno · Huellas de Murcia», o solo lo que se haya podido cargar
    val detalle = listOfNotNull(visita.nombreAnimal, visita.nombreProtectora).joinToString(" · ")

    Card(
        onClick = alPulsar,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = colorTexto
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.padding(16.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_visitas),
                contentDescription = null,
                modifier = Modifier.size(32.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.inicio_proxima_visita),
                    style = MaterialTheme.typography.titleMedium
                )
                if (detalle.isNotEmpty()) {
                    Text(text = detalle, style = MaterialTheme.typography.bodyMedium)
                }
                Text(
                    text = formatearFechaHora(visita.fechaHora),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_flecha_derecha),
                contentDescription = null
            )
        }
    }
}

/**
 * «Animales recomendados»: título con el enlace «Ver protectoras» y una fila que se desliza
 * en horizontal, igual que la de productos. O la carga, el error o el estado vacío.
 */
@Composable
private fun SeccionRecomendados(
    estado: EstadoInicio,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit,
    alVerAdopciones: () -> Unit
) {
    val descripcionCarga = stringResource(R.string.inicio_cargando)

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CabeceraSeccion(
            titulo = R.string.inicio_seccion_destacados,
            textoEnlace = R.string.inicio_ver_protectoras,
            alPulsarEnlace = alVerAdopciones
        )

        when {
            estado.cargando -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 160.dp)
                    .semantics { contentDescription = descripcionCarga }
            ) {
                CircularProgressIndicator()
            }

            estado.error -> MensajeError(
                mensaje = stringResource(R.string.inicio_error),
                alPulsarReintentar = alPulsarReintentar
            )

            estado.recomendados.isEmpty() ->
                MensajeVacio(mensaje = stringResource(R.string.inicio_sin_destacados))

            else -> FilaRecomendados(estado.recomendados, alPulsarAnimal)
        }
    }
}

/** Los animales en una fila que se desliza en horizontal, con el mismo ancho que los productos. */
@Composable
private fun FilaRecomendados(animales: List<Animal>, alPulsarAnimal: (String) -> Unit) {
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 4.dp)
    ) {
        items(animales, key = { it.id }) { animal ->
            TarjetaAnimal(
                animal = animal,
                alPulsar = { alPulsarAnimal(animal.id) },
                modifier = Modifier.width(160.dp)
            )
        }
    }
}

/** «Productos destacados»: una fila que se desliza en horizontal y el enlace «Ver tienda». */
@Composable
private fun SeccionProductos(
    productos: List<Producto>,
    idsFavoritos: Set<String>,
    alPulsarProducto: (String) -> Unit,
    alCambiarFavorito: (idProducto: String, esFavorito: Boolean) -> Unit,
    alVerTienda: () -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        CabeceraSeccion(
            titulo = R.string.inicio_seccion_productos,
            textoEnlace = R.string.inicio_ver_tienda,
            alPulsarEnlace = alVerTienda
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 4.dp)
        ) {
            items(productos, key = { it.id }) { producto ->
                TarjetaProducto(
                    producto = producto,
                    esFavorito = producto.id in idsFavoritos,
                    alPulsar = { alPulsarProducto(producto.id) },
                    alCambiarFavorito = { esFavorito -> alCambiarFavorito(producto.id, esFavorito) },
                    modifier = Modifier.width(160.dp)
                )
            }
        }
    }
}

// Título de sección con un enlace a la derecha («Ver tienda», «Ver protectoras»).
// TalkBack anuncia el título como encabezado y permite saltar de una sección a otra
@Composable
private fun CabeceraSeccion(
    @StringRes titulo: Int,
    @StringRes textoEnlace: Int,
    alPulsarEnlace: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = stringResource(titulo),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .weight(1f)
                .semantics { heading() }
        )
        TextButton(onClick = alPulsarEnlace) {
            Text(stringResource(textoEnlace))
        }
    }
}

private fun formatearFechaHora(fechaHora: Timestamp): String =
    DateFormat.getDateTimeInstance(DateFormat.FULL, DateFormat.SHORT).format(fechaHora.toDate())

// ---------- Previews ----------

private val animalesRecomendadosEjemplo = listOf(
    Animal(
        id = "animal-01",
        nombre = "Bruno",
        especie = Especie.PERRO,
        raza = "Labrador retriever",
        edadMeses = 36,
        tamano = Tamano.GRANDE,
        sexo = Sexo.MACHO,
        fotos = listOf("https://images.unsplash.com/photo-1552053831-71594a27632d?w=800&q=80&auto=format&fit=crop"),
        idProtectora = "protectora-01",
        disponible = true,
        destacado = true
    ),
    Animal(
        id = "animal-11",
        nombre = "Salem",
        especie = Especie.GATO,
        raza = "Europeo blanco y negro",
        edadMeses = 30,
        tamano = Tamano.MEDIANO,
        sexo = Sexo.MACHO,
        fotos = listOf("https://images.unsplash.com/photo-1498100152307-ce63fd6c5424?w=800&q=80&auto=format&fit=crop"),
        idProtectora = "protectora-02",
        disponible = true,
        destacado = true
    ),
    Animal(
        id = "animal-05",
        nombre = "Luna",
        especie = Especie.PERRO,
        raza = "Mestiza",
        edadMeses = 14,
        tamano = Tamano.MEDIANO,
        sexo = Sexo.HEMBRA,
        idProtectora = "protectora-01",
        disponible = true,
        destacado = true
    )
)

private val productosEjemplo = listOf(
    Producto(id = "p1", nombre = "Pienso para perro adulto", precio = 12.5, categoria = CategoriaProducto.ALIMENTACION, stock = 8),
    Producto(id = "p2", nombre = "Pelota mordedor", precio = 4.99, categoria = CategoriaProducto.JUGUETES, stock = 3)
)

private val estadoEjemplo = EstadoInicio(
    cargando = false,
    nombre = "Elena",
    recomendados = animalesRecomendadosEjemplo,
    productosDestacados = productosEjemplo,
    idsFavoritos = setOf("p2"),
    proximaVisita = ProximaVisita(
        fechaHora = Timestamp(Date(System.currentTimeMillis() + 3L * 24 * 60 * 60 * 1000)),
        nombreAnimal = "Bruno",
        nombreProtectora = "Huellas de Murcia"
    )
)

@Composable
private fun VistaPrevia(estado: EstadoInicio) {
    PetWorldApplicationTheme {
        ContenidoInicio(
            estado = estado,
            acciones = AccionesInicio(),
            alCambiarFavorito = { _, _ -> },
            alPulsarReintentar = {}
        )
    }
}

@Preview(name = "Claro", showBackground = true, heightDp = 1400)
@Preview(name = "Oscuro", showBackground = true, heightDp = 1400, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 1000)
@Composable
private fun VistaPreviaPantallaInicio() {
    VistaPrevia(estadoEjemplo)
}

@Preview(name = "Sin recomendados ni visita", showBackground = true, heightDp = 900)
@Composable
private fun VistaPreviaPantallaInicioSinRecomendados() {
    VistaPrevia(estadoEjemplo.copy(recomendados = emptyList(), proximaVisita = null))
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaPantallaInicioCargando() {
    VistaPrevia(EstadoInicio())
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaPantallaInicioError() {
    VistaPrevia(EstadoInicio(cargando = false, error = true))
}
