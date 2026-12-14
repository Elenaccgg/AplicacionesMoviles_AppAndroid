package com.ucam.petworldapplication.di

import android.content.Context
import androidx.room.Room
import com.ucam.petworldapplication.datos.local.basedatos.BaseDatosPetWorld
import com.ucam.petworldapplication.datos.local.dao.DaoAvisoStock
import com.ucam.petworldapplication.datos.local.dao.DaoBorradorSolicitud
import com.ucam.petworldapplication.datos.local.dao.DaoCacheAnimal
import com.ucam.petworldapplication.datos.local.dao.DaoCacheProducto
import com.ucam.petworldapplication.datos.local.dao.DaoFotosSolicitud
import com.ucam.petworldapplication.datos.local.dao.DaoProductoFavorito
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dice a Hilt cómo crear la base de datos local y cómo entregar sus DAO.
 */
@Module
@InstallIn(SingletonComponent::class)
object ModuloBaseDatos {

    // Una sola base de datos para toda la app: abrirla es costoso
    @Provides
    @Singleton
    fun proporcionarBaseDatos(@ApplicationContext contexto: Context): BaseDatosPetWorld =
        Room.databaseBuilder(contexto, BaseDatosPetWorld::class.java, BaseDatosPetWorld.NOMBRE)
            // En desarrollo: si cambia la versión, se borra y se crea de nuevo.
            // Solo se pierde la caché, que se vuelve a descargar de Firestore
            .fallbackToDestructiveMigration(dropAllTables = true)
            .build()

    // Cada DAO se pide a la base de datos
    @Provides
    fun proporcionarDaoCacheAnimal(baseDatos: BaseDatosPetWorld): DaoCacheAnimal =
        baseDatos.daoCacheAnimal()

    @Provides
    fun proporcionarDaoCacheProducto(baseDatos: BaseDatosPetWorld): DaoCacheProducto =
        baseDatos.daoCacheProducto()

    @Provides
    fun proporcionarDaoBorradorSolicitud(baseDatos: BaseDatosPetWorld): DaoBorradorSolicitud =
        baseDatos.daoBorradorSolicitud()

    @Provides
    fun proporcionarDaoFotosSolicitud(baseDatos: BaseDatosPetWorld): DaoFotosSolicitud =
        baseDatos.daoFotosSolicitud()

    @Provides
    fun proporcionarDaoAvisoStock(baseDatos: BaseDatosPetWorld): DaoAvisoStock =
        baseDatos.daoAvisoStock()

    @Provides
    fun proporcionarDaoProductoFavorito(baseDatos: BaseDatosPetWorld): DaoProductoFavorito =
        baseDatos.daoProductoFavorito()
}
