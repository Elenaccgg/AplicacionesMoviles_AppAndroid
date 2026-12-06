package com.ucam.petworldapplication.datos.local

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Gestiona los archivos de fotos de la app (cámara y galería).
 * No sabe de usuarios ni de pantallas: se reutiliza en el perfil (F5-10) y en las fotos del hogar (F5-04).
 */
@Singleton
class AlmacenFotos @Inject constructor(
    @ApplicationContext private val contexto: Context
) {

    /**
     * Crea un archivo vacío en la caché y devuelve su Uri para que la app de cámara guarde ahí la foto.
     * Antes borra las fotos temporales anteriores, para no acumular archivos.
     */
    fun crearUriParaCamara(): Uri {
        val carpeta = File(contexto.cacheDir, CARPETA_TEMPORAL)
        carpeta.deleteRecursively()
        carpeta.mkdirs()

        val archivo = File(carpeta, "foto_${System.currentTimeMillis()}.jpg")
        return FileProvider.getUriForFile(contexto, "${contexto.packageName}.fileprovider", archivo)
    }

    /**
     * Copia la foto del Uri a la carpeta privada de la app.
     * Devuelve la ruta del archivo copiado, o null si no se ha podido copiar.
     */
    suspend fun copiarAlAlmacenamientoInterno(uri: Uri): String? = withContext(Dispatchers.IO) {
        val carpeta = File(contexto.filesDir, CARPETA_FOTOS).apply { mkdirs() }
        val destino = File(carpeta, "foto_${UUID.randomUUID()}.jpg")

        try {
            contexto.contentResolver.openInputStream(uri)?.use { entrada ->
                destino.outputStream().use { salida -> entrada.copyTo(salida) }
            } ?: return@withContext null
            destino.absolutePath
        } catch (e: IOException) {
            destino.delete()
            null
        } catch (e: SecurityException) {
            destino.delete()
            null
        }
    }

    /** Borra una foto guardada*/
    suspend fun borrar(ruta: String) = withContext(Dispatchers.IO) {
        File(ruta).delete()
    }

    private companion object {
        const val CARPETA_TEMPORAL = "fotos_temporales" // Debe coincidir con el path de file_paths.xml
        const val CARPETA_FOTOS = "fotos"
    }
}