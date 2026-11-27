package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.ui.componentes.MapaBase

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaProtectorasViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    MapaBase(
        modifier = modifier,
        protectoras = estado.protectoras
    ) {
        Button(onClick = { alPulsarProtectora("protectora-01") }) {
            Text("Ver animales de una protectora")
        }
    }
}
