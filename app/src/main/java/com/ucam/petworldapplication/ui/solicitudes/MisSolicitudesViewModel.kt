package com.ucam.petworldapplication.ui.solicitudes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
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
}