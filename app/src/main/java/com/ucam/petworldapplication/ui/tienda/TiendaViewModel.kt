package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.modelo.CategoriaProducto
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.ui.adopciones.alternar
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TiendaViewModel @Inject constructor(
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    // F6-04: la carga y los filtros se guardan por separado. Así, al reintentar la carga,
    // los filtros elegidos se conservan, y al cambiar un filtro no se vuelve a consultar nada
    private val carga = MutableStateFlow<CargaProductos>(CargaProductos.Cargando)
    private val filtros = MutableStateFlow(FiltrosTienda())

    // Cada vez que cambia la carga o un filtro, se recalcula el estado de la pantalla
    val estado: StateFlow<EstadoTienda> =
        combine(carga, filtros) { cargaActual, filtrosActuales ->
            when (cargaActual) {
                CargaProductos.Cargando -> EstadoTienda.Cargando
                CargaProductos.Error -> EstadoTienda.Error
                is CargaProductos.Listo -> EstadoTienda.Exito(
                    productos = cargaActual.productos.filter(filtrosActuales::cumple),
                    filtros = filtrosActuales,
                    tiendaSinProductos = cargaActual.productos.isEmpty()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoTienda.Cargando
        )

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
        carga.value = CargaProductos.Cargando
        viewModelScope.launch {
            repositorioProductos.obtenerProductos()
                .onSuccess { carga.value = CargaProductos.Listo(it) }
                .onFailure { carga.value = CargaProductos.Error }
        }
    }

    // F6-06: igual que en el detalle, recibe el valor nuevo (true = marcar, false = desmarcar)
    fun marcarFavorito(idProducto: String, esFavorito: Boolean) {
        viewModelScope.launch {
            repositorioProductos.marcarFavorito(idProducto, esFavorito)
        }
    }

    // F6-04: pulsar un chip lo marca si no lo estaba y lo desmarca si ya lo estaba
    fun alternarTipoAnimal(tipo: Especie) {
        filtros.update { it.copy(tiposAnimal = it.tiposAnimal.alternar(tipo)) }
    }

    fun alternarCategoria(categoria: CategoriaProducto) {
        filtros.update { it.copy(categorias = it.categorias.alternar(categoria)) }
    }

    fun limpiarFiltros() {
        filtros.value = FiltrosTienda()
    }

    // Resultado de pedir los productos al repositorio, sin filtrar
    private sealed interface CargaProductos {
        data object Cargando : CargaProductos
        data object Error : CargaProductos
        data class Listo(val productos: List<Producto>) : CargaProductos
    }
}