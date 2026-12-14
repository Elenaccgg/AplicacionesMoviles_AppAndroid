package com.ucam.petworldapplication.ui.tienda

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.modelo.Producto
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisFavoritosViewModel @Inject constructor(
    private val repositorioProductos: RepositorioProductos
) : ViewModel() {

    // No hay función cargar(): el ViewModel escucha a Room todo el rato.
    // Cada vez que cambian los favoritos llega una lista nueva y la pantalla se redibuja sola
    val estado: StateFlow<EstadoMisFavoritos> = repositorioProductos.observarFavoritos()
        // Cada lista que llega se convierte en un estado Exito.
        // <List<Producto>, EstadoMisFavoritos> le dice a Kotlin que el resultado es
        // un estado cualquiera y no solo Exito: si no, el catch no podría emitir Error
        .map<List<Producto>, EstadoMisFavoritos> { productos -> EstadoMisFavoritos.Exito(productos) }
        // Si Room falla, se muestra el estado de error en vez de cerrarse la app
        .catch { emit(EstadoMisFavoritos.Error) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoMisFavoritos.Cargando
        )

    // No hace falta tocar el estado: Room avisa del cambio y el producto desaparece de la lista
    fun quitarFavorito(idProducto: String) {
        viewModelScope.launch {
            repositorioProductos.marcarFavorito(idProducto, esFavorito = false)
        }
    }
}