package com.ucam.petworldapplication.ui.perfil

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.ui.componentes.SelectorFoto
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import java.io.File

@Composable
fun PantallaPerfil(
    alAbrirAjustes: () -> Unit,
    alAbrirMisSolicitudes: () -> Unit,
    alAbrirMisVisitas: () -> Unit,
    alAbrirMisFavoritos: () -> Unit,
    viewModel: PerfilViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Si se ve el diálogo de cámara o galería. Es estado solo de la pantalla,
    // por eso vive aquí y no en el ViewModel. rememberSaveable lo conserva al girar
    var mostrarSelectorFoto by rememberSaveable { mutableStateOf(false) }

    ContenidoPerfil(
        estado = estado,
        alReintentar = viewModel::cargarPerfil,
        alCambiarFoto = { mostrarSelectorFoto = true },
        alAbrirAjustes = alAbrirAjustes,
        alAbrirMisSolicitudes = alAbrirMisSolicitudes,
        alAbrirMisVisitas = alAbrirMisVisitas,
        alAbrirMisFavoritos = alAbrirMisFavoritos
    )

    // Está siempre en la pantalla para recibir la foto al volver de la cámara o la galería.
    // «Quitar foto» solo se ofrece si ya hay una foto puesta
    SelectorFoto(
        visible = mostrarSelectorFoto,
        alCerrar = { mostrarSelectorFoto = false },
        crearUriCamara = viewModel::crearUriParaCamara,
        alElegirFoto = viewModel::cambiarFoto,
        alQuitarFoto = if (estado.rutaFoto != null) viewModel::quitarFoto else null
    )
}

// Solo dibuja lo que le dice el estado. Al no depender del ViewModel,
// se puede ver en la vista previa sin Firebase
@Composable
private fun ContenidoPerfil(
    estado: EstadoPerfil,
    alReintentar: () -> Unit,
    alCambiarFoto: () -> Unit,
    alAbrirAjustes: () -> Unit,
    alAbrirMisSolicitudes: () -> Unit,
    alAbrirMisVisitas: () -> Unit,
    alAbrirMisFavoritos: () -> Unit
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
                .widthIn(max = 480.dp)
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 140.dp, bottom = 48.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.destino_perfil),
                style = MaterialTheme.typography.headlineMedium
            )

            // La foto se muestra siempre: está guardada en el móvil,
            // así que no depende de que cargue el perfil de Firestore
            FotoPerfil(rutaFoto = estado.rutaFoto, alPulsar = alCambiarFoto)

            TextButton(onClick = alCambiarFoto) {
                val idTexto = if (estado.rutaFoto == null) {
                    R.string.perfil_boton_anadir_foto
                } else {
                    R.string.perfil_boton_cambiar_foto
                }
                Text(stringResource(idTexto))
            }

            if (estado.errorFoto != null) {
                Text(
                    text = stringResource(estado.errorFoto),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }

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
            // cambiar el tema o cerrar sesión desde allí
            OutlinedButton(
                onClick = alAbrirAjustes,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.perfil_boton_ajustes))
            }

            OutlinedButton(
                onClick = alAbrirMisSolicitudes,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.perfil_boton_mis_solicitudes))
            }

            OutlinedButton(
                onClick = alAbrirMisVisitas,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.perfil_boton_mis_visitas))
            }

            OutlinedButton(
                onClick = alAbrirMisFavoritos,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.perfil_boton_mis_favoritos))
            }
        }
    }
}

// Foto redonda del usuario. Si no tiene, se ve una silueta con los colores del tema
@Composable
private fun FotoPerfil(
    rutaFoto: String?,
    alPulsar: () -> Unit
) {
    val modificador = Modifier
        .size(120.dp)
        .clip(CircleShape) // Recorta en círculo (también el efecto al pulsar)
        .clickable(onClick = alPulsar)

    if (rutaFoto != null) {
        AsyncImage(
            model = File(rutaFoto), // Coil también carga archivos del móvil, no solo de internet
            contentDescription = stringResource(R.string.perfil_foto),
            contentScale = ContentScale.Crop, // Rellena el círculo sin deformar la foto
            modifier = modificador
        )
    } else {
        Box(
            modifier = modificador.background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_perfil_defecto),
                contentDescription = stringResource(R.string.perfil_foto),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.size(72.dp)
            )
        }
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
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
            alCambiarFoto = {},
            alAbrirAjustes = {},
            alAbrirMisSolicitudes = {},
            alAbrirMisVisitas = {},
            alAbrirMisFavoritos = {}
        )
    }
}