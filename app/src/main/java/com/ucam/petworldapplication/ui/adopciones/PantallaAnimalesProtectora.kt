package com.ucam.petworldapplication.ui.adopciones

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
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

@Composable
private fun ContenidoAnimalesProtectora(
    estado: EstadoAnimalesProtectora,
    alPulsarAnimal: (String) -> Unit,
    alPulsarReintentar: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize()) {
        // statusBarsPadding: la app dibuja de borde a borde y esto evita pisar la barra de estado
        Column(modifier = Modifier.statusBarsPadding()) {
            Text(
                text = stringResource(R.string.animales_protectora_titulo),
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp)
            )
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
