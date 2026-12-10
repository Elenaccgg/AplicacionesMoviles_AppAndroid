package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.ucam.petworldapplication.datos.modelo.EstadoVisita
import com.ucam.petworldapplication.datos.modelo.Visita
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

/**
 * Guarda y lee las reservas de visitas en la colección `visitas` de Firestore (F5-07 y F5-12).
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

    private companion object {
        const val ETIQUETA_LOG = "RepositorioVisitas"
        const val COLECCION_VISITAS = "visitas"
        const val CAMPO_ID_USUARIO = "idUsuario"
        const val TIEMPO_MAXIMO_MS = 10_000L
    }
}