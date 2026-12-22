package com.ucam.petworldapplication.ui.perfil

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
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

    // Al volver de «Mis solicitudes» o «Mis visitas» los números pueden haber cambiado
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.cargarContadores()
    }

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
    // Surface da a los textos el color del tema. Sin él salían en negro
    // también en el tema oscuro, porque esta pantalla no tiene Scaffold
    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            CabeceraPerfil(
                estado = estado,
                alCambiarFoto = alCambiarFoto,
                alReintentar = alReintentar
            )

            Column(
                // En ventanas anchas el contenido no pasa de 480 dp y queda centrado
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                if (estado.errorFoto != null) {
                    Text(
                        text = stringResource(estado.errorFoto),
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                ContadoresPerfil(
                    estado = estado,
                    alAbrirMisSolicitudes = alAbrirMisSolicitudes,
                    alAbrirMisVisitas = alAbrirMisVisitas,
                    alAbrirMisFavoritos = alAbrirMisFavoritos
                )

                // Las opciones se muestran siempre: aunque falle el perfil, se puede
                // cambiar el tema o cerrar sesión desde Ajustes
                OpcionesPerfil(
                    alAbrirMisSolicitudes = alAbrirMisSolicitudes,
                    alAbrirMisVisitas = alAbrirMisVisitas,
                    alAbrirMisFavoritos = alAbrirMisFavoritos,
                    alAbrirAjustes = alAbrirAjustes
                )
            }
        }
    }
}

/**
 * Franja de color de arriba, con la foto, el nombre y el correo.
 * Llega hasta el borde superior, por detrás de la barra de estado.
 */
