package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TiendaViewModel @Inject constructor(
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    // Solo el ViewModel puede cambiar el estado; la pantalla solo lo lee
    private val _estado = MutableStateFlow<EstadoTienda>(EstadoTienda.Cargando)
    val estado: StateFlow<EstadoTienda> = _estado.asStateFlow()

    init {
        cargarProductos()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarProductos() {
        _estado.value = EstadoTienda.Cargando
        viewModelScope.launch {
            repositorioProductos.obtenerProductos()
                .onSuccess { _estado.value = EstadoTienda.Exito(it) }
                .onFailure { _estado.value = EstadoTienda.Error }
        }
    }
}