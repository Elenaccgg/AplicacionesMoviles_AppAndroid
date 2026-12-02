package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.repositorio.RecomendadorAnimales
import com.ucam.petworldapplication.datos.repositorio.RecomendadorDestacados
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class ModuloRecomendaciones {

    @Binds
    @Singleton
    abstract fun vincularRecomendadorAnimales(
        implementacion: RecomendadorDestacados
    ): RecomendadorAnimales
}
