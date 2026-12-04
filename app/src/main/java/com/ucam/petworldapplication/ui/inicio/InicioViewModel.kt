package com.ucam.petworldapplication.ui.inicio

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.recomendaciones.RecomendadorAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class InicioViewModel @Inject constructor(
    private val repositorioAnimales: RepositorioAnimales,
    private val recomendadorAnimales: RecomendadorAnimales
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoInicio>(EstadoInicio.Cargando)
    val estado: StateFlow<EstadoInicio> = _estado.asStateFlow()

    init {
        cargarInicio()
    }

    fun cargarInicio() {
        _estado.value = EstadoInicio.Cargando
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimalesDestacados()
                .onSuccess { lista ->
                    val recomendados = recomendadorAnimales.recomendar(lista)
                    _estado.value = EstadoInicio.Exito(recomendados)
                }
                .onFailure {
                    _estado.value = EstadoInicio.Error
                }
        }
    }
}
