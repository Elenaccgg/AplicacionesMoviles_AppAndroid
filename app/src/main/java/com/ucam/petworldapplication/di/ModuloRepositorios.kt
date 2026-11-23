package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.acceso.RepositorioAcceso
import com.ucam.petworldapplication.datos.acceso.RepositorioAccesoFirebase
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRepositorios {

    // Cuando se pida un RepositorioAcceso, Hilt entrega un RepositorioAccesoFirebase
    @Binds
    @Singleton
    abstract fun vincularRepositorioAcceso(
        implementacion: RepositorioAccesoFirebase
    ): RepositorioAcceso
}