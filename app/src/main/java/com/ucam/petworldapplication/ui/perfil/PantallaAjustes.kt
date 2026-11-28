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
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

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
        alCerrarSesion = alCerrarSesion
    )
}

@Composable
private fun ContenidoAjustes(
    estado: EstadoAjustes,
    sistemaEnModoOscuro: Boolean,
    alCambiarModoOscuro: (Boolean) -> Unit,
    alCerrarSesion: () -> Unit
) {
    // Si el usuario nunca ha tocado el interruptor, se muestra el modo del dispositivo
    val modoOscuroActivado = when (estado.tema) {
        PreferenciaTema.OSCURO -> true
        PreferenciaTema.CLARO -> false
        PreferenciaTema.SISTEMA -> sistemaEnModoOscuro
    }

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

            // Toda la fila se puede pulsar, no solo el interruptor:
            // es más cómodo y los lectores de pantalla la leen como un interruptor
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .toggleable(
                        value = modoOscuroActivado,
                        role = Role.Switch,
                        onValueChange = alCambiarModoOscuro
                    )
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.ajustes_modo_oscuro),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = stringResource(R.string.ajustes_modo_oscuro_descripcion),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                // onCheckedChange = null porque el toque ya lo recoge la fila entera
                Switch(
                    checked = modoOscuroActivado,
                    onCheckedChange = null
                )
            }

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

@Preview(showBackground = true)
@Composable
private fun VistaPreviaAjustes() {
    PetWorldApplicationTheme {
        ContenidoAjustes(
            estado = EstadoAjustes(),
            sistemaEnModoOscuro = false,
            alCambiarModoOscuro = {},
            alCerrarSesion = {}
        )
    }
}