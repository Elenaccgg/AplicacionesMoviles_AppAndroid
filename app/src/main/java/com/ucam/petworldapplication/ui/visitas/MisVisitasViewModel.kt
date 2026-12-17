package com.ucam.petworldapplication.ui.visitas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioVisita
import com.ucam.petworldapplication.tareas.ProgramadorRecordatorioVisitas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisVisitasViewModel @Inject constructor(
    private val repositorioVisitas: RepositorioVisitas,
    private val repositorioAnimales: RepositorioAnimales,
    private val programadorRecordatorioVisitas: ProgramadorRecordatorioVisitas
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoMisVisitas>(EstadoMisVisitas.Cargando)
    val estado: StateFlow<EstadoMisVisitas> = _estado.asStateFlow()

    // F5-08: true mientras se anula una visita, para desactivar los botones y no anular dos veces
    private val _anulando = MutableStateFlow(false)
    val anulando: StateFlow<Boolean> = _anulando.asStateFlow()

    // F5-08: mensaje corto para la Snackbar tras anular (o al fallar). null si no hay ninguno
    private val _mensaje = MutableStateFlow<Int?>(null)
    val mensaje: StateFlow<Int?> = _mensaje.asStateFlow()

    init {
        cargarVisitas()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarVisitas() {
        cargar(mostrarCargando = true)
    }

    /**
     * Vuelve a leer las visitas sin quitar la lista de la pantalla (F5-08).
     * La pantalla la llama al volver a ella, por ejemplo después de modificar una visita.
     * Si todavía no hay lista (cargando o error), no hace nada.
     */
    fun refrescar() {
        if (_estado.value is EstadoMisVisitas.Exito) {
            cargar(mostrarCargando = false)
        }
    }

    /** Anula la visita (F5-08). Al terminar, recarga la lista para que salga como anulada. */
    fun anularVisita(idVisita: String) {
        if (_anulando.value) return
        _anulando.value = true
        viewModelScope.launch {
            val resultado = repositorioVisitas.anularVisita(idVisita)
            if (resultado == ResultadoCambioVisita.Hecho) {
                programadorRecordatorioVisitas.cancelarRecordatorio(idVisita)
            }
            _anulando.value = false
            _mensaje.value = when (resultado) {
                ResultadoCambioVisita.Hecho -> R.string.mis_visitas_anulada
                ResultadoCambioVisita.NoModificable -> R.string.visitas_error_no_modificable
                ResultadoCambioVisita.SinConexion -> R.string.visitas_error_sin_conexion
                ResultadoCambioVisita.Error -> R.string.mis_visitas_error_anular
            }
            // Si se ha anulado (o ya no se podía), la lista ha cambiado: se recarga
            if (resultado == ResultadoCambioVisita.Hecho || resultado == ResultadoCambioVisita.NoModificable) {
                cargar(mostrarCargando = false)
            }
        }
    }

    // La pantalla la llama cuando la Snackbar ya ha mostrado el mensaje
    fun mensajeMostrado() {
        _mensaje.value = null
    }

    private fun cargar(mostrarCargando: Boolean) {
        if (mostrarCargando) {
            _estado.value = EstadoMisVisitas.Cargando
        }
        viewModelScope.launch {
            repositorioVisitas.obtenerMisVisitas()
                .onSuccess { visitas ->
                    val conDetalles = coroutineScope {
                        // Varias visitas pueden ser de la misma protectora: cada una se pide una sola vez
                        val protectoras = visitas.map { it.idProtectora }.distinct()
                            .map { id -> async { id to repositorioAnimales.obtenerProtectora(id).getOrNull() } }
                            .awaitAll()
                            .toMap()

                        // Los animales se piden a la vez (async) y no uno detrás de otro
                        visitas.map { visita ->
                            async {
                                VisitaConDetalles(
                                    visita = visita,
                                    animal = repositorioAnimales.obtenerAnimal(visita.idAnimal).getOrNull(),
                                    protectora = protectoras[visita.idProtectora]
                                )
                            }
                        }.awaitAll()
                    }
                    _estado.value = separarProximasYAnteriores(conDetalles)
                }
                .onFailure {
                    // Al refrescar se deja la lista que ya había; solo se avisa del error en la carga normal
                    if (mostrarCargando) {
                        _estado.value = EstadoMisVisitas.Error
                    }
                }
        }
    }

    private fun separarProximasYAnteriores(visitas: List<VisitaConDetalles>): EstadoMisVisitas.Exito {
        val (proximas, anteriores) = visitas.partition {
            it.visita.estado == EstadoVisita.PROGRAMADA && !it.visita.esPasada
        }
        return EstadoMisVisitas.Exito(
            proximas = proximas.sortedBy { it.visita.fechaHora },
            anteriores = anteriores.sortedByDescending { it.visita.fechaHora }
        )
    }
}
