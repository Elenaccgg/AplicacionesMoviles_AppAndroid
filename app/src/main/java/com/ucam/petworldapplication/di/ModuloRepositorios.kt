package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferenciasDataStore
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAccesoFirebase
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dice a Hilt qué implementación entregar cuando alguien pide un repositorio.
 * Cada repositorio tiene su propio @Binds en este módulo.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepositorios {
    // Cuando se pida un RepositorioAcceso, Hilt entrega un RepositorioAccesoFirebase
    @Binds
    @Singleton
    abstract fun vincularRepositorioAcceso(
        implementacion: RepositorioAccesoFirebase
    ): RepositorioAcceso

    // Cuando se pida un RepositorioAnimales, Hilt entrega el falso.
    // Para pasar a datos reales (F3-03), solo hay que cambiar el tipo del parámetro
    // a RepositorioAnimalesFirestore. Ninguna pantalla ni ViewModel cambia.
    @Binds
    @Singleton
    abstract fun vincularRepositorioAnimales(
        implementacion: RepositorioAnimalesFalso
    ): RepositorioAnimales

    // Cuando se pida un RepositorioPreferencias, Hilt entrega el que usa DataStore
    @Binds
    @Singleton
    abstract fun vincularRepositorioPreferencias(
        implementacion: RepositorioPreferenciasDataStore
    ): RepositorioPreferencias
}