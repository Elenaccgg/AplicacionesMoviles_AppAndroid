package com.ucam.petworldapplication.tareas

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Encapsula la programación y cancelación del trabajo periódico de comprobación de stock (F6-08).
 */
@Singleton
class ProgramadorAvisoStock @Inject constructor(
    @param:ApplicationContext private val contexto: Context
) {

    /** Encola el trabajo periódico de 15 minutos con restricción de red conectada. */
    fun programarComprobacionPeriodica() {
        val restricciones = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()

        val peticionTrabajo = PeriodicWorkRequestBuilder<WorkerComprobadorStock>(
            15, TimeUnit.MINUTES
        )
            .setConstraints(restricciones)
            .build()

        WorkManager.getInstance(contexto).enqueueUniquePeriodicWork(
            WorkerComprobadorStock.NOMBRE_TRABAJO_PERIODICO,
            ExistingPeriodicWorkPolicy.KEEP,
            peticionTrabajo
        )
    }

    /** Cancela la tarea periódica de comprobación de stock. */
    fun cancelarComprobacionPeriodica() {
        WorkManager.getInstance(contexto).cancelUniqueWork(
            WorkerComprobadorStock.NOMBRE_TRABAJO_PERIODICO
        )
    }
}
