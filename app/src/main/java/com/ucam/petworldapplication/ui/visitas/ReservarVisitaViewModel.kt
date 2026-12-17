package com.ucam.petworldapplication.ui.visitas

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.google.firebase.Timestamp
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Visita
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioVisita
import com.ucam.petworldapplication.datos.repositorio.ResultadoEnvioVisita
import com.ucam.petworldapplication.tareas.ProgramadorRecordatorioVisitas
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

/**
 * Reserva una visita (F5-07) o modifica una ya reservada (F5-08).
 * Si la ruta trae idVisita, se modifica esa visita; si no, se crea una nueva.
 */
@HiltViewModel
class ReservarVisitaViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales,
    private val repositorioVisitas: RepositorioVisitas,
    private val programadorRecordatorioVisitas: ProgramadorRecordatorioVisitas
) : ViewModel() {

    private val ruta = savedStateHandle.toRoute<RutaReservarVisita>()
    private val idAnimal = ruta.idAnimal
    private val idVisita = ruta.idVisita

    private val _estado = MutableStateFlow(EstadoReservarVisita(esEdicion = idVisita != null))
    val estado: StateFlow<EstadoReservarVisita> = _estado.asStateFlow()

    // La fecha y hora de la visita se ponen una sola vez: si se reintenta la carga,
    // no se pisa lo que el usuario ya haya cambiado
    private var fechaInicialPuesta = false

    init {
        cargarDatos()
    }

    // Pública para que los botones "Reintentar" de la pantalla puedan llamarla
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
        if (idVisita != null) {
            cargarVisita(idVisita)
        }
    }

    // F5-08: lee la visita del servidor y pone su fecha y hora en los selectores
    private fun cargarVisita(id: String) {
        _estado.update { it.copy(cargandoVisita = true, errorVisita = null, visitaNoModificable = false) }
        viewModelScope.launch {
            repositorioVisitas.obtenerVisita(id)
                .onSuccess { visita ->
                    val fechaHora = visita.fechaHora
                    if (visita.estado != EstadoVisita.PROGRAMADA || visita.esPasada || fechaHora == null) {
                        // Ya pasó o está anulada (por ejemplo, desde otro móvil): no se puede modificar
                        _estado.update {
                            it.copy(
                                cargandoVisita = false,
                                errorVisita = R.string.visitas_error_no_modificable,
                                visitaNoModificable = true
                            )
                        }
                    } else {
                        ponerFechaInicial(visita)
                    }
                }
                .onFailure {
                    _estado.update {
                        it.copy(cargandoVisita = false, errorVisita = R.string.visitas_error_cargar_visita)
                    }
                }
        }
    }

    private fun ponerFechaInicial(visita: Visita) {
        val fechaHora = visita.fechaHora ?: return
        if (fechaInicialPuesta) {
            _estado.update { it.copy(cargandoVisita = false) }
            return
        }
        fechaInicialPuesta = true

        // El DatePicker trabaja con el día a las 00:00 en UTC; la hora va aparte, en hora local.
        // Es la conversión contraria a la de confirmarReserva
        val local = Calendar.getInstance().apply { time = fechaHora.toDate() }
        val diaUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH))
        }
        _estado.update {
            it.copy(
                cargandoVisita = false,
                fechaMillis = diaUtc.timeInMillis,
                hora = local.get(Calendar.HOUR_OF_DAY),
                minuto = local.get(Calendar.MINUTE)
            )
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
        // Al modificar, hace falta haber cargado bien la visita
        if (actual.esEdicion && (actual.cargandoVisita || actual.errorVisita != null)) return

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

        if (idVisita != null) {
            guardarCambios(idVisita, animal.nombre, timestamp)
        } else {
            crearVisita(animal.id, animal.nombre, animal.idProtectora, timestamp)
        }
    }

    private fun crearVisita(idAnimal: String, nombreAnimal: String, idProtectora: String, fechaHora: Timestamp) {
        _estado.update { it.copy(enviando = true, errorEnvio = null) }
        viewModelScope.launch {
            val resultado = repositorioVisitas.crearVisita(
                idAnimal = idAnimal,
                idProtectora = idProtectora, // Usa directamente idProtectora que viene en el animal
                fechaHora = fechaHora
            )
            if (resultado is ResultadoEnvioVisita.Creada) {
                programadorRecordatorioVisitas.programarRecordatorio(
                    idVisita = resultado.idVisita,
                    nombreAnimal = nombreAnimal,
                    fechaHora = fechaHora
                )
            }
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

    // F5-08: si falla, la fecha y hora elegidas se quedan en el estado para volver a intentarlo
    private fun guardarCambios(id: String, nombreAnimal: String, fechaHora: Timestamp) {
        _estado.update { it.copy(enviando = true, errorEnvio = null) }
        viewModelScope.launch {
            val resultado = repositorioVisitas.cambiarFechaHora(id, fechaHora)
            if (resultado == ResultadoCambioVisita.Hecho) {
                programadorRecordatorioVisitas.programarRecordatorio(
                    idVisita = id,
                    nombreAnimal = nombreAnimal,
                    fechaHora = fechaHora
                )
            }
            _estado.update {
                when (resultado) {
                    ResultadoCambioVisita.Hecho ->
                        it.copy(enviando = false, visitaGuardada = true)
                    ResultadoCambioVisita.NoModificable ->
                        it.copy(enviando = false, errorEnvio = R.string.visitas_error_no_modificable)
                    ResultadoCambioVisita.SinConexion ->
                        it.copy(enviando = false, errorEnvio = R.string.visitas_error_sin_conexion)
                    ResultadoCambioVisita.Error ->
                        it.copy(enviando = false, errorEnvio = R.string.visitas_error_guardar_cambios)
                }
            }
        }
    }
}
