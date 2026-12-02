package com.ucam.petworldapplication.ui.inicio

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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Sexo
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio
import com.ucam.petworldapplication.ui.componentes.TarjetaAnimal
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaInicio(
    alPulsarAnimal: (idAnimal: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: InicioViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoInicio(
        estado = estado,
        alPulsarAnimal = alPulsarAnimal,
        alPulsarReintentar = viewModel::cargarInicio,
        modifier = modifier
    )
}

@Composable
private fun ContenidoInicio(
    estado: EstadoInicio,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            BarraSuperior(titulo = stringResource(R.string.inicio_titulo))
        },
        modifier = modifier
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            when (val estadoActual = estado) {
                EstadoInicio.Cargando ->
                    MensajeCargando(stringResource(R.string.inicio_cargando))

                EstadoInicio.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.inicio_error),
                        alPulsarReintentar = alPulsarReintentar
                    )

                is EstadoInicio.Exito ->
                    CuadriculaInicio(
                        recomendados = estadoActual.recomendados,
                        alPulsarAnimal = alPulsarAnimal
                    )
            }
        }
    }
}

@Composable
private fun CuadriculaInicio(
    recomendados: List<Animal>,
    alPulsarAnimal: (String) -> Unit
) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // Subtítulo e introducción
        item(span = { GridItemSpan(maxLineSpan) }, key = "subtitulo_inicio") {
            Text(
                text = stringResource(R.string.inicio_subtitulo),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Título de la sección de recomendados
        item(span = { GridItemSpan(maxLineSpan) }, key = "titulo_recomendados") {
            Text(
                text = stringResource(R.string.inicio_seccion_destacados),
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        if (recomendados.isEmpty()) {
            item(span = { GridItemSpan(maxLineSpan) }, key = "sin_destacados") {
                MensajeVacio(mensaje = stringResource(R.string.inicio_sin_destacados))
            }
        } else {
            items(recomendados, key = { it.id }) { animal ->
                TarjetaAnimal(
                    animal = animal,
                    alPulsar = { alPulsarAnimal(animal.id) }
                )
            }
        }
    }
}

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
    )
)

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaPantallaInicio() {
    PetWorldApplicationTheme {
        ContenidoInicio(
            estado = EstadoInicio.Exito(animalesRecomendadosEjemplo),
            alPulsarAnimal = {},
            alPulsarReintentar = {}
        )
    }
}

@Preview(name = "Sin recomendados", showBackground = true)
@Composable
private fun VistaPreviaPantallaInicioSinRecomendados() {
    PetWorldApplicationTheme {
        ContenidoInicio(
            estado = EstadoInicio.Exito(emptyList()),
            alPulsarAnimal = {},
            alPulsarReintentar = {}
        )
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaPantallaInicioCargando() {
    PetWorldApplicationTheme {
        ContenidoInicio(
            estado = EstadoInicio.Cargando,
            alPulsarAnimal = {},
            alPulsarReintentar = {}
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaPantallaInicioError() {
    PetWorldApplicationTheme {
        ContenidoInicio(
            estado = EstadoInicio.Error,
            alPulsarAnimal = {},
            alPulsarReintentar = {}
        )
    }
}
