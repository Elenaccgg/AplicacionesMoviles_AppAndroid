package com.ucam.petworldapplication.datos.local

import android.util.Log
import kotlinx.coroutines.CancellationException

/**
 * Ejecuta una operación de Room sin que un fallo rompa la pantalla.
 * Si Room falla, lo apunta en el Logcat con la etiqueta de quien la llama
 * y devuelve null, para seguir como si no hubiera datos guardados.
 *
 * La usan los repositorios que guardan datos en el móvil: la lectura con caché
 * (LecturaConCache) y los borradores de solicitud (RepositorioBorradoresRoom).
 */
suspend fun <T> usarRoom(
    etiquetaLog: String,
    accion: String,
    operacion: suspend () -> T
): T? =
    try {
        operacion()
    } catch (e: CancellationException) {
        // Si la corrutina se cancela (por ejemplo, al salir de la pantalla),
        // hay que dejar que la cancelación siga su curso
        throw e
    } catch (e: Exception) {
        Log.w(etiquetaLog, "No se pudo $accion", e)
        null
    }