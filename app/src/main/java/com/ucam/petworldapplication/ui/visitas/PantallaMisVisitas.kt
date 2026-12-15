package com.ucam.petworldapplication.ui.visitas

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.modelo.Visita
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.MensajeCargando
import com.ucam.petworldapplication.ui.componentes.MensajeError
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import com.ucam.petworldapplication.ui.visitas.componentes.DialogoCodigoQr
import com.ucam.petworldapplication.ui.visitas.componentes.TarjetaVisita
import java.util.Date

@Composable
fun PantallaMisVisitas(
    alVolver: () -> Unit,
    alPulsarAnimal: (idAnimal: String) -> Unit,
    alExplorarAnimales: () -> Unit,
    alModificarVisita: (idAnimal: String, idVisita: String) -> Unit,
    viewModel: MisVisitasViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()
    val anulando by viewModel.anulando.collectAsStateWithLifecycle()
    val mensaje by viewModel.mensaje.collectAsStateWithLifecycle()

    var idVisitaParaQr by rememberSaveable { mutableStateOf<String?>(null) }
    // F5-08: visita que se va a anular, mientras se muestra el diálogo de confirmación.
    // Se guarda el id (String) y no el objeto, para que sobreviva al girar la pantalla
    var idVisitaParaAnular by rememberSaveable { mutableStateOf<String?>(null) }

    // Al volver a la pantalla (por ejemplo, tras modificar una visita) se recarga la lista
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refrescar()
    }

    // Muestra el mensaje del ViewModel en una Snackbar y avisa de que ya se ha mostrado
    val estadoSnackbar = remember { SnackbarHostState() }
    val textoMensaje = mensaje?.let { stringResource(it) }
    LaunchedEffect(textoMensaje) {
        if (textoMensaje != null) {
            estadoSnackbar.showSnackbar(textoMensaje)
            viewModel.mensajeMostrado()
        }
    }

    ContenidoMisVisitas(
        estado = estado,
        alVolver = alVolver,
        alPulsarAnimal = alPulsarAnimal,
        alExplorarAnimales = alExplorarAnimales,
        alVerQr = { elemento -> idVisitaParaQr = elemento.visita.id },
        alModificar = { elemento -> alModificarVisita(elemento.visita.idAnimal, elemento.visita.id) },
        alAnular = { elemento -> idVisitaParaAnular = elemento.visita.id },
        anulando = anulando,
        alReintentar = viewModel::cargarVisitas,
        estadoSnackbar = estadoSnackbar
    )

    idVisitaParaAnular?.let { id ->
        DialogoAnularVisita(
            alConfirmar = {
                viewModel.anularVisita(id)
                idVisitaParaAnular = null
            },
            alCancelar = { idVisitaParaAnular = null }
        )
    }

    idVisitaParaQr?.let { id ->
        DialogoCodigoQr(
            idVisita = id,
            alCerrar = { idVisitaParaQr = null }
        )
    }
}

@Composable
private fun ContenidoMisVisitas(
    estado: EstadoMisVisitas,
    alVolver: () -> Unit,
    alPulsarAnimal: (String) -> Unit,
    alExplorarAnimales: () -> Unit,
    alVerQr: (VisitaConDetalles) -> Unit,
    alModificar: (VisitaConDetalles) -> Unit,
    alAnular: (VisitaConDetalles) -> Unit,
    anulando: Boolean,
    alReintentar: () -> Unit,
    estadoSnackbar: SnackbarHostState = remember { SnackbarHostState() }
) {
    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.mis_visitas_titulo),
                alVolver = alVolver
            )
        },
        snackbarHost = { SnackbarHost(estadoSnackbar) }
    ) { margenes ->
        Column(
            modifier = Modifier
                .padding(margenes)
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            when (estado) {
                EstadoMisVisitas.Cargando ->
                    MensajeCargando(stringResource(R.string.mis_visitas_cargando))

                EstadoMisVisitas.Error ->
                    MensajeError(
                        mensaje = stringResource(R.string.mis_visitas_error),
                        alPulsarReintentar = alReintentar
                    )

                is EstadoMisVisitas.Exito ->
                    if (estado.estaVacia) {
                        SinVisitas(alExplorarAnimales = alExplorarAnimales)
                    } else {
                        // En pantallas anchas la lista no pasa de 600 dp y queda centrada
                        LazyColumn(
                            modifier = Modifier
                                .widthIn(max = 600.dp)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            seccionVisitas(
                                titulo = R.string.mis_visitas_proximas,
                                vacia = R.string.mis_visitas_sin_proximas,
                                visitas = estado.proximas,
                                esProxima = true,
                                alPulsarAnimal = alPulsarAnimal,
                                alVerQr = alVerQr,
                                alModificar = alModificar,
                                alAnular = alAnular,
                                anulando = anulando
                            )
                            if (estado.anteriores.isNotEmpty()) {
                                seccionVisitas(
                                    titulo = R.string.mis_visitas_anteriores,
                                    vacia = null,
                                    visitas = estado.anteriores,
                                    esProxima = false,
                                    alPulsarAnimal = alPulsarAnimal,
                                    alVerQr = alVerQr,
                                    alModificar = alModificar,
                                    alAnular = alAnular,
                                    anulando = anulando
                                )
                            }
                        }
                    }
            }
        }
    }
}

