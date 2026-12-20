package com.ucam.petworldapplication.tareas

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.notificaciones.NotificadorPetWorld
import com.ucam.petworldapplication.datos.repositorio.RepositorioAvisosStock
import com.ucam.petworldapplication.datos.repositorio.RepositorioProductos
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.CancellationException
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.TipoAviso

/**
 * Worker periódico de WorkManager que comprueba la reposición de stock de productos suscritos (F6-08).
 * Inyecta dependencias mediante HiltWorker.
 */
@HiltWorker
class WorkerComprobadorStock @AssistedInject constructor(
    @Assisted private val contexto: Context,
    @Assisted workerParams: WorkerParameters,
    private val repositorioAvisosStock: RepositorioAvisosStock,
    private val repositorioProductos: RepositorioProductos,
    private val programadorAvisoStock: ProgramadorAvisoStock,
    private val repositorioPreferencias: RepositorioPreferencias
) : CoroutineWorker(contexto, workerParams) {

    override suspend fun doWork(): Result {
        return try {
            // F6-11: si el usuario ha desactivado los avisos de stock en Ajustes, no se comprueba nada.
            // Las suscripciones se conservan: si los vuelve a activar, se avisará en la siguiente comprobación
            if (!repositorioPreferencias.estaAvisoActivado(TipoAviso.STOCK)) {
                return Result.success()
            }

            // Solo se leen y comprueban los avisos del usuario con sesión iniciada
            val avisos = repositorioAvisosStock.obtenerMisAvisos()
            if (avisos.isEmpty()) {
                // Solo se cancela la tarea si no queda ningún aviso en el móvil de ninguna cuenta
                if (!repositorioAvisosStock.quedanAvisos()) {
                    programadorAvisoStock.cancelarComprobacionPeriodica()
                }
                return Result.success()
            }

            // Obtener identificadores de producto sin repeticiones para no consultar Firestore dos veces
            val idsProductos = avisos.map { it.idProducto }.distinct()

            for (idProducto in idsProductos) {
                val resultadoProducto = repositorioProductos.obtenerProducto(idProducto)
                val producto = resultadoProducto.getOrNull() ?: continue

                if (producto.stock > 0) {
                    // El producto vuelve a tener stock: notificar al usuario
                    val avisosDelProducto = avisos.filter { it.idProducto == idProducto }
                    for ((idUsuario) in avisosDelProducto) {
                        NotificadorPetWorld.mostrarNotificacion(
                            contexto = contexto,
                            idNotificacion = idProducto.hashCode(),
                            canalId = NotificadorPetWorld.CANAL_STOCK,
                            titulo = contexto.getString(
                                R.string.notificacion_stock_titulo,
                                producto.nombre
                            ),
                            mensaje = contexto.getString(
                                R.string.notificacion_stock_mensaje,
                                producto.nombre
                            )
                        )
                        // Borrar la suscripción para no notificar más de una vez
                        repositorioAvisosStock.eliminarAviso(idUsuario, idProducto)
                    }
                }
            }

            Result.success()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "Error comprobando stock de productos", e)
            Result.retry()
        }
    }

    companion object {
        const val ETIQUETA_LOG = "WorkerComprobadorStock"
        const val NOMBRE_TRABAJO_PERIODICO = "comprobador_stock_periodico"
    }
}
