package com.ucam.petworldapplication.ui.tienda

import android.content.Context
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.tareas.WorkerComprobadorStock
import com.ucam.petworldapplication.ui.navegacion.RutaDetalleProducto
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class DetalleProductoViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioProductos: RepositorioProductos,
    private val repositorioAvisosStock: RepositorioAvisosStock,
    @param:ApplicationContext private val contexto: Context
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
                // Encolar comprobación periódica con WorkManager (F6-08) con restricción de red conectada
                val restricciones = Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()

                val peticionTrabajo = PeriodicWorkRequestBuilder<WorkerComprobadorStock>(
                    15, TimeUnit.MINUTES
                )
                    .setConstraints(restricciones)
                    .build()

                WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(
                    WorkerComprobadorStock.NOMBRE_TRABAJO_PERIODICO,
                    ExistingPeriodicWorkPolicy.KEEP,
                    peticionTrabajo
                )
            }
        }
    }
}
