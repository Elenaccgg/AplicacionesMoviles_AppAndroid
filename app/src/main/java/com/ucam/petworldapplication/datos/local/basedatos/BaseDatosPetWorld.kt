package com.ucam.petworldapplication.datos.local.basedatos

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.ucam.petworldapplication.datos.local.dao.DaoCacheAnimal
import com.ucam.petworldapplication.datos.local.entidades.EntidadCacheAnimal

/**
 * Base de datos local del móvil (Room). Hay una sola para toda la app.
 *
 * Tablas:
 * - cache_animales (EntidadCacheAnimal): copia del catálogo de adopción
 *
 * Cada vez que se añade o cambia una tabla hay que subir la versión.
 * Mientras estemos en desarrollo, al subirla se borra la base de datos y se crea
 * de nuevo (ver ModuloBaseDatos), así que no hacen falta migraciones.
 */
@Database(
    entities = [EntidadCacheAnimal::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Conversores::class)
abstract class BaseDatosPetWorld : RoomDatabase() {

    abstract fun daoCacheAnimal(): DaoCacheAnimal

    companion object {
        // Nombre del archivo de la base de datos dentro del móvil
        const val NOMBRE = "petworld.db"
    }
}