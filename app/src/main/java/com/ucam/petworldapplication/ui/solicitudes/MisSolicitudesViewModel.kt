package com.ucam.petworldapplication.ui.solicitudes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import com.ucam.petworldapplication.datos.repositorio.ResultadoCambioSolicitud
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisSolicitudesViewModel @Inject constructor(
    private val repositorioSolicitudes: RepositorioSolicitudes,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoMisSolicitudes>(EstadoMisSolicitudes.Cargando)
    val estado: StateFlow<EstadoMisSolicitudes> = _estado.asStateFlow()

    // Se carga cada vez que se abre la pantalla, así se ve el estado actualizado
    // si la protectora lo ha cambiado en la consola
    init {
        cargarSolicitudes()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarSolicitudes() {
        _estado.value = EstadoMisSolicitudes.Cargando
        viewModelScope.launch {
            repositorioSolicitudes.obtenerMisSolicitudes()
                .onSuccess { solicitudes ->
                    // Los animales se piden a la vez (async) y no uno detrás de otro
                    val conAnimal = coroutineScope {
                        solicitudes.map { solicitud ->
                            async {
                                val animal = repositorioAnimales
                                    .obtenerAnimal(solicitud.idAnimal)
                                    .getOrNull()
                                SolicitudConAnimal(solicitud, animal)
                            }
                        }.awaitAll()
                    }
                    _estado.value = EstadoMisSolicitudes.Exito(conAnimal)
                }
                .onFailure { _estado.value = EstadoMisSolicitudes.Error }
        }
    }

    // Cancela una solicitud pendiente (F5-06). No se borra: pasa a estado CANCELADA
    fun cancelarSolicitud(idSolicitud: String) {
        val actual = _estado.value as? EstadoMisSolicitudes.Exito ?: return
        if (actual.idCancelando != null) return // Ya se está cancelando otra

        _estado.value = actual.copy(idCancelando = idSolicitud, errorCancelar = null)
        viewModelScope.launch {
            val resultado = repositorioSolicitudes.cancelarSolicitud(idSolicitud)
            _estado.update { estado ->
                if (estado !is EstadoMisSolicitudes.Exito) return@update estado
                when (resultado) {
                    // Se cambia en la lista sin volver a pedirla a Firestore
                    ResultadoCambioSolicitud.Hecho -> estado.copy(
                        idCancelando = null,
                        solicitudes = estado.solicitudes.map { elemento ->
                            if (elemento.solicitud.id == idSolicitud) {
                                elemento.copy(
                                    solicitud = elemento.solicitud.copy(estado = EstadoSolicitud.CANCELADA)
                                )
                            } else {
                                elemento
                            }
                        }
                    )
                    ResultadoCambioSolicitud.NoModificable -> estado.copy(
                        idCancelando = null,
                        errorCancelar = R.string.mis_solicitudes_error_no_modificable
                    )
                    ResultadoCambioSolicitud.SinConexion -> estado.copy(
                        idCancelando = null,
                        errorCancelar = R.string.mis_solicitudes_error_sin_conexion
                    )
                    ResultadoCambioSolicitud.Error -> estado.copy(
                        idCancelando = null,
                        errorCancelar = R.string.mis_solicitudes_error_cancelar
                    )
                }
            }
        }
    }
}