package com.ucam.petworldapplication.ui.visitas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MisVisitasViewModel @Inject constructor(
    private val repositorioVisitas: RepositorioVisitas,
    private val repositorioAnimales: RepositorioAnimales
) : ViewModel() {

    private val _estado = MutableStateFlow<EstadoMisVisitas>(EstadoMisVisitas.Cargando)
    val estado: StateFlow<EstadoMisVisitas> = _estado.asStateFlow()

    // Se carga cada vez que se abre la pantalla, así se ven los cambios hechos desde otra pantalla
    init {
        cargarVisitas()
    }

    // Pública para que el botón "Reintentar" de la pantalla pueda llamarla
    fun cargarVisitas() {
        _estado.value = EstadoMisVisitas.Cargando
        viewModelScope.launch {
            repositorioVisitas.obtenerMisVisitas()
                .onSuccess { visitas ->
                    val conDetalles = coroutineScope {
                        // Varias visitas pueden ser de la misma protectora: cada una se pide una sola vez
                        val protectoras = visitas.map { it.idProtectora }.distinct()
                            .map { id -> async { id to repositorioAnimales.obtenerProtectora(id).getOrNull() } }
                            .awaitAll()
                            .toMap()

                        // Los animales se piden a la vez (async) y no uno detrás de otro
                        visitas.map { visita ->
                            async {
                                VisitaConDetalles(
                                    visita = visita,
                                    animal = repositorioAnimales.obtenerAnimal(visita.idAnimal).getOrNull(),
                                    protectora = protectoras[visita.idProtectora]
                                )
                            }
                        }.awaitAll()
                    }
                    _estado.value = separarProximasYAnteriores(conDetalles)
                }
                .onFailure { _estado.value = EstadoMisVisitas.Error }
        }
    }

    private fun separarProximasYAnteriores(visitas: List<VisitaConDetalles>): EstadoMisVisitas.Exito {
        val (proximas, anteriores) = visitas.partition {
            it.visita.estado == EstadoVisita.PROGRAMADA && !it.visita.esPasada
        }
        return EstadoMisVisitas.Exito(
            proximas = proximas.sortedBy { it.visita.fechaHora },
            anteriores = anteriores.sortedByDescending { it.visita.fechaHora }
        )
    }
}