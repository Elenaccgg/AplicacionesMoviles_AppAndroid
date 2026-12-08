package com.ucam.petworldapplication.ui.visitas

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.ui.componentes.BarraSuperior
import com.ucam.petworldapplication.ui.componentes.BotonPrincipal
import com.ucam.petworldapplication.ui.solicitudes.CargaAnimal
import com.ucam.petworldapplication.ui.solicitudes.componentes.CabeceraAnimal
import com.ucam.petworldapplication.ui.tema.PetWorldApplicationTheme
import java.text.DateFormat
import java.util.Calendar
import java.util.Locale

@Composable
fun PantallaReservarVisita(
    alVolver: () -> Unit,
    alTerminar: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ReservarVisitaViewModel = hiltViewModel()
) {
    val estado by viewModel.estado.collectAsStateWithLifecycle()

    ContenidoReservarVisita(
        estado = estado,
        alVolver = alVolver,
        alReintentar = viewModel::cargarDatos,
        alSeleccionarFecha = viewModel::alSeleccionarFecha,
        alSeleccionarHora = viewModel::alSeleccionarHora,
        alConfirmar = viewModel::confirmarReserva,
        modifier = modifier
    )

    if (estado.visitaGuardada) {
        AlertDialog(
            onDismissRequest = alTerminar,
            confirmButton = {
                TextButton(onClick = alTerminar) {
                    Text(stringResource(R.string.visitas_confirmacion_aceptar))
                }
            },
            title = { Text(stringResource(R.string.visitas_confirmacion_titulo)) },
            text = { Text(stringResource(R.string.visitas_confirmacion_texto)) }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ContenidoReservarVisita(
    estado: EstadoReservarVisita,
    alVolver: () -> Unit,
    alReintentar: () -> Unit,
    alSeleccionarFecha: (Long) -> Unit,
    alSeleccionarHora: (Int, Int) -> Unit,
    alConfirmar: () -> Unit,
    modifier: Modifier = Modifier
) {
    var mostrarSelectorFecha by rememberSaveable { mutableStateOf(false) }
    var mostrarSelectorHora by rememberSaveable { mutableStateOf(false) }

    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                val hoy = Calendar.getInstance().apply {
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
                return utcTimeMillis >= hoy
            }
        }
    )

    val timePickerState = rememberTimePickerState(
        initialHour = 10,
        initialMinute = 0,
        is24Hour = true
    )

    Scaffold(
        topBar = {
            BarraSuperior(
                titulo = stringResource(R.string.visitas_reservar_titulo),
                alVolver = alVolver
            )
        },
        modifier = modifier
    ) { margenes ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(margenes)
                .verticalScroll(rememberScrollState())
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 600.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                CabeceraAnimal(carga = estado.animal, alReintentar = alReintentar)

                // Horario de atención de la protectora como referencia orientativa
                if (estado.protectora?.horario?.isNotBlank() == true) {
                    Text(
                        text = stringResource(R.string.visitas_horario_orientativo, estado.protectora.horario),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Selector de Fecha
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.visitas_campo_fecha), style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(
                        onClick = { mostrarSelectorFecha = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (estado.fechaMillis != null) {
                                DateFormat.getDateInstance(DateFormat.MEDIUM).format(estado.fechaMillis)
                            } else {
                                stringResource(R.string.visitas_dialogo_fecha_titulo)
                            }
                        )
                    }
                }

                // Selector de Hora
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(text = stringResource(R.string.visitas_campo_hora), style = MaterialTheme.typography.titleSmall)
                    OutlinedButton(
                        onClick = { mostrarSelectorHora = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (estado.hora != null && estado.minuto != null) {
                                String.format(Locale.getDefault(), "%02d:%02d", estado.hora, estado.minuto)
                            } else {
                                stringResource(R.string.visitas_dialogo_hora_titulo)
                            }
                        )
                    }
                }

                if (estado.errorFechaHora != null) {
                    Text(
                        text = stringResource(estado.errorFechaHora),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                if (estado.errorEnvio != null) {
                    Text(
                        text = stringResource(estado.errorEnvio),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                BotonPrincipal(
                    texto = stringResource(R.string.visitas_boton_confirmar),
                    alPulsar = alConfirmar,
                    cargando = estado.enviando
                )
            }
        }
    }

    // Diálogo Selector de Fecha
    if (mostrarSelectorFecha) {
        DatePickerDialog(
            onDismissRequest = { mostrarSelectorFecha = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            alSeleccionarFecha(millis)
                        }
                        mostrarSelectorFecha = false
                    }
                ) {
                    Text(stringResource(R.string.visitas_dialogo_aceptar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorFecha = false }) {
                    Text(stringResource(R.string.visitas_dialogo_cancelar))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    // Diálogo Selector de Hora
    if (mostrarSelectorHora) {
        AlertDialog(
            onDismissRequest = { mostrarSelectorHora = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        alSeleccionarHora(timePickerState.hour, timePickerState.minute)
                        mostrarSelectorHora = false
                    }
                ) {
                    Text(stringResource(R.string.visitas_dialogo_aceptar))
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarSelectorHora = false }) {
                    Text(stringResource(R.string.visitas_dialogo_cancelar))
                }
            },
            title = { Text(stringResource(R.string.visitas_dialogo_hora_titulo)) },
            text = {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TimePicker(state = timePickerState)
                }
            }
        )
    }
}

// ---------- Previews ----------

private val animalEjemplo = Animal(id = "1", nombre = "Luna", especie = Especie.PERRO, edadMeses = 24)
private val protectoraEjemplo = Protectora(id = "p1", nombre = "Huellas de Murcia", horario = "Lunes a sábado, de 10:00 a 14:00")

@Preview(name = "Claro", showBackground = true, heightDp = 900)
@Preview(name = "Oscuro", showBackground = true, heightDp = 900, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun VistaPreviaReservarVisita() {
    PetWorldApplicationTheme {
        ContenidoReservarVisita(
            estado = EstadoReservarVisita(
                animal = CargaAnimal.Listo(animalEjemplo),
                protectora = protectoraEjemplo
            ),
            alVolver = {},
            alReintentar = {},
            alSeleccionarFecha = {},
            alSeleccionarHora = { _, _ -> },
            alConfirmar = {}
        )
    }
}
