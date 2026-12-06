package com.ucam.petworldapplication.datos.repositorio

import android.net.Uri
import kotlinx.coroutines.flow.Flow

// Foto de perfil del usuario con sesión iniciada. Cada cuenta tiene la suya
interface RepositorioFotoPerfil {

    // Ruta de la foto de perfil, o null si no tiene.
    // Emite un valor nuevo al cambiar la foto o al cambiar de cuenta
    val rutaFoto: Flow<String?>

    // Copia la foto (de la cámara o de la galería) a la app y la pone como foto de perfil.
    // Devuelve true si se ha guardado y false si algo ha fallado
    suspend fun cambiarFoto(uri: Uri): Boolean

    // Crea el Uri donde la app de cámara guardará la foto antes de abrirla
    fun crearUriParaCamara(): Uri

    // Quita la foto de perfil (borra la ruta guardada y el archivo).
    // Devuelve true si se ha quitado y false si algo ha fallado
    suspend fun quitarFoto(): Boolean
}