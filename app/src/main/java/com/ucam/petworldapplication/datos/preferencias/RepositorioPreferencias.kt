package com.ucam.petworldapplication.datos.preferencias

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// Preferencias del dispositivo (no de cada cuenta), guardadas en el móvil
interface RepositorioPreferencias {

    // Tema elegido. Emite un valor nuevo cada vez que cambia
    val tema: Flow<PreferenciaTema>

    // Guarda el tema elegido en Ajustes
    suspend fun guardarTema(tema: PreferenciaTema)

    // Si un tipo de aviso está activado. Emite un valor nuevo cada vez que cambia.
    // Si el usuario nunca lo ha tocado, está activado
    fun avisoActivado(tipo: TipoAviso): Flow<Boolean>

    // Guarda lo que el usuario elige en el interruptor de Ajustes
    suspend fun guardarAvisoActivado(tipo: TipoAviso, activado: Boolean)

    // Función común para los workers (F6-08, F6-09 y F6-10): lee el valor una sola vez
    // y responde true o false, en vez de quedarse escuchando cambios
    suspend fun estaAvisoActivado(tipo: TipoAviso): Boolean = avisoActivado(tipo).first()
}