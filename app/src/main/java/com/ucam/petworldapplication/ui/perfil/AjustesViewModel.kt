package com.ucam.petworldapplication.ui.perfil

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.TipoAviso
import com.ucam.petworldapplication.tareas.WorkerPruebaNotificacion
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val repositorioPreferencias: RepositorioPreferencias,
    @param:ApplicationContext private val contexto: Context
) : ViewModel() {

    // El estado sale directamente de DataStore: se juntan el tema y los tres avisos.
    // Cuando cambia cualquiera de ellos, se crea un estado nuevo y la pantalla se actualiza sola
    val estado: StateFlow<EstadoAjustes> = combine(
        repositorioPreferencias.tema,
        repositorioPreferencias.avisoActivado(TipoAviso.STOCK),
        repositorioPreferencias.avisoActivado(TipoAviso.SOLICITUDES),
        repositorioPreferencias.avisoActivado(TipoAviso.VISITAS)
    ) { tema, stock, solicitudes, visitas ->
        EstadoAjustes(
            tema = tema,
            avisosStock = stock,
            avisosSolicitudes = solicitudes,
            recordatoriosVisitas = visitas
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = EstadoAjustes()
    )

    // Al tocar el interruptor, la elección del usuario pasa a mandar sobre el sistema
    fun cambiarModoOscuro(activado: Boolean) {
        val tema = if (activado) PreferenciaTema.OSCURO else PreferenciaTema.CLARO
        viewModelScope.launch {
            repositorioPreferencias.guardarTema(tema)
        }
    }

    // Al tocar un interruptor de «Notificaciones» se guarda en DataStore.
    // No hace falta tocar el estado a mano: DataStore avisa y el estado se actualiza solo
    fun cambiarAviso(tipo: TipoAviso, activado: Boolean) {
        viewModelScope.launch {
            repositorioPreferencias.guardarAvisoActivado(tipo, activado)
        }
    }

    /** Programa una notificación de prueba en WorkManager para verificar la infraestructura local (F6-01). */
    fun lanzarNotificacionPrueba() {
        val peticionTrabajo = OneTimeWorkRequestBuilder<WorkerPruebaNotificacion>().build()
        WorkManager.getInstance(contexto).enqueue(peticionTrabajo)
    }
}
