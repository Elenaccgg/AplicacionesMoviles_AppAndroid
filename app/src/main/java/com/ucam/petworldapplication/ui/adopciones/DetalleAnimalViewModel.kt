package com.ucam.petworldapplication.ui.adopciones

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * El idAnimal llega al crear el ViewModel (inyección asistida, F7-01) y no de la ruta:
 * así la misma ficha sirve como pantalla propia (RutaDetalleAnimal) y como panel de
 * detalle junto a la lista de animales en pantallas anchas.
 */
@HiltViewModel(assistedFactory = DetalleAnimalViewModel.Fabrica::class)
class DetalleAnimalViewModel @AssistedInject constructor(
    @Assisted private val idAnimal: String,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    // Hilt crea la implementación: la pantalla la usa para pasar el idAnimal
    @AssistedFactory
    interface Fabrica {
        fun crear(idAnimal: String): DetalleAnimalViewModel
    }

    private val _estado = MutableStateFlow<EstadoDetalleAnimal>(EstadoDetalleAnimal.Cargando)
    val estado: StateFlow<EstadoDetalleAnimal> = _estado.asStateFlow()

    init {
        cargarDetalle()
    }

    fun cargarDetalle() {
        _estado.value = EstadoDetalleAnimal.Cargando
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimal(idAnimal)
                .onSuccess { animal ->
                    val protectoraResult = repositorioAnimales.obtenerProtectora(animal.idProtectora)
                    val protectora = protectoraResult.getOrNull()
                    _estado.value = EstadoDetalleAnimal.Exito(
                        animal = animal,
                        protectora = protectora
                    )
                }
                .onFailure { error ->
                    if (error is NoSuchElementException) {
                        _estado.value = EstadoDetalleAnimal.NoEncontrado
                    } else {
                        _estado.value = EstadoDetalleAnimal.Error
                    }
                }
        }
    }
}