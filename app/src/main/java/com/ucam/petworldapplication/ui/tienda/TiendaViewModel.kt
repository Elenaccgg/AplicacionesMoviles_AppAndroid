package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TiendaViewModel @Inject constructor(
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    // Solo el ViewModel puede cambiar el estado; la pantalla solo lo lee
    private val _estado = MutableStateFlow<EstadoTienda>(EstadoTienda.Cargando)
    val estado: StateFlow<EstadoTienda> = _estado.asStateFlow()

    // F6-06: ids de los productos favoritos del usuario, para pintar el corazón de cada tarjeta.
    // Es un Set (conjunto): comprobar si un id está dentro es inmediato, aunque haya muchos.
    // Va aparte del estado, como en el detalle: cambia al pulsar un corazón sin recargar la tienda
    val idsFavoritos: StateFlow<Set<String>> = repositorioProductos.observarFavoritos()
        .map { favoritos -> favoritos.map { it.id }.toSet() }
        // Si Room falla, los corazones salen vacíos en vez de cerrarse la app
        .catch { emit(emptySet()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptySet()
        )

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

    // F6-06: igual que en el detalle, recibe el valor nuevo (true = marcar, false = desmarcar)
    fun marcarFavorito(idProducto: String, esFavorito: Boolean) {
        viewModelScope.launch {
            repositorioProductos.marcarFavorito(idProducto, esFavorito)
        }
    }
}