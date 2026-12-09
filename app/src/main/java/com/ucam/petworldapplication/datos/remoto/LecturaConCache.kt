package com.ucam.petworldapplication.datos.remoto

import android.util.Log
import kotlinx.coroutines.CancellationException

/**
 * Lectura de datos con Firestore como origen y Room como copia de seguridad.
 * La comparten los repositorios que guardan una caché en Room
 * (RepositorioAnimalesFirestore y RepositorioProductosFirestore).
 *
 * Las funciones son genéricas (<T>): sirven para cualquier tipo de dato
 * (una lista de productos, un animal...). Cada repositorio pasa su etiqueta
 * para que sus mensajes del Logcat se sigan distinguiendo.
 */

// Lee de Firestore y usa Room como copia de seguridad.
// - Si Firestore responde: guarda lo descargado en Room y lo devuelve.
// - Si Firestore falla: devuelve lo guardado en Room.
// - Si tampoco hay nada guardado: devuelve el error de Firestore.
// leerDeRoom devuelve null cuando no hay nada guardado
suspend fun <T : Any> leerConCache(
    etiquetaLog: String,
    leerDeFirestore: suspend () -> T,
    guardarEnRoom: suspend (T) -> Unit,
    leerDeRoom: suspend () -> T?
): Result<T> {
    val deFirestore = leer(etiquetaLog, leerDeFirestore)

    val descargado = deFirestore.getOrNull()
    if (descargado != null) {
        usarRoom(etiquetaLog, "guardar la caché") { guardarEnRoom(descargado) }
        return deFirestore
    }

    // Si el servidor dice que el elemento no existe, no se enseña una copia antigua
    if (deFirestore.exceptionOrNull() is NoSuchElementException) {
        return deFirestore
    }

    val guardado = usarRoom(etiquetaLog, "leer la caché") { leerDeRoom() }
    return if (guardado != null) {
        Log.i(etiquetaLog, "Firestore no responde: se usan los datos guardados en Room")
        Result.success(guardado)
    } else {
        deFirestore
    }
}

// Ejecuta una lectura y mete su resultado en un Result:
// success con los datos si va bien, o failure con el error si algo falla
suspend fun <T> leer(etiquetaLog: String, lectura: suspend () -> T): Result<T> =
    try {
        Result.success(lectura())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(etiquetaLog, "No se pudieron leer los datos", e)
        Result.failure(e)
    }

// Si Room falla, se apunta en el Logcat y se sigue como si no hubiera caché,
// para que un problema del móvil no rompa la pantalla.
// También la usa RepositorioBorradoresRoom (F5-03)
suspend fun <T> usarRoom(
    etiquetaLog: String,
    accion: String,
    operacion: suspend () -> T
): T? =
    try {
        operacion()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Log.w(etiquetaLog, "No se pudo $accion", e)
        null
    }