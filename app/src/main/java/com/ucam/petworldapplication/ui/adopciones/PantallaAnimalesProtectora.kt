package com.ucam.petworldapplication.ui.adopciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.ui.componentes.TarjetaAnimal
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.TopAppBar
import android.content.res.Configuration
import androidx.compose.ui.tooling.preview.Preview
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaAnimalesProtectora(
    alPulsarAnimal: (idAnimal: String) -> Unit,
    viewModel: AnimalesProtectoraViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoAnimalesProtectora(
        estado = estado,
        alPulsarAnimal = alPulsarAnimal,
        alPulsarReintentar = viewModel::cargarAnimales
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContenidoAnimalesProtectora(
    estado: EstadoAnimalesProtectora,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit
) {
    // Scaffold + TopAppBar: la barra superior se encarga del margen de la barra de estado
    Scaffold(
        topBar = {
            TopAppBar(title = { Text(stringResource(R.string.animales_protectora_titulo)) })
        }
    ) { margenes ->
        // "margenes" es el espacio que ocupa la barra superior: el contenido lo respeta
        Column(modifier = Modifier.padding(margenes)) {
            // Kotlin obliga a tratar los tres estados: no hay "else"
            when (estado) {
                EstadoAnimalesProtectora.Cargando -> MensajeCargando()
                EstadoAnimalesProtectora.Error -> MensajeError(alPulsarReintentar)
                is EstadoAnimalesProtectora.Exito ->
                    if (estado.animales.isEmpty()) {
                        MensajeVacio()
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

@Composable
private fun MensajeCargando() {
    val descripcion = stringResource(R.string.animales_protectora_cargando)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { contentDescription = descripcion },
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator()
    }
}

@Composable
private fun MensajeError(alPulsarReintentar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = stringResource(R.string.animales_protectora_error),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        Button(
            onClick = alPulsarReintentar,
            modifier = Modifier.heightIn(min = 48.dp)
        ) {
            Text(stringResource(R.string.animales_protectora_reintentar))
        }
    }
}

@Composable
private fun MensajeVacio() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = stringResource(R.string.animales_protectora_vacio),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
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
            alPulsarReintentar = {}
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
            alPulsarReintentar = {}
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
            alPulsarReintentar = {}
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
            alPulsarReintentar = {}
        )
    }
}
