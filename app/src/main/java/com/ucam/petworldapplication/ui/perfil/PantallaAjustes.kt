package com.ucam.petworldapplication.ui.perfil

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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.BuildConfig
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.preferencias.esOscuro
import com.ucam.petworldapplication.ui.componentes.SolicitadorPermisoNotificaciones
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.datos.preferencias.TipoAviso

@Composable
fun PantallaAjustes(
    alCerrarSesion: () -> Unit,
    viewModel: AjustesViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoAjustes(
        estado = estado,
        sistemaEnModoOscuro = isSystemInDarkTheme(),
        alCambiarModoOscuro = viewModel::cambiarModoOscuro,
        alCambiarAviso = viewModel::cambiarAviso,
        alProbarNotificacion = viewModel::lanzarNotificacionPrueba,
        alCerrarSesion = alCerrarSesion
    )
}

@Composable
private fun ContenidoAjustes(
    estado: EstadoAjustes,
    sistemaEnModoOscuro: Boolean,
    alCambiarModoOscuro: (Boolean) -> Unit,
    alCambiarAviso: (TipoAviso, Boolean) -> Unit,
    alProbarNotificacion: () -> Unit,
    alCerrarSesion: () -> Unit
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.ajustes_titulo),
                style = MaterialTheme.typography.headlineMedium
            )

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

            // Botón de prueba de notificaciones locales con WorkManager (solo en modo depuración)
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

@Preview(showBackground = true)
@Composable
private fun VistaPreviaAjustes() {
    PetWorldApplicationTheme {
        ContenidoAjustes(
            estado = EstadoAjustes(),
            sistemaEnModoOscuro = false,
            alCambiarModoOscuro = {},
            alCambiarAviso = { _, _ -> },
            alProbarNotificacion = {},
            alCerrarSesion = {}
        )
    }
}
