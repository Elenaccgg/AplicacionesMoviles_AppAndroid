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
 * Guarda las reservas de visitas en la colección `visitas` de Firestore (F5-07).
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

    private companion object {
        const val ETIQUETA_LOG = "RepositorioVisitas"
        const val COLECCION_VISITAS = "visitas"
        const val TIEMPO_MAXIMO_MS = 10_000L
    }
}
