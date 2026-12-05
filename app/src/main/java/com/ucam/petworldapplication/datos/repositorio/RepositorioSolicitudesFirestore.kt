package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.ucam.petworldapplication.datos.modelo.EstadoSolicitud
import com.ucam.petworldapplication.datos.modelo.RespuestasSolicitud
import com.ucam.petworldapplication.datos.modelo.Solicitud
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * Guarda las solicitudes de adopción en la colección `solicitudes` de Firestore.
 *
 * Sin conexión no se envía nada. La comprobación de "ya tiene una pendiente" se pide
 * solo al servidor (Source.SERVER): si no hay conexión falla enseguida y se avisa,
 * en vez de dejar la escritura en la cola de Firestore y al usuario esperando.
 */
class RepositorioSolicitudesFirestore @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : RepositorioSolicitudes {

    private val coleccion = firestore.collection(COLECCION_SOLICITUDES)

    override suspend fun crearSolicitud(
        idAnimal: String,
        idProtectora: String,
        respuestas: RespuestasSolicitud
    ): ResultadoEnvioSolicitud {
        val idUsuario = auth.currentUser?.uid ?: return ResultadoEnvioSolicitud.Error

        return try {
            // 1. ¿Ya hay una pendiente de este usuario para este animal?
            val pendientes = coleccion
                .whereEqualTo(CAMPO_ID_USUARIO, idUsuario)
                .whereEqualTo(CAMPO_ID_ANIMAL, idAnimal)
                .whereEqualTo(CAMPO_ESTADO, EstadoSolicitud.PENDIENTE.name)
                .get(Source.SERVER)
                .await()
            if (!pendientes.isEmpty) return ResultadoEnvioSolicitud.YaPendiente

            // 2. Se crea. El id lo genera Firestore y la fecha la pone el servidor (@ServerTimestamp)
            val solicitud = Solicitud(
                idUsuario = idUsuario,
                idAnimal = idAnimal,
                idProtectora = idProtectora,
                respuestas = respuestas,
                estado = EstadoSolicitud.PENDIENTE
            )
            // Por si la conexión se corta justo ahora: no esperar indefinidamente
            val documento = withTimeout(TIEMPO_MAXIMO_MS) { coleccion.add(solicitud).await() }
            ResultadoEnvioSolicitud.Enviada(documento.id)
        } catch (e: TimeoutCancellationException) {
            Log.w(ETIQUETA_LOG, "El envío ha tardado demasiado", e)
            ResultadoEnvioSolicitud.SinConexion
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            Log.w(ETIQUETA_LOG, "No se pudo enviar la solicitud", e)
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                ResultadoEnvioSolicitud.SinConexion
            } else {
                ResultadoEnvioSolicitud.Error
            }
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo enviar la solicitud", e)
            ResultadoEnvioSolicitud.Error
        }
    }

    override suspend fun obtenerMisSolicitudes(): Result<List<Solicitud>> {
        val idUsuario = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("No hay sesión iniciada"))

        return try {
            val consulta = coleccion
                .whereEqualTo(CAMPO_ID_USUARIO, idUsuario)
                .get()
                .await()

            // Sin conexión y sin nada guardado, Firestore devuelve una lista vacía desde su caché.
            // Así no parecería que el usuario no tiene solicitudes: se trata como error
            if (consulta.isEmpty && consulta.metadata.isFromCache) {
                throw FirebaseFirestoreException(
                    "Sin conexión y sin datos guardados",
                    FirebaseFirestoreException.Code.UNAVAILABLE
                )
            }

            // Se ordena aquí y no con orderBy en la consulta: filtrar por un campo y ordenar
            // por otro obliga a crear un índice compuesto en Firestore, y son pocas solicitudes
            // Cada documento se lee por separado: si uno está mal escrito en la consola
            // (por ejemplo, un estado que no existe), se salta y se muestran los demás
            val solicitudes = consulta.documents
                .mapNotNull { documento ->
                    try {
                        documento.toObject(Solicitud::class.java)
                    } catch (e: RuntimeException) {
                        Log.w(ETIQUETA_LOG, "Solicitud ${documento.id} con datos no válidos", e)
                        null
                    }
                }
                .sortedByDescending { it.fechaCreacion }
            Result.success(solicitudes)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudieron leer las solicitudes", e)
            Result.failure(e)
        }
    }

    private companion object {
        const val ETIQUETA_LOG = "RepositorioSolicitudes"
        const val COLECCION_SOLICITUDES = "solicitudes"
        const val CAMPO_ID_USUARIO = "idUsuario"
        const val CAMPO_ID_ANIMAL = "idAnimal"
        const val CAMPO_ESTADO = "estado"
        const val TIEMPO_MAXIMO_MS = 10_000L
    }
}