package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFalso
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Dice a Hilt qué implementación entregar cuando alguien pide un repositorio.
 *
 * Para pasar a datos reales (cuando estén cargados en Firestore, F3-03), solo hay que
 * cambiar el tipo del parámetro de RepositorioAnimalesFalso a RepositorioAnimalesFirestore.
 * Ninguna pantalla ni ViewModel cambia, porque solo conocen la interfaz.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepositorios
{
    @Binds
    @Singleton
    abstract fun vincularRepositorioAnimales(implementacion: RepositorioAnimalesFalso): RepositorioAnimales
}