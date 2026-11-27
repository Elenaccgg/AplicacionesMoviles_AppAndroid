package com.ucam.petworldapplication.ui.protectoras

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfo
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.window.core.layout.WindowSizeClass
import com.ucam.petworldapplication.R

@Composable
fun PantallaMapaProtectoras(
    idProtectora: String?,
    alPulsarProtectora: (idProtectora: String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: MapaProtectorasViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    val claseVentana = currentWindowAdaptiveInfo().windowSizeClass
    val esPantallaAncha = claseVentana.isWidthAtLeastBreakpoint(WindowSizeClass.WIDTH_DP_MEDIUM_LOWER_BOUND)

    when {
        estado.cargando && estado.protectoras.isEmpty() -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        estado.error != null && estado.protectoras.isEmpty() -> {
            Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.mapa_error_titulo),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = estado.error ?: "",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Button(onClick = { viewModel.cargarProtectoras(idProtectora) }) {
                        Text(stringResource(R.string.mapa_boton_reintentar))
                    }
                }
            }
        }
        else -> {
            if (esPantallaAncha) {
                VistaMapaAncha(
                    protectoras = estado.protectoras,
                    seleccionada = estado.protectoraSeleccionada,
                    alSeleccionar = { viewModel.alSeleccionarProtectora(it) },
                    alVerAnimales = alPulsarProtectora,
                    modifier = modifier
                )
            } else {
                VistaMapaEstrecha(
                    protectoras = estado.protectoras,
                    seleccionada = estado.protectoraSeleccionada,
                    alSeleccionar = { viewModel.alSeleccionarProtectora(it) },
                    alVerAnimales = alPulsarProtectora,
                    modifier = modifier
                )
            }
        }
    }
}
