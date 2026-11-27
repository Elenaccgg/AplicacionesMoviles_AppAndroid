package com.ucam.petworldapplication.ui.protectoras

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MapaProtectorasViewModel @Inject constructor(
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    private val _estado = MutableStateFlow(EstadoMapaProtectoras())
    val estado: StateFlow<EstadoMapaProtectoras> = _estado.asStateFlow()

    init {
        cargarProtectoras()
    }

    fun cargarProtectoras() {
        viewModelScope.launch {
            _estado.update { it.copy(cargando = true, error = null) }
            repositorioAnimales.obtenerProtectoras()
                .onSuccess { lista ->
                    _estado.update { it.copy(protectoras = lista, cargando = false) }
                }
                .onFailure { error ->
                    _estado.update { it.copy(error = error.message, cargando = false) }
                }
        }
    }
}
