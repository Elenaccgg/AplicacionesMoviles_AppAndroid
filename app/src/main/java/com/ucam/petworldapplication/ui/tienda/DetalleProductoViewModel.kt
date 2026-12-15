package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.tareas.ProgramadorAvisoStock
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * El idProducto llega al crear el ViewModel (inyección asistida, F7-01) y no de la ruta:
 * así el mismo detalle sirve como pantalla propia (RutaDetalleProducto, desde «Mis favoritos»)
 * y como panel de detalle junto a la Tienda en pantallas anchas.
 */
@HiltViewModel(assistedFactory = DetalleProductoViewModel.Fabrica::class)
class DetalleProductoViewModel @AssistedInject constructor(
    @Assisted private val idProducto: String,
    private val repositorioProductos: RepositorioProductos,
    private val repositorioAvisosStock: RepositorioAvisosStock,
    private val programadorAvisoStock: ProgramadorAvisoStock
) : ViewModel() {

    // Hilt crea la implementación: la pantalla la usa para pasar el idProducto
    @AssistedFactory
    interface Fabrica {
        fun crear(idProducto: String): DetalleProductoViewModel
    }

    // Solo el ViewModel puede cambiar el estado; la pantalla solo lo lee
    private val _estado = MutableStateFlow<EstadoDetalleProducto>(EstadoDetalleProducto.Cargando)
    val estado: StateFlow<EstadoDetalleProducto> = _estado.asStateFlow()

    // F6-06: true si el producto es favorito del usuario con sesión iniciada.
    // Va aparte del estado porque cambia solo (al pulsar el corazón) sin recargar el producto.
    // stateIn convierte el Flow del repositorio en un StateFlow que la pantalla puede leer
    val esFavorito: StateFlow<Boolean> = repositorioProductos.observarEsFavorito(idProducto)
        .stateIn(
            scope = viewModelScope,
            // Deja de escuchar a Room 5 s después de salir de la pantalla.
            // Los 5 s evitan reiniciarlo al girar el móvil
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = false
        )

    init {
        cargarProducto()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarProducto() {
        _estado.value = EstadoDetalleProducto.Cargando
        viewModelScope.launch {
            repositorioProductos.obtenerProducto(idProducto)
                .onSuccess { producto ->
                    val suscrito = repositorioAvisosStock.estaSuscrito(idProducto)
                    _estado.value = EstadoDetalleProducto.Exito(
                        producto = producto,
                        suscritoAvisoStock = suscrito
                    )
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

    fun alternarSuscripcionStock() {
        val exitoActual = _estado.value as? EstadoDetalleProducto.Exito ?: return
        val id = exitoActual.producto.id

        viewModelScope.launch {
            if (exitoActual.suscritoAvisoStock) {
                repositorioAvisosStock.desuscribirse(id)
                _estado.update {
                    if (it is EstadoDetalleProducto.Exito) it.copy(suscritoAvisoStock = false) else it
                }
            } else {
                repositorioAvisosStock.suscribirse(id)
                _estado.update {
                    if (it is EstadoDetalleProducto.Exito) it.copy(suscritoAvisoStock = true) else it
                }
                // Programar comprobación periódica con el programador de tareas (F6-08)
                programadorAvisoStock.programarComprobacionPeriodica()
            }
        }
    }

    // F6-06: recibe el valor nuevo (true = marcar, false = desmarcar).
    // No hace falta actualizar esFavorito a mano: Room avisa del cambio y se actualiza solo
    fun marcarFavorito(esFavorito: Boolean) {
        viewModelScope.launch {
            repositorioProductos.marcarFavorito(idProducto, esFavorito)
        }
    }
}