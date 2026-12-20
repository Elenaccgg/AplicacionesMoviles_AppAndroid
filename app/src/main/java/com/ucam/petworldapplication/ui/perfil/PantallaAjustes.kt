package com.ucam.petworldapplication.ui.perfil

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.app.NotificationManagerCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.BuildConfig
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.preferencias.TipoAviso
import com.ucam.petworldapplication.datos.preferencias.esOscuro
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.SolicitadorPermisoNotificaciones
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaAjustes(
    alVolver: () -> Unit,
    alCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AjustesViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val contexto = LocalContext.current

    // Si el móvil deja a PetWorld mostrar notificaciones. En Android 13+ es false si se
    // ha denegado el permiso, y en cualquier versión si se han apagado en los ajustes del móvil
    var notificacionesPermitidas by remember {
        mutableStateOf(NotificationManagerCompat.from(contexto).areNotificationsEnabled())
    }

    // Se vuelve a comprobar cada vez que la pantalla vuelve a verse, por ejemplo al
    // regresar de los ajustes del móvil después de activarlas
    LifecycleResumeEffect(Unit) {
        notificacionesPermitidas =
            NotificationManagerCompat.from(contexto).areNotificationsEnabled()
        onPauseOrDispose { }
    }

    ContenidoAjustes(
        estado = estado,
        sistemaEnModoOscuro = isSystemInDarkTheme(),
        alVolver = alVolver,
        alCambiarModoOscuro = viewModel::cambiarModoOscuro,
        alCambiarAviso = viewModel::cambiarAviso,
        notificacionesPermitidas = notificacionesPermitidas,
        alAbrirAjustesNotificaciones = {
            // Abre directamente la pantalla de notificaciones de PetWorld en los ajustes del móvil
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, contexto.packageName)
            }
            contexto.startActivity(intent)
        },
        alProbarNotificacion = viewModel::lanzarNotificacionPrueba,
        alCerrarSesion = alCerrarSesion,
        modifier = modifier
    )
}

@Composable
private fun ContenidoAjustes(
    estado: EstadoAjustes,
    sistemaEnModoOscuro: Boolean,
    alVolver: () -> Unit,
    alCambiarModoOscuro: (Boolean) -> Unit,
    alCambiarAviso: (TipoAviso, Boolean) -> Unit,
    notificacionesPermitidas: Boolean,
    alAbrirAjustesNotificaciones: () -> Unit,
    alProbarNotificacion: () -> Unit,
    alCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    var solicitarPermisoNotificaciones by remember { mutableStateOf(false) }

    // Componente para solicitar el permiso POST_NOTIFICATIONS en Android 13+ al pulsar probar
    SolicitadorPermisoNotificaciones(
        solicitar = solicitarPermisoNotificaciones,
        alResponderPermiso = { concedido ->
            solicitarPermisoNotificaciones = false
            if (concedido) {
                alProbarNotificacion()
            }
        }
    )

    // Si el usuario nunca ha tocado el interruptor, se muestra el modo del dispositivo
    val modoOscuroActivado = estado.tema.esOscuro(sistemaEnModoOscuro)

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.ajustes_titulo),
                alVolver = alVolver
            )
        },
        modifier = modifier
    ) { margenes ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .verticalScroll(rememberScrollState()),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.ajustes_seccion_apariencia),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                FilaInterruptor(
                    titulo = stringResource(R.string.ajustes_modo_oscuro),
                    descripcion = stringResource(R.string.ajustes_modo_oscuro_descripcion),
                    activado = modoOscuroActivado,
                    alCambiar = alCambiarModoOscuro
                )

                HorizontalDivider()

                if (BuildConfig.DEBUG) {
                    OutlinedButton(
                        onClick = { solicitarPermisoNotificaciones = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.notificacion_prueba_titulo))
                    }

                    HorizontalDivider()
                }

                Text(
                    text = stringResource(R.string.ajustes_seccion_notificaciones),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary
                )

                if (!notificacionesPermitidas) {
                    AvisoNotificacionesBloqueadas(alAbrirAjustes = alAbrirAjustesNotificaciones)
                }

                FilaInterruptor(
                    titulo = stringResource(R.string.ajustes_aviso_stock),
                    descripcion = stringResource(R.string.ajustes_aviso_stock_descripcion),
                    activado = estado.avisosStock,
                    alCambiar = { activado -> alCambiarAviso(TipoAviso.STOCK, activado) }
                )

                FilaInterruptor(
                    titulo = stringResource(R.string.ajustes_aviso_solicitudes),
                    descripcion = stringResource(R.string.ajustes_aviso_solicitudes_descripcion),
                    activado = estado.avisosSolicitudes,
                    alCambiar = { activado -> alCambiarAviso(TipoAviso.SOLICITUDES, activado) }
                )

                FilaInterruptor(
                    titulo = stringResource(R.string.ajustes_aviso_visitas),
                    descripcion = stringResource(R.string.ajustes_aviso_visitas_descripcion),
                    activado = estado.recordatoriosVisitas,
                    alCambiar = { activado -> alCambiarAviso(TipoAviso.VISITAS, activado) }
                )

                HorizontalDivider()

                Button(
                    onClick = alCerrarSesion,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(stringResource(R.string.ajustes_boton_cerrar_sesion))
                }
            }
        }
    }
}

// Fila con un título, una descripción y un interruptor. Toda la fila se puede pulsar,
// y TalkBack la lee como un solo interruptor con su título, por ejemplo
// «Avisos de stock, activado, interruptor»
@Composable
private fun FilaInterruptor(
    titulo: String,
    descripcion: String,
    activado: Boolean,
    alCambiar: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .toggleable(
                value = activado,
                role = Role.Switch,
                onValueChange = alCambiar
            )
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.bodyLarge
            )
            Text(
                text = descripcion,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        // onCheckedChange = null porque el toque ya lo recoge la fila entera
        Switch(
            checked = activado,
            onCheckedChange = null
        )
    }
}

// Aviso que aparece en la sección «Notificaciones» cuando el móvil no deja a PetWorld
// mostrar notificaciones. El botón lleva a la pantalla del sistema donde se activan
@Composable
private fun AvisoNotificacionesBloqueadas(alAbrirAjustes: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = stringResource(R.string.ajustes_notificaciones_bloqueadas),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            TextButton(onClick = alAbrirAjustes) {
                Text(stringResource(R.string.ajustes_boton_abrir_ajustes_notificaciones))
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun VistaPreviaAjustes() {
    PetWorldApplicationTheme {
        ContenidoAjustes(
            estado = EstadoAjustes(),
            sistemaEnModoOscuro = false,
            alVolver = {},
            alCambiarModoOscuro = {},
            alCambiarAviso = { _, _ -> },
            notificacionesPermitidas = true,
            alAbrirAjustesNotificaciones = {},
            alProbarNotificacion = {},
            alCerrarSesion = {}
        )
    }
}
