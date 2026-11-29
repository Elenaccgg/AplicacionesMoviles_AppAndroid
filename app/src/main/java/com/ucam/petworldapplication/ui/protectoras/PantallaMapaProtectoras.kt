package com.ucam.petworldapplication.ui.protectoras

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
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
    val estadoActual by rememberUpdatedState(estado)
    val contexto = LocalContext.current
    val cicloVidaOwner = LocalLifecycleOwner.current

    // Lanzador para solicitar el permiso de ubicación aproximada en tiempo de ejecución
    val lanzadorPermiso = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { concedido ->
        viewModel.alCambiarEstadoPermisoUbicacion(concedido)
    }

    // Solicitar el permiso una sola vez al acceder a la pantalla del mapa (nunca al iniciar la app)
    LaunchedEffect(Unit) {
        val tienePermiso = ContextCompat.checkSelfPermission(
            contexto,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        if (tienePermiso) {
            viewModel.alCambiarEstadoPermisoUbicacion(true)
        } else {
            lanzadorPermiso.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
        }
    }

    // Observar el ciclo de vida para recomprobar el permiso con estado actualizado (ON_RESUME)
    DisposableEffect(cicloVidaOwner) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                val tienePermiso = ContextCompat.checkSelfPermission(
                    contexto,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ) == PackageManager.PERMISSION_GRANTED
                if (tienePermiso != estadoActual.permisoUbicacionConcedido) {
                    viewModel.alCambiarEstadoPermisoUbicacion(tienePermiso)
                }
            }
        }
        cicloVidaOwner.lifecycle.addObserver(observador)
        onDispose {
            cicloVidaOwner.lifecycle.removeObserver(observador)
        }
    }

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
                    distancias = estado.distancias,
                    permisoUbicacionConcedido = estado.permisoUbicacionConcedido,
                    alSeleccionar = { viewModel.alSeleccionarProtectora(it) },
                    alVerAnimales = alPulsarProtectora,
                    modifier = modifier
                )
            } else {
                val seleccionadaId = estado.protectoraSeleccionada?.id
                VistaMapaEstrecha(
                    protectoras = estado.protectoras,
                    seleccionada = estado.protectoraSeleccionada,
                    distanciaSeleccionada = if (seleccionadaId != null) estado.distancias[seleccionadaId] else null,
                    permisoUbicacionConcedido = estado.permisoUbicacionConcedido,
                    alSeleccionar = { viewModel.alSeleccionarProtectora(it) },
                    alVerAnimales = alPulsarProtectora,
                    modifier = modifier
                )
            }
        }
    }
}
