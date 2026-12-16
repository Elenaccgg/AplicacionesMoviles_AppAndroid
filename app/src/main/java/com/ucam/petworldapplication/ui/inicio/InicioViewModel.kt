package com.ucam.petworldapplication.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.recomendaciones.RecomendadorAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.ResultadoPerfil
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val repositorioAnimales: RepositorioAnimales,
    private val recomendadorAnimales: RecomendadorAnimales,
    private val repositorioAcceso: RepositorioAcceso,
    private val repositorioProductos: RepositorioProductos,
    private val repositorioVisitas: RepositorioVisitas
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoInicio())
    val estado: StateFlow<EstadoInicio> = _estado.asStateFlow()

    init {
        cargarInicio()
        observarFavoritos()
    }

    // También la usa el botón «Reintentar». Cada parte se pide por separado,
    // así lo que llega antes se ve antes y un fallo en una no tapa las demás
    fun cargarInicio() {
        _estado.update { it.copy(cargando = true, error = false) }

        viewModelScope.launch {
            repositorioAnimales.obtenerAnimalesDestacados()
                .onSuccess { lista ->
                    val recomendados = recomendadorAnimales.recomendar(lista)
                    _estado.update { it.copy(cargando = false, recomendados = recomendados) }
                }
                .onFailure {
                    _estado.update { it.copy(cargando = false, error = true) }
                }
        }
        cargarNombre()
        cargarProductosDestacados()
    }

    private fun cargarNombre() {
        viewModelScope.launch {
            val resultado = repositorioAcceso.obtenerPerfil()
            if (resultado is ResultadoPerfil.Exito) {
                // Solo el nombre de pila: «Hola, Elena» y no «Hola, Elena Martínez López»
                val nombre = resultado.perfil.nombre.trim().substringBefore(' ')
                _estado.update { it.copy(nombre = nombre.ifBlank { null }) }
            }
        }
    }

    private fun cargarProductosDestacados() {
        viewModelScope.launch {
            repositorioProductos.obtenerProductos().onSuccess { productos ->
                // Solo los que se pueden comprar ahora: no tiene sentido destacar uno agotado
                val destacados = productos.filter { it.stock > 0 }.take(MAX_PRODUCTOS_DESTACADOS)
                _estado.update { it.copy(productosDestacados = destacados) }
            }
        }
    }

    /**
     * Busca la visita programada más cercana. La pantalla la llama cada vez que vuelve a verse,
     * para que aparezca justo después de reservar una o desaparezca al anularla.
     * Si falla, se deja la que hubiera.
     */
    fun refrescarProximaVisita() {
        viewModelScope.launch {
            repositorioVisitas.obtenerMisVisitas().onSuccess { visitas ->
                // Mismo criterio que «Mis visitas»: programada y todavía por llegar
                val visita = visitas
                    .filter { it.estado == EstadoVisita.PROGRAMADA && !it.esPasada && it.fechaHora != null }
                    .minByOrNull { it.fechaHora!! }

                if (visita == null) {
                    _estado.update { it.copy(proximaVisita = null) }
                    return@onSuccess
                }

                // El animal y la protectora se piden a la vez (async) y no uno detrás de otro
                val animal = async { repositorioAnimales.obtenerAnimal(visita.idAnimal).getOrNull() }
                val protectora = async { repositorioAnimales.obtenerProtectora(visita.idProtectora).getOrNull() }
                val proxima = ProximaVisita(
                    fechaHora = visita.fechaHora!!,
                    nombreAnimal = animal.await()?.nombre,
                    nombreProtectora = protectora.await()?.nombre
                )
                _estado.update { it.copy(proximaVisita = proxima) }
            }
        }
    }

    // Igual que en la Tienda: el corazón de las tarjetas de productos funciona también aquí
    fun marcarFavorito(idProducto: String, esFavorito: Boolean) {
        viewModelScope.launch {
            repositorioProductos.marcarFavorito(idProducto, esFavorito)
        }
    }

    private fun observarFavoritos() {
        viewModelScope.launch {
            repositorioProductos.observarFavoritos().collect { favoritos ->
                _estado.update { it.copy(idsFavoritos = favoritos.map { producto -> producto.id }.toSet()) }
            }
        }
    }

    private companion object {
        const val MAX_PRODUCTOS_DESTACADOS = 6
    }
}