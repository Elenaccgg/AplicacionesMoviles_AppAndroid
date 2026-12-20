package com.ucam.petworldapplication.tareas

import android.content.Context
import android.util.Log
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ucam.petworldapplication.MainActivity
import com.ucam.petworldapplication.R
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import com.ucam.petworldapplication.datos.notificaciones.NotificadorPetWorld
import com.ucam.petworldapplication.datos.preferencias.RepositorioPreferencias
import com.ucam.petworldapplication.datos.preferencias.TipoAviso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAcceso
import com.ucam.petworldapplication.datos.repositorio.RepositorioAnimales
import com.ucam.petworldapplication.datos.repositorio.RepositorioEstadosSolicitudes
import com.ucam.petworldapplication.datos.repositorio.RepositorioSolicitudes
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/**
 * Comprueba si la protectora ha aceptado o rechazado alguna solicitud del usuario
 * y, si es así, le avisa con una notificación (F6-09).
 *
 * Las protectoras cambian el estado a mano en la consola de Firestore, así que no hay
 * nada que avise a la app: este worker lee las solicitudes cada cierto tiempo
 * (lo programa ProgramadorAvisosSolicitudes) y las compara con el último estado
 * guardado en el móvil.
 */
@HiltWorker
class WorkerAvisosSolicitudes @AssistedInject constructor(
    @Assisted private val contexto: Context,
    @Assisted parametros: WorkerParameters,
    private val repositorioAcceso: RepositorioAcceso,
    private val repositorioSolicitudes: RepositorioSolicitudes,
    private val repositorioAnimales: RepositorioAnimales,
    private val repositorioEstados: RepositorioEstadosSolicitudes,
    private val repositorioPreferencias: RepositorioPreferencias
) : CoroutineWorker(contexto, parametros) {

    // Result aquí es el de WorkManager: success (hecho), retry (volver a intentarlo más tarde)
    override suspend fun doWork(): Result = cerrojo.withLock {
        // Sin sesión no hay nada que comprobar. No es un fallo: el trabajo se cancela al cerrar sesión
        if (repositorioAcceso.idUsuarioActual.first() == null) {
            Log.i(ETIQUETA_LOG, "Sin sesión: no se comprueba nada")
            return@withLock Result.success()
        }

        // Sin conexión o con un fallo de Firestore, WorkManager lo vuelve a intentar más tarde
        val solicitudes = repositorioSolicitudes.obtenerMisSolicitudes()
            .getOrElse { error ->
                Log.w(ETIQUETA_LOG, "No se pudieron leer las solicitudes: se reintentará", error)
                return@withLock Result.retry()
            }

        // Lista de lo que se ha leído, para comprobar en Logcat que coincide con Firestore
        solicitudes.forEach {
            Log.d(ETIQUETA_LOG, "Leída ${it.id} · animal ${it.idAnimal} · ${it.estado}")
        }

        // La primera vez no hay estados guardados: solo se guardan, sin avisar.
        // Si no, al iniciar sesión llegaría un aviso por cada solicitud antigua
        val conocidos = repositorioEstados.obtenerEstadosConocidos()
        if (conocidos == null) {
            Log.i(
                ETIQUETA_LOG,
                "Primera comprobación: se guardan ${solicitudes.size} estados sin avisar"
            )
        } else {
            conocidos.forEach { (id, estado) -> Log.d(ETIQUETA_LOG, "Guardada $id · $estado") }
            val cambios = solicitudesConAviso(conocidos, solicitudes)
            Log.i(
                ETIQUETA_LOG,
                "Comprobadas ${solicitudes.size} solicitudes " +
                        "(${conocidos.size} guardadas): ${cambios.size} con aviso"
            )
            cambios.forEach { avisar(it) }
        }

        // Se guarda el estado actual, para no volver a avisar del mismo cambio
        repositorioEstados.guardarEstados(solicitudes.associate { it.id to it.estado })
        Result.success()
    }

    private suspend fun avisar(solicitud: Solicitud) {
        // F6-11: si el usuario ha desactivado estos avisos en Ajustes, no se notifica.
        // doWork guarda los estados igualmente, así al reactivarlos no llegan avisos antiguos
        if (!repositorioPreferencias.estaAvisoActivado(TipoAviso.SOLICITUDES)) return

        // Si no se puede leer el animal, el aviso sale sin su nombre
        val nombreAnimal = repositorioAnimales.obtenerAnimal(solicitud.idAnimal).getOrNull()?.nombre
            ?: contexto.getString(R.string.notificacion_solicitud_animal_generico)

        val aceptada = solicitud.estado == EstadoSolicitud.ACEPTADA
        NotificadorPetWorld.mostrarNotificacion(
            contexto = contexto,
            // Un id por solicitud: si cambian dos a la vez, salen dos avisos y no se pisan
            idNotificacion = solicitud.id.hashCode(),
            canalId = NotificadorPetWorld.CANAL_SOLICITUDES,
            titulo = contexto.getString(
                if (aceptada) R.string.notificacion_solicitud_aceptada_titulo
                else R.string.notificacion_solicitud_rechazada_titulo
            ),
            mensaje = contexto.getString(
                if (aceptada) R.string.notificacion_solicitud_aceptada_texto
                else R.string.notificacion_solicitud_rechazada_texto,
                nombreAnimal
            ),
            // Al pulsar el aviso se abre «Mis solicitudes»
            intentDestino = MainActivity.intentMisSolicitudes(contexto)
        )
    }

    private companion object {
        // La comprobación periódica y la de al abrir la app pueden coincidir. El cerrojo
        // hace que una espere a la otra: así las dos no avisan del mismo cambio
        val cerrojo = Mutex()

        // Para filtrar en Logcat y ver qué ha hecho cada comprobación
        const val ETIQUETA_LOG = "AvisosSolicitudes"
    }
}

/**
 * Solicitudes de las que hay que avisar: las que ahora están aceptadas o rechazadas y
 * antes no. Una solicitud que no estaba guardada se trata como pendiente (se ha creado
 * después de la última comprobación). Las canceladas no se avisan: las cancela el usuario.
 */
internal fun solicitudesConAviso(
    conocidos: Map<String, EstadoSolicitud>,
    actuales: List<Solicitud>
): List<Solicitud> = actuales.filter { solicitud ->
    val anterior = conocidos[solicitud.id] ?: EstadoSolicitud.PENDIENTE
    solicitud.estado != anterior &&
            (solicitud.estado == EstadoSolicitud.ACEPTADA || solicitud.estado == EstadoSolicitud.RECHAZADA)
}