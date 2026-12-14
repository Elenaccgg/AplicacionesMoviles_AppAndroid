package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import kotlinx.coroutines.flow.first
import java.io.IOException
import javax.inject.Inject

/**
 * Guarda los estados conocidos de las solicitudes en DataStore (F6-09).
 *
 * Se usa DataStore y no Room porque solo es una lista corta de parejas id-estado.
 * Se guardan como un conjunto de textos "idSolicitud:ESTADO" (los id de Firestore no
 * llevan dos puntos) en una clave por cuenta, igual que la foto de perfil.
 */
class RepositorioEstadosSolicitudesDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>, // El mismo de ModuloPreferencias
    private val repositorioAcceso: RepositorioAcceso
) : RepositorioEstadosSolicitudes {

    override suspend fun obtenerEstadosConocidos(): Map<String, EstadoSolicitud>? {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return null
        val textos = try {
            dataStore.data.first()[claveEstados(idUsuario)]
        } catch (e: IOException) {
            Log.w(ETIQUETA_LOG, "No se pudieron leer los estados guardados", e)
            null
        } ?: return null

        // "abc123:ACEPTADA" -> ("abc123", ACEPTADA). Si un texto no se entiende, se salta
        return textos.mapNotNull { texto ->
            val id = texto.substringBefore(SEPARADOR)
            val estado = EstadoSolicitud.entries.firstOrNull { it.name == texto.substringAfter(SEPARADOR) }
            if (id.isEmpty() || estado == null) null else id to estado
        }.toMap()
    }

    override suspend fun guardarEstados(estados: Map<String, EstadoSolicitud>) {
        val idUsuario = repositorioAcceso.idUsuarioActual.first() ?: return
        try {
            dataStore.edit { preferencias ->
                preferencias[claveEstados(idUsuario)] =
                    estados.map { (id, estado) -> "$id$SEPARADOR${estado.name}" }.toSet()
            }
        } catch (e: IOException) {
            Log.w(ETIQUETA_LOG, "No se pudieron guardar los estados", e)
        }
    }

    // Una clave por cuenta, para que dos usuarios del mismo móvil no se mezclen
    private fun claveEstados(idUsuario: String) =
        stringSetPreferencesKey("estados_solicitudes_$idUsuario")

    private companion object {
        const val SEPARADOR = ":"
        const val ETIQUETA_LOG = "RepositorioEstadosSolicitudes"
    }
}