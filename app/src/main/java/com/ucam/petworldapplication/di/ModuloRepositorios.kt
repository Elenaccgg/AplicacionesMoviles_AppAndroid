package com.ucam.petworldapplication.di

import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferenciasDataStore
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAccesoFirebase
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimalesFirestore
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStockRoom
import com.ucam.petworldapplication.datos.repositorio.RepositorioBorradores
import com.ucam.petworldapplication.datos.repositorio.RepositorioBorradoresRoom
import com.ucam.petworldapplication.datos.repositorio.RepositorioEstadosSolicitudes
import com.ucam.petworldapplication.datos.repositorio.RepositorioEstadosSolicitudesDataStore
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotoPerfil
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotoPerfilDataStore
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotosHogar
import com.ucam.petworldapplication.datos.repositorio.RepositorioFotosHogarRoom
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductosFirestore
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudesFirestore
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitasFirestore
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

    // Cuando se pida un RepositorioAnimales, Hilt entrega el que lee de Firestore.
    // El falso (RepositorioAnimalesFalso) se conserva para pruebas y previews.
    @Binds
    @Singleton
    abstract fun vincularRepositorioAnimales(
        implementacion: RepositorioAnimalesFirestore
    ): RepositorioAnimales

    // Cuando se pida un RepositorioSolicitudes, Hilt entrega el que guarda en Firestore
    @Binds
    @Singleton
    abstract fun vincularRepositorioSolicitudes(
        implementacion: RepositorioSolicitudesFirestore
    ): RepositorioSolicitudes

    // Cuando se pida un RepositorioEstadosSolicitudes, Hilt entrega el que usa DataStore (F6-09)
    @Binds
    @Singleton
    abstract fun vincularRepositorioEstadosSolicitudes(
        implementacion: RepositorioEstadosSolicitudesDataStore
    ): RepositorioEstadosSolicitudes

    // Cuando se pida un RepositorioVisitas, Hilt entrega el que guarda en Firestore
    @Binds
    @Singleton
    abstract fun vincularRepositorioVisitas(
        implementacion: RepositorioVisitasFirestore
    ): RepositorioVisitas

    // Cuando se pida un RepositorioPreferencias, Hilt entrega el que usa DataStore
    @Binds
    @Singleton
    abstract fun vincularRepositorioPreferencias(
        implementacion: RepositorioPreferenciasDataStore
    ): RepositorioPreferencias

    // Cuando se pida un RepositorioFotoPerfil, Hilt entrega el que guarda la ruta en DataStore
    @Binds
    @Singleton
    abstract fun vincularRepositorioFotoPerfil(
        implementacion: RepositorioFotoPerfilDataStore
    ): RepositorioFotoPerfil

    // Cuando se pida un RepositorioProductos, Hilt entrega el que lee de Firestore.
    // El falso (RepositorioProductosFalso) se conserva para pruebas y previews.
    @Binds
    @Singleton
    abstract fun vincularRepositorioProductos(
        implementacion: RepositorioProductosFirestore
    ): RepositorioProductos

    // Cuando se pida un RepositorioBorradores, Hilt entrega el que guarda en Room
    @Binds
    @Singleton
    abstract fun vincularRepositorioBorradores(
        implementacion: RepositorioBorradoresRoom
    ): RepositorioBorradores

    // Cuando se pida un RepositorioFotosHogar, Hilt entrega el que guarda en el móvil (F5-04)
    @Binds
    @Singleton
    abstract fun vincularRepositorioFotosHogar(
        implementacion: RepositorioFotosHogarRoom
    ): RepositorioFotosHogar

    // Cuando se pida un RepositorioAvisosStock, Hilt entrega el que guarda en Room (F6-08)
    @Binds
    @Singleton
    abstract fun vincularRepositorioAvisosStock(
        implementacion: RepositorioAvisosStockRoom
    ): RepositorioAvisosStock
}
