package com.ucam.petworldapplication.ui.adopciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.ui.componentes.TarjetaAnimal
import androidx.compose.material3.Scaffold
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.componentes.MensajeVacio

@Composable
fun PantallaAnimalesProtectora(
    alPulsarAnimal: (idAnimal: String) -> Unit,
    alVolver: () -> Unit,
    viewModel: AnimalesProtectoraViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoAnimalesProtectora(
        estado = estado,
        alPulsarAnimal = alPulsarAnimal,
        alPulsarReintentar = viewModel::cargarAnimales,
        alVolver = alVolver
    )
}

@Composable
private fun ContenidoAnimalesProtectora(
    estado: EstadoAnimalesProtectora,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit,
    alVolver: () -> Unit
) {
    // Scaffold + BarraSuperior: la barra superior se encarga del margen de la barra de estado
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.animales_protectora_titulo),
                alVolver = alVolver
            )
        }
    ) { margenes ->
        Column(modifier = Modifier.padding(margenes)) {
            // Kotlin obliga a tratar los tres estados: no hay "else"
            when (estado) {
                EstadoAnimalesProtectora.Cargando ->
                    MensajeCargando(stringResource(R.string.animales_protectora_cargando))
                EstadoAnimalesProtectora.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.animales_protectora_error),
                        alPulsarReintentar = alPulsarReintentar
                    )
                is EstadoAnimalesProtectora.Exito ->
                    if (estado.animales.isEmpty()) {
                        MensajeVacio(stringResource(R.string.animales_protectora_vacio))
                    } else {
                        CuadriculaAnimales(estado.animales, alPulsarAnimal)
                    }
            }
        }
    }
}

@Composable
private fun CuadriculaAnimales(
    animales: List<Animal>,
    alPulsarAnimal: (String) -> Unit
) {
    // Adaptive: tantas columnas como quepan con al menos 160 dp cada una
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 160.dp),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        // key = id: Compose identifica cada tarjeta y no se confunde si la lista cambia
        items(animales, key = { it.id }) { animal ->
            TarjetaAnimal(
                animal = animal,
                alPulsar = { alPulsarAnimal(animal.id) }
            )
        }
    }
}

private val animalesDePrueba = listOf(
    Animal(id = "1", nombre = "Bruno", especie = Especie.PERRO, edadMeses = 36),
    Animal(id = "2", nombre = "Salem", especie = Especie.GATO, edadMeses = 8),
    Animal(id = "3", nombre = "Copito", especie = Especie.CONEJO, edadMeses = 14)
)

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaAnimalesProtectora() {
    PetWorldApplicationTheme {
        ContenidoAnimalesProtectora(
            estado = EstadoAnimalesProtectora.Exito(animalesDePrueba),
            alPulsarAnimal = {},
            alPulsarReintentar = {},
            alVolver = {}
        )
    }
}

@Preview(name = "Cargando", showBackground = true)
@Composable
private fun VistaPreviaAnimalesCargando() {
    PetWorldApplicationTheme {
        ContenidoAnimalesProtectora(
            estado = EstadoAnimalesProtectora.Cargando,
            alPulsarAnimal = {},
            alPulsarReintentar = {},
            alVolver = {}
        )
    }
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaAnimalesError() {
    PetWorldApplicationTheme {
        ContenidoAnimalesProtectora(
            estado = EstadoAnimalesProtectora.Error,
            alPulsarAnimal = {},
            alPulsarReintentar = {},
            alVolver = {}
        )
    }
}

@Preview(name = "Vacío", showBackground = true)
@Composable
private fun VistaPreviaAnimalesVacio() {
    PetWorldApplicationTheme {
        ContenidoAnimalesProtectora(
            estado = EstadoAnimalesProtectora.Exito(emptyList()),
            alPulsarAnimal = {},
            alPulsarReintentar = {},
            alVolver = {}
        )
    }
}
