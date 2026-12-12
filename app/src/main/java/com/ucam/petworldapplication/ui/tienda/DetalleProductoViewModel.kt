package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.ui.navegacion.RutaDetalleProducto
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetalleProductoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    // El id llega en la ruta: la Tienda navega a RutaDetalleProducto(idProducto)
    private val idProducto = savedStateHandle.toRoute<RutaDetalleProducto>().idProducto

    // Solo el ViewModel puede cambiar el estado; la pantalla solo lo lee
    private val _estado = MutableStateFlow<EstadoDetalleProducto>(EstadoDetalleProducto.Cargando)
    val estado: StateFlow<EstadoDetalleProducto> = _estado.asStateFlow()

    init {
        cargarProducto()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarProducto() {
        _estado.value = EstadoDetalleProducto.Cargando
        viewModelScope.launch {
            repositorioProductos.obtenerProducto(idProducto)
                .onSuccess { producto ->
                    _estado.value = EstadoDetalleProducto.Exito(producto)
                }
                .onFailure { error ->
                    // El repositorio lanza NoSuchElementException si el producto no existe;
                    // cualquier otro fallo (sin conexión y sin caché...) es un error con reintentar
                    _estado.value = if (error is NoSuchElementException) {
                        EstadoDetalleProducto.NoEncontrado
                    } else {
                        EstadoDetalleProducto.Error
                    }
                }
        }
    }
}