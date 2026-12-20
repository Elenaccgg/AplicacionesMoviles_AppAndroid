package com.ucam.petworldapplication.datos.preferencias

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class RepositorioPreferenciasDataStore @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : RepositorioPreferencias {

    override val tema: Flow<PreferenciaTema> = dataStore.data
        // Si el archivo no se puede leer, se usan los valores por defecto
        // en vez de cerrar la app
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        .map { preferencias ->
            // Se guarda el nombre del tema ("OSCURO"...). Si no hay nada guardado
            // o el valor no es válido, se usa SISTEMA
            val guardado = preferencias[CLAVE_TEMA]
            PreferenciaTema.entries.firstOrNull { it.name == guardado }
                ?: PreferenciaTema.SISTEMA
        }
        // Solo avisa si el tema cambia de verdad
        .distinctUntilChanged()

    override suspend fun guardarTema(tema: PreferenciaTema) {
        dataStore.edit { preferencias ->
            preferencias[CLAVE_TEMA] = tema.name
        }
    }

    override fun avisoActivado(tipo: TipoAviso): Flow<Boolean> = dataStore.data
        // Igual que con el tema: si el archivo falla, se usan los valores por defecto
        .catch { e -> if (e is IOException) emit(emptyPreferences()) else throw e }
        // Si no hay nada guardado, el aviso está activado
        .map { preferencias -> preferencias[claveAviso(tipo)] ?: true }
        .distinctUntilChanged()

    override suspend fun guardarAvisoActivado(tipo: TipoAviso, activado: Boolean) {
        dataStore.edit { preferencias ->
            preferencias[claveAviso(tipo)] = activado
        }
    }

    // Clave de tipo true/false para cada aviso ("aviso_stock", "aviso_solicitudes"...)
    private fun claveAviso(tipo: TipoAviso) = booleanPreferencesKey(tipo.clave)

    private companion object {
        // Nombre con el que se apunta el tema en el archivo de DataStore
        val CLAVE_TEMA = stringPreferencesKey("tema")
    }
}