package com.ucam.petworldapplication

import android.app.Application
import androidx.hilt.work.HiltWorkerFactory
import androidx.work.Configuration
import com.ucam.petworldapplication.datos.notificaciones.NotificadorPetWorld
import dagger.hilt.android.HiltAndroidApp
import javax.inject.Inject

/**
 * Punto de entrada de la aplicación anotado con @HiltAndroidApp.
 * Implementa Configuration.Provider para integrar HiltWorkerFactory con WorkManager (F6-01).
 */
@HiltAndroidApp
class PetWorldApp : Application(), Configuration.Provider {

    @Inject
    lateinit var workerFactory: HiltWorkerFactory

    override val workManagerConfiguration: Configuration
        get() = Configuration.Builder()
            .setWorkerFactory(workerFactory)
            .build()

    override fun onCreate() {
        super.onCreate()
        // Crear los tres canales de notificación locales al arrancar la app
        NotificadorPetWorld.crearCanalesNotificacion(this)
    }
}