@Composable
private fun CabeceraPerfil(
    estado: EstadoPerfil,
    alCambiarFoto: () -> Unit,
    alReintentar: () -> Unit
) {
    val colorTexto = MaterialTheme.colorScheme.onPrimaryContainer

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
            .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .statusBarsPadding()
                .widthIn(max = 480.dp)
                .padding(start = 24.dp, end = 24.dp, top = 24.dp, bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // La foto se muestra siempre: está guardada en el móvil,
            // así que no depende de que cargue el perfil de Firestore
            FotoPerfil(rutaFoto = estado.rutaFoto, alPulsar = alCambiarFoto)

            when {
                estado.cargando -> CircularProgressIndicator(
                    color = colorTexto,
                    modifier = Modifier.padding(top = 12.dp)
                )

                estado.error != null -> {
                    Text(
                        text = stringResource(estado.error),
                        color = colorTexto,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Button(onClick = alReintentar) {
                        Text(stringResource(R.string.perfil_boton_reintentar))
                    }
                }

                else -> {
                    Text(
                        text = estado.nombre,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colorTexto,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Text(
                        text = estado.correo,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colorTexto,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// Foto redonda del usuario con un borde y, en la esquina, una cámara que indica que se puede cambiar.
// Si no tiene foto, se ve una silueta con los colores del tema
@Composable
private fun FotoPerfil(
    rutaFoto: String?,
    alPulsar: () -> Unit
) {
    val textoAccion = stringResource(
        if (rutaFoto == null) R.string.perfil_boton_anadir_foto else R.string.perfil_boton_cambiar_foto
    )
    val modificador = Modifier
        .size(112.dp)
        .border(4.dp, MaterialTheme.colorScheme.surface, CircleShape)
        .padding(4.dp)
        .clip(CircleShape) // Recorta en círculo (también el efecto al pulsar)
        // TalkBack: «Foto de perfil, botón, toca dos veces para cambiar foto»
        .clickable(onClickLabel = textoAccion, role = Role.Button, onClick = alPulsar)

    Box(modifier = Modifier.size(120.dp), contentAlignment = Alignment.Center) {
        if (rutaFoto != null) {
            AsyncImage(
                model = File(rutaFoto), // Coil también carga archivos del móvil, no solo de internet
                contentDescription = stringResource(R.string.perfil_foto),
                contentScale = ContentScale.Crop, // Rellena el círculo sin deformar la foto
                modifier = modificador
            )
        } else {
            Box(
                modifier = modificador.background(MaterialTheme.colorScheme.surface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_perfil_defecto),
                    contentDescription = stringResource(R.string.perfil_foto),
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(64.dp)
                )
            }
        }

        // Solo decoración: lo que hace la foto ya lo dice el botón
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.tertiary,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(36.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    painter = painterResource(R.drawable.ic_camara),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onTertiary,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

// Tres tarjetas con los números de solicitudes, visitas próximas y favoritos.
// Cada una abre su pantalla, igual que la opción de la lista
@Composable
private fun ContadoresPerfil(
    estado: EstadoPerfil,
    alAbrirMisSolicitudes: () -> Unit,
    alAbrirMisVisitas: () -> Unit,
    alAbrirMisFavoritos: () -> Unit
) {
    // IntrinsicSize.Min: las tres miden lo mismo aunque una etiqueta ocupe dos líneas
    Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
    ) {
        Contador(
            numero = estado.numSolicitudes,
            etiqueta = R.string.perfil_contador_solicitudes,
            alPulsar = alAbrirMisSolicitudes,
            modifier = Modifier.weight(1f)
        )
        Contador(
            numero = estado.numVisitasProximas,
            etiqueta = R.string.perfil_contador_visitas,
            alPulsar = alAbrirMisVisitas,
            modifier = Modifier.weight(1f)
        )
        Contador(
            numero = estado.numFavoritos,
            etiqueta = R.string.perfil_contador_favoritos,
            alPulsar = alAbrirMisFavoritos,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun Contador(
    numero: Int?,
    @StringRes etiqueta: Int,
    alPulsar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val sinDato = stringResource(R.string.perfil_contador_sin_dato)

    Card(
        onClick = alPulsar,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = modifier.fillMaxHeight()
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp, vertical = 12.dp)
        ) {
            Text(
                text = numero?.toString() ?: "–",
                style = MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                // Sin número, TalkBack dice «sin datos» en lugar de «guion»
                modifier = if (numero == null) {
                    Modifier.semantics { contentDescription = sinDato }
                } else {
                    Modifier
                }
            )
            Text(
                text = stringResource(etiqueta),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

// Las opciones como lista con iconos, dentro de una tarjeta, en lugar de botones con borde
@Composable
private fun OpcionesPerfil(
    alAbrirMisSolicitudes: () -> Unit,
    alAbrirMisVisitas: () -> Unit,
    alAbrirMisFavoritos: () -> Unit,
    alAbrirAjustes: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth()
    ) {
        OpcionPerfil(R.drawable.ic_solicitudes, R.string.perfil_boton_mis_solicitudes, alAbrirMisSolicitudes)
        SeparadorOpciones()
        OpcionPerfil(R.drawable.ic_visitas, R.string.perfil_boton_mis_visitas, alAbrirMisVisitas)
        SeparadorOpciones()
        OpcionPerfil(R.drawable.ic_favorito_borde, R.string.perfil_boton_mis_favoritos, alAbrirMisFavoritos)
        SeparadorOpciones()
        OpcionPerfil(R.drawable.ic_ajustes, R.string.perfil_boton_ajustes, alAbrirAjustes)
    }
}

@Composable
private fun OpcionPerfil(
    @DrawableRes icono: Int,
    @StringRes texto: Int,
    alPulsar: () -> Unit
) {
    val textoOpcion = stringResource(texto)
    val etiquetaClick = stringResource(R.string.perfil_abrir_opcion, textoOpcion)

    ListItem(
        headlineContent = { Text(textoOpcion) },
        // Los iconos son decoración: TalkBack ya lee el texto de la opción
        leadingContent = {
            Icon(
                painter = painterResource(icono),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
        },
        trailingContent = {
            Icon(
                painter = painterResource(R.drawable.ic_flecha_derecha),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        },
        colors = ListItemDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.clickable(onClickLabel = etiquetaClick, role = Role.Button, onClick = alPulsar)
    )
}

// Línea fina entre opciones, alineada con el texto y no con el icono
@Composable
private fun SeparadorOpciones() {
    HorizontalDivider(
        color = MaterialTheme.colorScheme.outlineVariant,
        modifier = Modifier.padding(start = 56.dp)
    )
}

// ---------- Previews ----------

@Preview(name = "Claro", showBackground = true, heightDp = 800)
@Preview(name = "Oscuro", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 700)
@Composable
private fun VistaPreviaPerfil() {
    PetWorldApplicationTheme {
        ContenidoPerfil(
            estado = EstadoPerfil(
                cargando = false,
                nombre = "Alfonso",
                correo = "alfonso@ejemplo.com",
                numSolicitudes = 2,
                numVisitasProximas = 1,
                numFavoritos = 5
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

@Preview(name = "Error", showBackground = true, heightDp = 800)
@Composable
private fun VistaPreviaPerfilError() {
    PetWorldApplicationTheme {
        ContenidoPerfil(
            estado = EstadoPerfil(cargando = false, error = R.string.perfil_error_sin_conexion),
            alReintentar = {},
            alCambiarFoto = {},
            alAbrirAjustes = {},
            alAbrirMisSolicitudes = {},
            alAbrirMisVisitas = {},
            alAbrirMisFavoritos = {}
        )
    }
}