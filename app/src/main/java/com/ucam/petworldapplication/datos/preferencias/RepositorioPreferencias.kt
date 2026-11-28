package com.ucam.petworldapplication.datos.preferencias

import kotlinx.coroutines.flow.Flow

// Preferencias del dispositivo (no de cada cuenta), guardadas en el móvil
interface RepositorioPreferencias {

    // Tema elegido. Emite un valor nuevo cada vez que cambia
    val tema: Flow<PreferenciaTema>

    // Guarda el tema elegido en Ajustes
    suspend fun guardarTema(tema: PreferenciaTema)
}