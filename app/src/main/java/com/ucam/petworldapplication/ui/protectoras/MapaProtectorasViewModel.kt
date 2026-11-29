package com.ucam.petworldapplication.ui.protectoras

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.datos.modelo.Protectora
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.ui.navegacion.RutaMapaProtectoras
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapaProtectorasViewModel @Inject constructor(
    private val repositorioAnimales: RepositorioAnimales,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoMapaProtectoras())
    val estado: StateFlow<EstadoMapaProtectoras> = _estado.asStateFlow()

    init {
        val ruta = savedStateHandle.toRoute<RutaMapaProtectoras>()
        cargarProtectoras(ruta.idProtectora)
    }

    fun cargarProtectoras(idProtectoraInicial: String? = null) {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repositorioAnimales.obtenerProtectoras()
                .onSuccess { lista ->
                    val inicial = if (idProtectoraInicial != null) {
                        lista.firstOrNull { it.id == idProtectoraInicial }
                    } else {
                        _estado.value.protectoraSeleccionada
                    }
                    _estado.update {
                        it.copy(
                            protectoras = lista,
                            protectoraSeleccionada = inicial,
                            cargando = false
                        )
                    }
                }
                .onFailure { error ->
                    _estado.update { it.copy(error = error.message, cargando = false) }
                }
        }
    }

    fun alSeleccionarProtectora(protectora: Protectora?) {
        _estado.update { it.copy(protectoraSeleccionada = protectora) }
    }

    fun alCambiarEstadoPermisoUbicacion(concedido: Boolean) {
        _estado.update { it.copy(permisoUbicacionConcedido = concedido) }
    }
}
