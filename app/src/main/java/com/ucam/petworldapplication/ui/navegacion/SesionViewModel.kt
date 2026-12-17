package com.ucam.petworldapplication.ui.navegacion

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.tareas.ProgramadorAvisosSolicitudes
import com.ucam.petworldapplication.tareas.ProgramadorRecordatorioVisitas
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Los tres momentos posibles de la sesión al usar la app
sealed interface EstadoSesion {
    // Todavía no se sabe si hay sesión: se mantiene la pantalla de carga
    data object Comprobando : EstadoSesion
    data object Iniciada : EstadoSesion
    data object SinSesion : EstadoSesion
}

@HiltViewModel
class SesionViewModel @Inject constructor(
    private val repositorioAcceso: RepositorioAcceso,
    private val programadorAvisos: ProgramadorAvisosSolicitudes,
    private val programadorRecordatorioVisitas: ProgramadorRecordatorioVisitas
) : ViewModel() {

    // Convierte el uid del repositorio (o null) en un estado que entiende la navegación
    val estadoSesion: StateFlow<EstadoSesion> = repositorioAcceso.idUsuarioActual
        .map { id -> if (id != null) EstadoSesion.Iniciada else EstadoSesion.SinSesion }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = EstadoSesion.Comprobando
        )

    // Avisos de cambio de estado de solicitud (F6-09) y recordatorios de visita (F6-10):
    // se programan mientras haya sesión y se cancelan al cerrarla
    init {
        viewModelScope.launch {
            repositorioAcceso.idUsuarioActual
                .distinctUntilChanged()
                .collect { idUsuario ->
                    if (idUsuario != null) {
                        programadorAvisos.programar()
                    } else {
                        programadorAvisos.cancelar()
                        programadorRecordatorioVisitas.cancelarTodosLosRecordatorios()
                    }
                }
        }
    }

    fun cerrarSesion() {
        programadorRecordatorioVisitas.cancelarTodosLosRecordatorios()
        repositorioAcceso.cerrarSesion()
    }
}
