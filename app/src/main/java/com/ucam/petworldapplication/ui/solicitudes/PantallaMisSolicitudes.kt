package com.ucam.petworldapplication.ui.solicitudes

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.solicitudes.componentes.TarjetaSolicitud
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme

@Composable
fun PantallaMisSolicitudes(
    alVolver: () -> Unit,
    alPulsarAnimal: (idAnimal: String) -> Unit,
    alExplorarAnimales: () -> Unit,
    alEditarSolicitud: (idAnimal: String, idSolicitud: String) -> Unit,
    viewModel: MisSolicitudesViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    // Solicitud que el usuario quiere cancelar, a la espera de que lo confirme.
    // Es estado solo de la pantalla; rememberSaveable lo conserva al girar
    var idParaCancelar by rememberSaveable { mutableStateOf<String?>(null) }

    ContenidoMisSolicitudes(
        estado = estado,
        alVolver = alVolver,
        alPulsarAnimal = alPulsarAnimal,
        alExplorarAnimales = alExplorarAnimales,
        alReintentar = viewModel::cargarSolicitudes,
        alEditar = alEditarSolicitud,
        alCancelar = { idSolicitud -> idParaCancelar = idSolicitud }
    )

    // Cancelar no se puede deshacer, así que se pide confirmación
    idParaCancelar?.let { idSolicitud ->
        AlertDialog(
            onDismissRequest = { idParaCancelar = null },
            title = { Text(stringResource(R.string.mis_solicitudes_cancelar_titulo)) },
            text = { Text(stringResource(R.string.mis_solicitudes_cancelar_texto)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        idParaCancelar = null
                        viewModel.cancelarSolicitud(idSolicitud)
                    },
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text(stringResource(R.string.mis_solicitudes_cancelar_confirmar))
                }
            },
            dismissButton = {
                TextButton(onClick = { idParaCancelar = null }) {
                    Text(stringResource(R.string.mis_solicitudes_cancelar_volver))
                }
            }
        )
    }
}

@Composable
private fun ContenidoMisSolicitudes(
    estado: EstadoMisSolicitudes,
    alVolver: () -> Unit,
    alPulsarAnimal: (String) -> Unit,
    alExplorarAnimales: () -> Unit,
    alReintentar: () -> Unit,
    alEditar: (idAnimal: String, idSolicitud: String) -> Unit,
    alCancelar: (idSolicitud: String) -> Unit
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.mis_solicitudes_titulo),
                alVolver = alVolver
            )
        }
    ) { margenes ->
        Column(
            modifier = Modifier
                .padding(margenes)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (estado) {
                EstadoMisSolicitudes.Cargando ->
                    MensajeCargando(stringResource(R.string.mis_solicitudes_cargando))

                EstadoMisSolicitudes.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.mis_solicitudes_error),
                        alPulsarReintentar = alReintentar
                    )

                is EstadoMisSolicitudes.Exito ->
                    if (estado.solicitudes.isEmpty()) {
                        SinSolicitudes(alExplorarAnimales = alExplorarAnimales)
                    } else {
                        // En pantallas anchas la lista no pasa de 600 dp y queda centrada
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Si no se ha podido cancelar, el aviso sale arriba de la lista
                            if (estado.errorCancelar != null) {
                                item(key = "error_cancelar") {
                                    Text(
                                        text = stringResource(estado.errorCancelar),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                            items(estado.solicitudes, key = { it.solicitud.id }) { elemento ->
                                val solicitud = elemento.solicitud
                                TarjetaSolicitud(
                                    elemento = elemento,
                                    alPulsar = { alPulsarAnimal(solicitud.idAnimal) },
                                    alEditar = { alEditar(solicitud.idAnimal, solicitud.id) },
                                    alCancelar = { alCancelar(solicitud.id) },
                                    cancelando = estado.idCancelando == solicitud.id
                                )
                            }
                        }
                    }
            }
        }
    }
}

/**
 * Lista vacía: invita a ir a Adopciones en lugar de dejar la pantalla en blanco.
 * No usa MensajeVacio porque ocupa toda la pantalla y dejaría el botón fuera.
 */
@Composable
private fun SinSolicitudes(alExplorarAnimales: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.mis_solicitudes_vacio),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = alExplorarAnimales) {
            Text(stringResource(R.string.mis_solicitudes_explorar))
        }
    }
}

// ---------- Previews ----------

private val solicitudesEjemplo = listOf(
    SolicitudConAnimal(
        Solicitud(id = "1", idAnimal = "a1", estado = EstadoSolicitud.PENDIENTE, fechaCreacion = Timestamp.now()),
        Animal(id = "a1", nombre = "Luna")
    ),
    SolicitudConAnimal(
        Solicitud(id = "2", idAnimal = "a2", estado = EstadoSolicitud.ACEPTADA, fechaCreacion = Timestamp.now()),
        Animal(id = "a2", nombre = "Bruno")
    ),
    SolicitudConAnimal(
        Solicitud(id = "3", idAnimal = "a3", estado = EstadoSolicitud.RECHAZADA, fechaCreacion = Timestamp.now()),
        null
    )
)

@Composable
private fun VistaPrevia(estado: EstadoMisSolicitudes) {
    PetWorldApplicationTheme {
        ContenidoMisSolicitudes(
            estado = estado,
            alVolver = {},
            alPulsarAnimal = {},
            alExplorarAnimales = {},
            alReintentar = {},
            alEditar = { _, _ -> },
            alCancelar = {}
        )
    }
}

@Preview(name = "Claro", showBackground = true)
@Preview(name = "Oscuro", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 600)
@Composable
private fun VistaPreviaMisSolicitudes() {
    VistaPrevia(EstadoMisSolicitudes.Exito(solicitudesEjemplo))
}

@Preview(name = "Vacía", showBackground = true)
@Composable
private fun VistaPreviaMisSolicitudesVacia() {
    VistaPrevia(EstadoMisSolicitudes.Exito(emptyList()))
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaMisSolicitudesError() {
    VistaPrevia(EstadoMisSolicitudes.Error)
}