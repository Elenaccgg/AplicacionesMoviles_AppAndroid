package com.ucam.petworldapplication.ui.adopciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.ui.navegacion.RutaAnimalesProtectora
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimalesProtectoraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    // Lee el idProtectora de la ruta, sin que la pantalla se lo pase
    private val idProtectora = savedStateHandle.toRoute<RutaAnimalesProtectora>().idProtectora

    private val _estado = MutableStateFlow<EstadoAnimalesProtectora>(EstadoAnimalesProtectora.Cargando)
    val estado: StateFlow<EstadoAnimalesProtectora> = _estado.asStateFlow()

    init {
        cargarAnimales()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarAnimales() {
        _estado.value = EstadoAnimalesProtectora.Cargando
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimalesDeProtectora(idProtectora)
                .onSuccess { _estado.value = EstadoAnimalesProtectora.Exito(it) }
                .onFailure { _estado.value = EstadoAnimalesProtectora.Error }
        }
    }
}