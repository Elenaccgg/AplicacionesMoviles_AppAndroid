package com.ucam.petworldapplication.tareas

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import dagger.hilt.android.qualifiers.ApplicationContext
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Programa y cancela la comprobación de cambios de estado de las solicitudes (F6-09).
 * Lo usa SesionViewModel: programa al haber sesión y cancela al cerrarla.
 */
@Singleton
class ProgramadorAvisosSolicitudes @Inject constructor(
    @ApplicationContext private val contexto: Context
) {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(contexto)

    // Sin conexión no se puede leer Firestore: WorkManager espera a que haya red
    private val conRed = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun programar() {
        // Cada 15 minutos, el mínimo que permite WorkManager. La hora no es exacta:
        // Android puede retrasarla para ahorrar batería.
        // KEEP: si ya estaba programada, se deja como está y no se reinicia el contador
        val periodica = PeriodicWorkRequestBuilder<WorkerAvisosSolicitudes>(
            INTERVALO_MINUTOS, TimeUnit.MINUTES
        ).setConstraints(conRed).build()
        workManager.enqueueUniquePeriodicWork(
            NOMBRE_PERIODICA, ExistingPeriodicWorkPolicy.KEEP, periodica
        )

        // Además, una comprobación al abrir la app, para no esperar al siguiente turno
        val ahora = OneTimeWorkRequestBuilder<WorkerAvisosSolicitudes>()
            .setConstraints(conRed)
            .build()
        workManager.enqueueUniqueWork(NOMBRE_AL_ABRIR, ExistingWorkPolicy.REPLACE, ahora)
    }

    // Al cerrar sesión: así no se comprueban (ni se avisan) solicitudes de nadie
    fun cancelar() {
        workManager.cancelUniqueWork(NOMBRE_PERIODICA)
        workManager.cancelUniqueWork(NOMBRE_AL_ABRIR)
    }

    private companion object {
        const val INTERVALO_MINUTOS = 15L
        const val NOMBRE_PERIODICA = "avisos_solicitudes"
        const val NOMBRE_AL_ABRIR = "avisos_solicitudes_al_abrir"
    }
}