package com.ucam.petworldapplication.tareas

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.notificaciones.NotificadorPetWorld
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

/**
 * Worker de prueba anotado con @HiltWorker para verificar el funcionamiento de WorkManager y las notificaciones locales (F6-01).
 */
@HiltWorker
class WorkerPruebaNotificacion @AssistedInject constructor(
    @Assisted private val contexto: Context,
    @Assisted workerParams: WorkerParameters
) : CoroutineWorker(contexto, workerParams) {

    override suspend fun doWork(): Result {
        NotificadorPetWorld.mostrarNotificacion(
            contexto = contexto,
            idNotificacion = ID_NOTIFICACION_PRUEBA,
            canalId = NotificadorPetWorld.CANAL_STOCK,
            titulo = contexto.getString(R.string.notificacion_prueba_titulo),
            mensaje = contexto.getString(R.string.notificacion_prueba_mensaje)
        )
        return Result.success()
    }

    companion object {
        const val ID_NOTIFICACION_PRUEBA = 999
        const val ETIQUETA_WORKER_PRUEBA = "worker_prueba_notificacion"
    }
}