/** Un título («Próximas» o «Anteriores») seguido de sus visitas. */
private fun LazyListScope.seccionVisitas(
    @StringRes titulo: Int,
    @StringRes vacia: Int?,
    visitas: List<VisitaConDetalles>,
    esProxima: Boolean,
    alPulsarAnimal: (String) -> Unit,
    alVerQr: (VisitaConDetalles) -> Unit,
    alModificar: (VisitaConDetalles) -> Unit,
    alAnular: (VisitaConDetalles) -> Unit,
    anulando: Boolean
) {
    item(key = "titulo_$titulo") {
        Text(
            text = stringResource(titulo),
            style = MaterialTheme.typography.titleMedium,
            // TalkBack lo anuncia como encabezado y permite saltar de sección en sección
            modifier = Modifier
                .padding(top = 8.dp)
                .semantics { heading() }
        )
    }
    if (visitas.isEmpty() && vacia != null) {
        item(key = "vacia_$titulo") {
            Text(
                text = stringResource(vacia),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
    items(visitas, key = { it.visita.id }) { elemento ->
        TarjetaVisita(
            elemento = elemento,
            alPulsar = { alPulsarAnimal(elemento.visita.idAnimal) },
            // Solo las próximas (programadas y futuras) tienen acciones:
            // las pasadas y las anuladas no se pueden modificar ni anular (F5-08)
            acciones = if (esProxima) {
                {
                    TextButton(onClick = { alVerQr(elemento) }) {
                        Text(stringResource(R.string.mis_visitas_boton_ver_qr))
                    }
                    TextButton(onClick = { alModificar(elemento) }, enabled = !anulando) {
                        Text(stringResource(R.string.mis_visitas_boton_modificar))
                    }
                    TextButton(onClick = { alAnular(elemento) }, enabled = !anulando) {
                        Text(
                            text = stringResource(R.string.mis_visitas_boton_anular),
                            // En rojo cuando se puede pulsar: es una acción que no se deshace
                            color = if (anulando) Color.Unspecified else MaterialTheme.colorScheme.error
                        )
                    }
                }
            } else null
        )
    }
}

/** Pide confirmación antes de anular una visita (F5-08). */
@Composable
private fun DialogoAnularVisita(alConfirmar: () -> Unit, alCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = alCancelar,
        title = { Text(stringResource(R.string.mis_visitas_anular_titulo)) },
        text = { Text(stringResource(R.string.mis_visitas_anular_texto)) },
        confirmButton = {
            TextButton(onClick = alConfirmar) {
                Text(
                    text = stringResource(R.string.mis_visitas_anular_confirmar),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        dismissButton = {
            TextButton(onClick = alCancelar) {
                Text(stringResource(R.string.mis_visitas_anular_cancelar))
            }
        }
    )
}

/**
 * Sin ninguna visita: invita a ir a Adopciones en lugar de dejar la pantalla en blanco.
 * No usa MensajeVacio porque ocupa toda la pantalla y dejaría el botón fuera.
 */
@Composable
private fun SinVisitas(alExplorarAnimales: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = stringResource(R.string.mis_visitas_vacio),
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center
        )
        TextButton(onClick = alExplorarAnimales) {
            Text(stringResource(R.string.mis_visitas_explorar))
        }
    }
}

// ---------- Previews ----------

private val protectoraEjemplo = Protectora(id = "p1", nombre = "Huellas de Murcia")

private fun visitaEjemplo(id: String, nombre: String, diasDesdeHoy: Int, estado: EstadoVisita) =
    VisitaConDetalles(
        visita = Visita(
            id = id,
            idAnimal = "a$id",
            fechaHora = Timestamp(Date(System.currentTimeMillis() + diasDesdeHoy * 86_400_000L)),
            estado = estado
        ),
        animal = Animal(id = "a$id", nombre = nombre),
        protectora = protectoraEjemplo
    )

@Composable
private fun VistaPrevia(estado: EstadoMisVisitas) {
    PetWorldApplicationTheme {
        ContenidoMisVisitas(
            estado = estado,
            alVolver = {},
            alPulsarAnimal = {},
            alExplorarAnimales = {},
            alVerQr = {},
            alModificar = {},
            alAnular = {},
            anulando = false,
            alReintentar = {}
        )
    }
}

@Preview(name = "Claro", showBackground = true, heightDp = 800)
@Preview(name = "Oscuro", showBackground = true, heightDp = 800, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Preview(name = "Ancha", showBackground = true, widthDp = 840, heightDp = 700)
@Composable
private fun VistaPreviaMisVisitas() {
    VistaPrevia(
        EstadoMisVisitas.Exito(
            proximas = listOf(
                visitaEjemplo("1", "Luna", 2, EstadoVisita.PROGRAMADA),
                visitaEjemplo("2", "Bruno", 7, EstadoVisita.PROGRAMADA)
            ),
            anteriores = listOf(
                visitaEjemplo("3", "Copito", -3, EstadoVisita.PROGRAMADA),
                visitaEjemplo("4", "Salem", 5, EstadoVisita.CANCELADA)
            )
        )
    )
}

@Preview(name = "Solo anteriores", showBackground = true)
@Composable
private fun VistaPreviaMisVisitasSinProximas() {
    VistaPrevia(
        EstadoMisVisitas.Exito(
            proximas = emptyList(),
            anteriores = listOf(visitaEjemplo("3", "Copito", -3, EstadoVisita.PROGRAMADA))
        )
    )
}

@Preview(name = "Vacía", showBackground = true)
@Composable
private fun VistaPreviaMisVisitasVacia() {
    VistaPrevia(EstadoMisVisitas.Exito(proximas = emptyList(), anteriores = emptyList()))
}

@Preview(name = "Error", showBackground = true)
@Composable
private fun VistaPreviaMisVisitasError() {
    VistaPrevia(EstadoMisVisitas.Error)
}