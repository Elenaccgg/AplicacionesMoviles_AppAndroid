package com.ucam.petworldapplication.ui.adopciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.ui.navegacion.RutaDetalleAnimal
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DetalleAnimalViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    private val idAnimal = savedStateHandle.toRoute<RutaDetalleAnimal>().idAnimal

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
