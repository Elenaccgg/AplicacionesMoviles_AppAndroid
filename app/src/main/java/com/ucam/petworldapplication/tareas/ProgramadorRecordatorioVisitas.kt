package com.ucam.petworldapplication.tareas

import android.content.Context
import androidx.work.Constraints
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.google.firebase.Timestamp
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.DateFormat
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Programa y cancela los recordatorios de visitas a protectoras mediante WorkManager (F6-10).
 */
@Singleton
class ProgramadorRecordatorioVisitas @Inject constructor(
    @param:ApplicationContext private val contexto: Context
) {

    private val workManager: WorkManager
        get() = WorkManager.getInstance(contexto)

    private val conRed = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    /**
     * Programa un recordatorio único para el día antes de la visita (F6-10).
     * Si la fecha y hora modificada cambia, sustituye al recordatorio anterior.
     */
    fun programarRecordatorio(idVisita: String, nombreAnimal: String, fechaHora: Timestamp) {
        val horaFormateada = DateFormat.getTimeInstance(DateFormat.SHORT).format(fechaHora.toDate())

        val datosEntrada: Data = workDataOf(
            WorkerRecordatorioVisita.EXTRA_ID_VISITA to idVisita,
            WorkerRecordatorioVisita.EXTRA_NOMBRE_ANIMAL to nombreAnimal,
            WorkerRecordatorioVisita.EXTRA_HORA_VISITA to horaFormateada
        )

        // Calcular retardo hasta 24 horas antes de la visita
        val millisVisita = fechaHora.toDate().time
        val millisRecordatorio = millisVisita - MILIS_24_HORAS
        val retardoActualMs = millisRecordatorio - System.currentTimeMillis()

        // Si faltan menos de 24 horas para la cita pero la cita es futura, se programa con retardo mínimo
        val retardoFinalMs = if (retardoActualMs > 0) {
            retardoActualMs
        } else if (millisVisita > System.currentTimeMillis()) {
            5_000L // 5 segundos para pruebas / citas inmediatas
        } else {
            return // Cita pasada: no se programa
        }

        val peticion = OneTimeWorkRequestBuilder<WorkerRecordatorioVisita>()
            .setInputData(datosEntrada)
            .setInitialDelay(retardoFinalMs, TimeUnit.MILLISECONDS)
            .setConstraints(conRed)
            .build()

        workManager.enqueueUniqueWork(
            nombreUnicoVisita(idVisita),
            ExistingWorkPolicy.REPLACE,
            peticion
        )
    }

    /**
     * Cancela el recordatorio programado para la visita especificada (F6-10).
     */
    fun cancelarRecordatorio(idVisita: String) {
        workManager.cancelUniqueWork(nombreUnicoVisita(idVisita))
    }

    private fun nombreUnicoVisita(idVisita: String): String = "recordatorio_visita_$idVisita"

    private companion object {
        const val MILIS_24_HORAS = 24L * 60 * 60 * 1000
    }
}
