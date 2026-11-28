package com.ucam.petworldapplication.ui.perfil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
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
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaPerfil(
    alAbrirAjustes: () -> Unit,
    alCerrarSesion: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoPerfil(
        estado = estado,
        alReintentar = viewModel::cargarPerfil,
        alAbrirAjustes = alAbrirAjustes,
        alCerrarSesion = alCerrarSesion
    )
}

// Solo dibuja lo que le dice el estado. Al no depender del ViewModel,
// se puede ver en la vista previa sin Firebase
@Composable
private fun ContenidoPerfil(
    estado: EstadoPerfil,
    alReintentar: () -> Unit,
    alAbrirAjustes: () -> Unit,
    alCerrarSesion: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            // En ventanas anchas el contenido no pasa de 600 dp y queda centrado
            modifier = Modifier
                .widthIn(max = 600.dp)
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.destino_perfil),
                style = MaterialTheme.typography.headlineMedium
            )

            when {
                estado.cargando -> CircularProgressIndicator()

                estado.error != null -> {
                    Text(
                        text = stringResource(estado.error),
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center
                    )
                    Button(onClick = alReintentar) {
                        Text(stringResource(R.string.perfil_boton_reintentar))
                    }
                }

                else -> {
                    Text(
                        text = estado.nombre,
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = estado.correo,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Ajustes se muestra siempre: aunque falle el perfil, se puede
            // cambiar el tema o cerrar sesión
            OutlinedButton(
                onClick = alAbrirAjustes,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.perfil_boton_ajustes))
            }

            // Provisional (F2-04): pasa a Ajustes en el paso 4 de F2-05
            OutlinedButton(
                onClick = alCerrarSesion,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.ajustes_boton_cerrar_sesion))
            }

            // Aquí irán «Mis solicitudes» (F5-09), «Mis visitas» (F5-12)
            // y «Mis favoritos» (F6-06)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VistaPreviaPerfil() {
    PetWorldApplicationTheme {
        ContenidoPerfil(
            estado = EstadoPerfil(
                cargando = false,
                nombre = "Alfonso",
                correo = "alfonso@ejemplo.com"
            ),
            alReintentar = {},
            alAbrirAjustes = {},
            alCerrarSesion = {}
        )
    }
}