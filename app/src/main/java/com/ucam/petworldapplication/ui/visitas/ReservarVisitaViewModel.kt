package com.ucam.petworldapplication.ui.visitas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoEnvioVisita
import com.ucam.petworldapplication.ui.navegacion.RutaReservarVisita
import com.ucam.petworldapplication.ui.solicitudes.CargaAnimal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone
import javax.inject.Inject

@HiltViewModel
class ReservarVisitaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales,
    private val repositorioVisitas: RepositorioVisitas
) : ViewModel() {

    private val idAnimal = savedStateHandle.toRoute<RutaReservarVisita>().idAnimal

    private val _estado = MutableStateFlow(EstadoReservarVisita())
    val estado: StateFlow<EstadoReservarVisita> = _estado.asStateFlow()

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        _estado.update { it.copy(animal = CargaAnimal.Cargando, errorEnvio = null) }
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimal(idAnimal)
                .onSuccess { animal ->
                    _estado.update { it.copy(animal = CargaAnimal.Listo(animal)) }
                    repositorioAnimales.obtenerProtectora(animal.idProtectora)
                        .onSuccess { prot ->
                            _estado.update { it.copy(protectora = prot) }
                        }
                }
                .onFailure {
                    _estado.update { it.copy(animal = CargaAnimal.Error) }
                }
        }
    }

    fun alSeleccionarFecha(millis: Long) {
        _estado.update { it.copy(fechaMillis = millis, errorFechaHora = null) }
    }

    fun alSeleccionarHora(hora: Int, minuto: Int) {
        _estado.update { it.copy(hora = hora, minuto = minuto, errorFechaHora = null) }
    }

    fun confirmarReserva() {
        val actual = _estado.value
        if (actual.enviando) return

        val fechaMillis = actual.fechaMillis
        val hora = actual.hora
        val minuto = actual.minuto

        if (fechaMillis == null) {
            _estado.update { it.copy(errorFechaHora = R.string.visitas_error_elige_fecha) }
            return
        }
        if (hora == null || minuto == null) {
            _estado.update { it.copy(errorFechaHora = R.string.visitas_error_elige_hora) }
            return
        }

        // Conversión segura de fecha UTC (de DatePicker) a zona horaria local
        val utcCalendar = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = fechaMillis
        }
        val localCalendar = Calendar.getInstance().apply {
            set(
                utcCalendar.get(Calendar.YEAR),
                utcCalendar.get(Calendar.MONTH),
                utcCalendar.get(Calendar.DAY_OF_MONTH),
                hora,
                minuto,
                0
            )
            set(Calendar.MILLISECOND, 0)
        }

        if (localCalendar.timeInMillis <= System.currentTimeMillis()) {
            _estado.update { it.copy(errorFechaHora = R.string.visitas_error_fecha_pasada) }
            return
        }

        val animal = (actual.animal as? CargaAnimal.Listo)?.animal
        if (animal == null) {
            _estado.update { it.copy(errorEnvio = R.string.visitas_error_datos) }
            return
        }

        val timestamp = Timestamp(localCalendar.time)

        _estado.update { it.copy(enviando = true, errorEnvio = null) }
        viewModelScope.launch {
            val resultado = repositorioVisitas.crearVisita(
                idAnimal = animal.id,
                idProtectora = animal.idProtectora, // Usa directamente idProtectora que viene en el animal
                fechaHora = timestamp
            )
            _estado.update {
                when (resultado) {
                    is ResultadoEnvioVisita.Creada ->
                        it.copy(enviando = false, visitaGuardada = true)
                    ResultadoEnvioVisita.SinConexion ->
                        it.copy(enviando = false, errorEnvio = R.string.visitas_error_sin_conexion)
                    ResultadoEnvioVisita.Error ->
                        it.copy(enviando = false, errorEnvio = R.string.visitas_error_envio)
                }
            }
        }
    }
}
