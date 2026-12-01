package com.ucam.petworldapplication.datos.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.ucam.petworldapplication.datos.local.entidades.EntidadCacheAnimal

/**
 * Consultas sobre la tabla cache_animales.
 *
 * Room genera el código de estas funciones al compilar. Todas son suspend:
 * Room no deja usar la base de datos en el hilo de la pantalla, para no congelarla.
 * Los Boolean se guardan como 1 (true) y 0 (false), por eso las consultas usan = 1.
 */
@Dao
interface DaoCacheAnimal {

    // ---------- Guardar ----------

    // Inserta los animales. Si ya hay uno con el mismo id, lo sustituye por el nuevo
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(animales: List<EntidadCacheAnimal>)

    @Query("DELETE FROM cache_animales WHERE idProtectora = :idProtectora")
    suspend fun borrarDeProtectora(idProtectora: String)

    @Query("UPDATE cache_animales SET destacado = 0 WHERE destacado = 1")
    suspend fun quitarDestacados()

    // ---------- Reemplazar ----------

    // Deja en la caché exactamente los animales recién descargados de esa protectora.
    // Así desaparecen los que ya no están disponibles (por ejemplo, adoptados)
    @Transaction
    suspend fun reemplazarDeProtectora(idProtectora: String, animales: List<EntidadCacheAnimal>) {
        borrarDeProtectora(idProtectora)
        guardar(animales)
    }

    // Deja como destacados exactamente los recién descargados. Los que dejan de serlo
    // no se borran porque siguen siendo animales de su protectora
    @Transaction
    suspend fun reemplazarDestacados(animales: List<EntidadCacheAnimal>) {
        quitarDestacados()
        guardar(animales)
    }

    // ---------- Consultar ----------
    // Ordenadas por id, igual que las devuelve Firestore, para que el catálogo
    // se vea en el mismo orden con y sin conexión
    @Query(
        "SELECT * FROM cache_animales " +
                "WHERE idProtectora = :idProtectora AND disponible = 1 ORDER BY id"
    )
    suspend fun obtenerDeProtectora(idProtectora: String): List<EntidadCacheAnimal>

    // Devuelve null si ese animal no está guardado
    @Query("SELECT * FROM cache_animales WHERE id = :idAnimal")
    suspend fun obtenerPorId(idAnimal: String): EntidadCacheAnimal?

    @Query("SELECT * FROM cache_animales WHERE destacado = 1 AND disponible = 1 ORDER BY id")
    suspend fun obtenerDestacados(): List<EntidadCacheAnimal>
}