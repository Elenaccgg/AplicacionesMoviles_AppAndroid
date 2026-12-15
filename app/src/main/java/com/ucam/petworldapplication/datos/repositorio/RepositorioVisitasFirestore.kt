package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Source
import com.google.firebase.firestore.Transaction
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Visita
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * Guarda y lee las reservas de visitas en la colección `visitas` de Firestore
 * (F5-07, F5-12 y F5-08).
 */
class RepositorioVisitasFirestore @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth
) : RepositorioVisitas {

    private val coleccion = firestore.collection(COLECCION_VISITAS)

    override suspend fun crearVisita(
        idAnimal: String,
        idProtectora: String,
        fechaHora: Timestamp
    ): ResultadoEnvioVisita {
        val idUsuario = auth.currentUser?.uid ?: return ResultadoEnvioVisita.Error

        val visita = Visita(
            idUsuario = idUsuario,
            idAnimal = idAnimal,
            idProtectora = idProtectora,
            fechaHora = fechaHora,
            estado = EstadoVisita.PROGRAMADA
        )

        return try {
            val documento = withTimeout(TIEMPO_MAXIMO_MS) {
                coleccion.add(visita).await()
            }
            ResultadoEnvioVisita.Creada(documento.id)
        } catch (e: TimeoutCancellationException) {
            Log.w(ETIQUETA_LOG, "La reserva de visita ha tardado demasiado", e)
            ResultadoEnvioVisita.SinConexion
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            Log.w(ETIQUETA_LOG, "No se pudo reservar la visita", e)
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                ResultadoEnvioVisita.SinConexion
            } else {
                ResultadoEnvioVisita.Error
            }
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo reservar la visita", e)
            ResultadoEnvioVisita.Error
        }
    }

    override suspend fun obtenerMisVisitas(): Result<List<Visita>> {
        val idUsuario = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("No hay sesión iniciada"))

        return try {
            // Solo se filtra por usuario: el orden se decide en el ViewModel (próximas y anteriores),
            // así no hace falta un índice compuesto en Firestore
            val consulta = coleccion
                .whereEqualTo(CAMPO_ID_USUARIO, idUsuario)
                .get()
                .await()

            // Sin conexión y sin nada guardado, Firestore devuelve una lista vacía desde su caché.
            // Así no parecería que el usuario no tiene visitas: se trata como error
            if (consulta.isEmpty && consulta.metadata.isFromCache) {
                throw FirebaseFirestoreException(
                    "Sin conexión y sin datos guardados",
                    FirebaseFirestoreException.Code.UNAVAILABLE
                )
            }

            // Cada documento se lee por separado: si uno está mal escrito en la consola,
            // se salta y se muestran los demás
            val visitas = consulta.documents.mapNotNull { documento ->
                try {
                    documento.toObject(Visita::class.java)
                } catch (e: RuntimeException) {
                    Log.w(ETIQUETA_LOG, "Visita ${documento.id} con datos no válidos", e)
                    null
                }
            }
            Result.success(visitas)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudieron leer las visitas", e)
            Result.failure(e)
        }
    }

    override suspend fun obtenerVisita(idVisita: String): Result<Visita> {
        val idUsuario = auth.currentUser?.uid
            ?: return Result.failure(IllegalStateException("No hay sesión iniciada"))

        return try {
            // Source.SERVER: para modificarla hace falta el estado real, no una copia antigua del móvil
            val documento = withTimeout(TIEMPO_MAXIMO_MS) {
                coleccion.document(idVisita).get(Source.SERVER).await()
            }
            val visita = documento.toObject(Visita::class.java)
            if (visita == null || visita.idUsuario != idUsuario) {
                Result.failure(NoSuchElementException("No existe la visita $idVisita"))
            } else {
                Result.success(visita)
            }
        } catch (e: TimeoutCancellationException) {
            Log.w(ETIQUETA_LOG, "La lectura de la visita ha tardado demasiado", e)
            Result.failure(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo leer la visita $idVisita", e)
            Result.failure(e)
        }
    }

    override suspend fun cambiarFechaHora(
        idVisita: String,
        fechaHora: Timestamp
    ): ResultadoCambioVisita = cambiarSiProgramada(idVisita) { transaccion, documento ->
        transaccion.update(documento, CAMPO_FECHA_HORA, fechaHora)
    }

    override suspend fun anularVisita(idVisita: String): ResultadoCambioVisita =
        cambiarSiProgramada(idVisita) { transaccion, documento ->
            transaccion.update(documento, CAMPO_ESTADO, EstadoVisita.CANCELADA.name)
        }

    /**
     * Aplica [cambio] a la visita solo si sigue programada y todavía no ha pasado.
     *
     * Igual que con las solicitudes (F5-06), se hace en una transacción: Firestore lee la visita
     * y escribe el cambio a la vez. Las transacciones necesitan conexión: sin ella fallan y se avisa.
     */
    private suspend fun cambiarSiProgramada(
        idVisita: String,
        cambio: (Transaction, DocumentReference) -> Unit
    ): ResultadoCambioVisita {
        val idUsuario = auth.currentUser?.uid ?: return ResultadoCambioVisita.Error
        val documento = coleccion.document(idVisita)

        return try {
            val hecho = withTimeout(TIEMPO_MAXIMO_MS) {
                firestore.runTransaction { transaccion ->
                    val actual = transaccion.get(documento)
                    if (!actual.exists() || actual.getString(CAMPO_ID_USUARIO) != idUsuario) {
                        throw NoSuchElementException("No existe la visita $idVisita")
                    }
                    val programada = actual.getString(CAMPO_ESTADO) == EstadoVisita.PROGRAMADA.name
                    val fechaActual = actual.getTimestamp(CAMPO_FECHA_HORA)
                    val futura = fechaActual != null && fechaActual > Timestamp.now()
                    if (!programada || !futura) {
                        return@runTransaction false
                    }
                    cambio(transaccion, documento)
                    true
                }.await()
            }
            if (hecho) ResultadoCambioVisita.Hecho else ResultadoCambioVisita.NoModificable
        } catch (e: TimeoutCancellationException) {
            Log.w(ETIQUETA_LOG, "El cambio de la visita ha tardado demasiado", e)
            ResultadoCambioVisita.SinConexion
        } catch (e: CancellationException) {
            throw e
        } catch (e: FirebaseFirestoreException) {
            Log.w(ETIQUETA_LOG, "No se pudo cambiar la visita", e)
            if (e.code == FirebaseFirestoreException.Code.UNAVAILABLE) {
                ResultadoCambioVisita.SinConexion
            } else {
                ResultadoCambioVisita.Error
            }
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo cambiar la visita", e)
            ResultadoCambioVisita.Error
        }
    }

    private companion object {
        const val ETIQUETA_LOG = "RepositorioVisitas"
        const val COLECCION_VISITAS = "visitas"
        const val CAMPO_ID_USUARIO = "idUsuario"
        const val CAMPO_ESTADO = "estado"
        const val CAMPO_FECHA_HORA = "fechaHora"
        const val TIEMPO_MAXIMO_MS = 10_000L
    }
}