package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.ubicacion.ProveedorUbicacion
import com.ucam.petworldapplication.datos.ubicacion.ProveedorUbicacionFused
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloUbicacion {

    @Binds
    @Singleton
    abstract fun vincularProveedorUbicacion(
        implementacion: ProveedorUbicacionFused
    ): ProveedorUbicacion
}
