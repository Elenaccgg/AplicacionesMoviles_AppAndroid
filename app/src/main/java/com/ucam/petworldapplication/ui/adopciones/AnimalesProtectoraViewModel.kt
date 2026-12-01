package com.ucam.petworldapplication.ui.adopciones

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Especie
import com.ucam.petworldapplication.datos.modelo.Tamano
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.ui.navegacion.RutaAnimalesProtectora
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AnimalesProtectoraViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    // Lee el idProtectora de la ruta, sin que la pantalla se lo pase
    private val idProtectora = savedStateHandle.toRoute<RutaAnimalesProtectora>().idProtectora

    // La carga y los filtros se guardan por separado: así, al reintentar la carga,
    // los filtros elegidos se conservan
    private val carga = MutableStateFlow<CargaAnimales>(CargaAnimales.Cargando)
    private val filtros = MutableStateFlow(FiltrosAdopcion())

    // Cada vez que cambia la carga o un filtro, se recalcula el estado de la pantalla
    val estado: StateFlow<EstadoAnimalesProtectora> =
        combine(carga, filtros) { cargaActual, filtrosActuales ->
            when (cargaActual) {
                CargaAnimales.Cargando -> EstadoAnimalesProtectora.Cargando
                CargaAnimales.Error -> EstadoAnimalesProtectora.Error
                is CargaAnimales.Listo -> EstadoAnimalesProtectora.Exito(
                    animales = cargaActual.animales.filter(filtrosActuales::cumple),
                    filtros = filtrosActuales,
                    protectoraSinAnimales = cargaActual.animales.isEmpty()
                )
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = EstadoAnimalesProtectora.Cargando
        )

    init {
        cargarAnimales()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarAnimales() {
        carga.value = CargaAnimales.Cargando
        viewModelScope.launch {
            repositorioAnimales.obtenerAnimalesDeProtectora(idProtectora)
                .onSuccess { carga.value = CargaAnimales.Listo(it) }
                .onFailure { carga.value = CargaAnimales.Error }
        }
    }

    fun alternarEspecie(especie: Especie) {
        filtros.update { it.copy(especies = it.especies.alternar(especie)) }
    }

    fun alternarTamano(tamano: Tamano) {
        filtros.update { it.copy(tamanos = it.tamanos.alternar(tamano)) }
    }

    fun alternarEdad(rango: RangoEdad) {
        filtros.update { it.copy(edades = it.edades.alternar(rango)) }
    }

    fun limpiarFiltros() {
        filtros.value = FiltrosAdopcion()
    }

    // Resultado de pedir los animales al repositorio, sin filtrar
    private sealed interface CargaAnimales {
        data object Cargando : CargaAnimales
        data object Error : CargaAnimales
        data class Listo(val animales: List<Animal>) : CargaAnimales
    }
}