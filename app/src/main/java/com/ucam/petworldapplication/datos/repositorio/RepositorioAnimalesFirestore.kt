package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementación que lee los animales y las protectoras de Firestore.
 * Los datos los cargó el script de scripts/cargar-datos (F3-03).
 */
class RepositorioAnimalesFirestore @Inject constructor(
    private val firestore: FirebaseFirestore
) : RepositorioAnimales {
    private val coleccionProtectoras = firestore.collection(COLECCION_PROTECTORAS)
    private val coleccionAnimales = firestore.collection(COLECCION_ANIMALES)

    override suspend fun obtenerProtectoras(): Result<List<Protectora>> = leer {
        val consulta = coleccionProtectoras.get().await()
        comprobarConexion(consulta)
        consulta.toObjects(Protectora::class.java)
    }

    override suspend fun obtenerProtectora(idProtectora: String): Result<Protectora> = leer {
        val documento = coleccionProtectoras.document(idProtectora).get().await()
        documento.toObject(Protectora::class.java)
            ?: throw NoSuchElementException("No existe la protectora $idProtectora")
    }

    override suspend fun obtenerAnimalesDeProtectora(idProtectora: String): Result<List<Animal>> =
        leer {
            val consulta = coleccionAnimales
                .whereEqualTo(CAMPO_ID_PROTECTORA, idProtectora)
                .whereEqualTo(CAMPO_DISPONIBLE, true)
                .get()
                .await()
            comprobarConexion(consulta)
            consulta.toObjects(Animal::class.java)
        }

    override suspend fun obtenerAnimal(idAnimal: String): Result<Animal> = leer {
        val documento = coleccionAnimales.document(idAnimal).get().await()
        documento.toObject(Animal::class.java)
            ?: throw NoSuchElementException("No existe el animal $idAnimal")
    }

    override suspend fun obtenerAnimalesDestacados(): Result<List<Animal>> = leer {
        val consulta = coleccionAnimales
            .whereEqualTo(CAMPO_DESTACADO, true)
            .whereEqualTo(CAMPO_DISPONIBLE, true)
            .get()
            .await()
        comprobarConexion(consulta)
        consulta.toObjects(Animal::class.java)
    }

    // Ejecuta una lectura y mete su resultado en un Result:
    // success con los datos si todo va bien, o failure con el error si algo falla
    private suspend fun <T> leer(lectura: suspend () -> T): Result<T> =
        try {
            Result.success(lectura())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudieron leer los datos", e)
            Result.failure(e)
        }

    // Sin conexión, Firestore devuelve lo que tenga guardado en el móvil en vez de dar error.
    // Si no tiene nada, la lista llegaría vacía y parecería que no hay datos, así que lo
    // convertimos en el mismo error que da Firestore al leer un documento sin conexión
    private fun comprobarConexion(consulta: QuerySnapshot) {
        if (consulta.isEmpty && consulta.metadata.isFromCache) {
            throw FirebaseFirestoreException(
                "Sin conexión y sin datos guardados en el móvil",
                FirebaseFirestoreException.Code.UNAVAILABLE
            )
        }
    }

    private companion object {
        const val COLECCION_PROTECTORAS = "protectoras"
        const val COLECCION_ANIMALES = "animales"
        const val ETIQUETA_LOG = "RepositorioAnimales"
        const val CAMPO_ID_PROTECTORA = "idProtectora"
        const val CAMPO_DISPONIBLE = "disponible"
        const val CAMPO_DESTACADO = "destacado"
    }
}
