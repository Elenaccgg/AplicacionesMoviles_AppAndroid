package com.ucam.petworldapplication.ui.tema

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ucam.petworldapplication.datos.preferencias.PreferenciaTema
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class TemaViewModel @Inject constructor(
    repositorioPreferencias: RepositorioPreferencias
) : ViewModel() {

    // Tema guardado en DataStore. Vale null hasta que DataStore responde,
    // y mientras tanto se mantiene la Splash Screen para que no haya un parpadeo.
    // Eagerly, como en SesionViewModel, porque la Splash lo consulta antes de dibujar nada
    val tema: StateFlow<PreferenciaTema?> = repositorioPreferencias.tema
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = null
        )
}