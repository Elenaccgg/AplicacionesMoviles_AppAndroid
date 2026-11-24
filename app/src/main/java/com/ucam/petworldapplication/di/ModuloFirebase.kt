package com.ucam.petworldapplication.di

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ModuloFirebase {

    // Gestiona las cuentas: registro, inicio y cierre de sesion
    @Provides
    @Singleton
    fun proporcionarFirebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()

    // Acceso a la base de datos en la nube
    @Provides
    @Singleton
    fun proporcionarFirebaseFirestore(): FirebaseFirestore = FirebaseFirestore.getInstance()
}