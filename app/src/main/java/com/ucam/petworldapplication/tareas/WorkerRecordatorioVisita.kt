package com.ucam.petworldapplication.tareas

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ucam.petworldapplication.MainActivity
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.notificaciones.NotificadorPetWorld
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.TipoAviso
import com.ucam.petworldapplication.datos.repositorio.RepositorioVisitas
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException

/**
 * Worker de WorkManager que dispara un recordatorio local para la visita (F6-10).
 * Inyecta dependencias mediante HiltWorker.
 */
@HiltWorker
class WorkerRecordatorioVisita @AssistedInject constructor(
    @Assisted private val contexto: Context,
    @Assisted workerParams: WorkerParameters,
    private val repositorioVisitas: RepositorioVisitas,
    private val repositorioPreferencias: RepositorioPreferencias
) : CoroutineWorker(contexto, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // F6-11: si el usuario ha desactivado los recordatorios de visita en Ajustes, no se avisa
            if (!repositorioPreferencias.estaAvisoActivado(TipoAviso.VISITAS)) {
                return Result.success()
            }

            val idVisita = inputData.getString(EXTRA_ID_VISITA) ?: return Result.success()

            // Comprobación de seguridad: si la visita se anuló o pasó en el servidor, se descarta el aviso
            val resultadoVisita = repositorioVisitas.obtenerVisita(idVisita)
            val visita = resultadoVisita.getOrNull()
            if (visita != null && (visita.estado == EstadoVisita.CANCELADA || visita.esPasada)) {
                return Result.success()
            }

            val nombreAnimal = inputData.getString(EXTRA_NOMBRE_ANIMAL)
                ?: contexto.getString(R.string.notificacion_solicitud_animal_generico)
            val fechaVisita = inputData.getString(EXTRA_FECHA_VISITA).orEmpty()
            val horaVisita = inputData.getString(EXTRA_HORA_VISITA).orEmpty()

            NotificadorPetWorld.mostrarNotificacion(
                contexto = contexto,
                idNotificacion = idVisita.hashCode(),
                canalId = NotificadorPetWorld.CANAL_VISITAS,
                titulo = contexto.getString(R.string.notificacion_visita_titulo),
                mensaje = contexto.getString(
                    R.string.notificacion_visita_mensaje,
                    nombreAnimal,
                    fechaVisita,
                    horaVisita
                ),
                intentDestino = MainActivity.intentMisVisitas(contexto)
            )

            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "Error enviando recordatorio de visita", e)
            Result.failure()
        }
    }

    companion object {
        const val ETIQUETA_LOG = "WorkerRecordatorioVisita"
        const val EXTRA_ID_VISITA = "extra_id_visita"
        const val EXTRA_NOMBRE_ANIMAL = "extra_nombre_animal"
        const val EXTRA_FECHA_VISITA = "extra_fecha_visita"
        const val EXTRA_HORA_VISITA = "extra_hora_visita"
    }
}
