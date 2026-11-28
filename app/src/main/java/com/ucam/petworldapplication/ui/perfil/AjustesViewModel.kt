package com.ucam.petworldapplication.ui.perfil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AjustesViewModel @Inject constructor(
    private val repositorioPreferencias: RepositorioPreferencias
) : ViewModel() {

    // El estado sale directamente de DataStore: cuando se guarda un tema nuevo,
    // DataStore avisa y la pantalla se actualiza sola
    val estado: StateFlow<EstadoAjustes> = repositorioPreferencias.tema
        .map { tema -> EstadoAjustes(tema = tema) }
        .stateIn(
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
}
