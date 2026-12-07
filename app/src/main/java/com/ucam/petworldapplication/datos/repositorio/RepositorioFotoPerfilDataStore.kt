package com.ucam.petworldapplication.datos.repositorio

import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.ucam.petworldapplication.datos.local.AlmacenFotos
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import java.io.File
import java.io.IOException
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class) // flatMapLatest todavía se marca como experimental
class RepositorioFotoPerfilDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>, // El mismo de ModuloPreferencias
    private val almacenFotos: AlmacenFotos,
    private val repositorioAcceso: RepositorioAcceso
) : RepositorioFotoPerfil {

    override val rutaFoto: Flow<String?> = repositorioAcceso.idUsuarioActual
        // Cada vez que cambia el usuario, se deja de leer su clave y se lee la del nuevo
        .flatMapLatest { idUsuario ->
            if (idUsuario == null) {
                flowOf(null) // Sin sesión no hay foto
            } else {
                dataStore.data
                    // Si el archivo no se puede leer, se actúa como si no hubiera foto
                    .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
                    .map { preferencias -> preferencias[claveFoto(idUsuario)] }
            }
        }
        // Si la ruta apunta a un archivo que ya no existe, se trata como "sin foto"
        .map { ruta -> ruta?.takeIf { File(it).exists() } }
        .flowOn(Dispatchers.IO) // Comprobar si existe el archivo es acceso a disco
        .distinctUntilChanged()

    override suspend fun cambiarFoto(uri: Uri): Boolean {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return false

        // 1. Copiar la foto a la carpeta privada de la app
        val rutaNueva = almacenFotos.copiarAlAlmacenamientoInterno(uri) ?: return false

        // 2. Guardar la ruta nueva y apuntar cuál era la antigua
        var rutaAntigua: String? = null
        try {
            dataStore.edit { preferencias ->
                rutaAntigua = preferencias[claveFoto(idUsuario)]
                preferencias[claveFoto(idUsuario)] = rutaNueva
            }
        } catch (e: IOException) {
            almacenFotos.borrar(rutaNueva) // No se pudo guardar: se borra la copia para no dejar basura
            return false
        }

        // 3. Borrar la foto antigua, que ya no se usa
        rutaAntigua?.let { almacenFotos.borrar(it) }
        return true
    }

    override suspend fun quitarFoto(): Boolean {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return false

        // 1. Borrar la ruta guardada y apuntar cuál era
        var rutaAntigua: String? = null
        try {
            dataStore.edit { preferencias ->
                rutaAntigua = preferencias[claveFoto(idUsuario)]
                preferencias.remove(claveFoto(idUsuario))
            }
        } catch (e: IOException) {
            return false
        }

        // 2. Borrar el archivo, que ya no se usa
        rutaAntigua?.let { almacenFotos.borrar(it) }
        return true
    }

    override fun crearUriParaCamara(): Uri = almacenFotos.crearUriParaCamara()

    // Una clave por cuenta, para que dos usuarios del mismo móvil no compartan foto
    private fun claveFoto(idUsuario: String) = stringPreferencesKey("foto_perfil_$idUsuario")
}