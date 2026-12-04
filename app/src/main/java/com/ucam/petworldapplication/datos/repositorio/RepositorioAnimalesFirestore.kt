package com.ucam.petworldapplication.datos.repositorio

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.QuerySnapshot
import com.google.firebase.firestore.Source
import com.ucam.petworldapplication.datos.local.dao.DaoCacheAnimal
import com.ucam.petworldapplication.datos.local.entidades.aAnimal
import com.ucam.petworldapplication.datos.local.entidades.aEntidadCache
import com.ucam.petworldapplication.datos.modelo.Animal
import com.ucam.petworldapplication.datos.modelo.Protectora
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

/**
 * Implementación que lee los animales y las protectoras de Firestore.
 * Los datos los cargó el script de scripts/cargar-datos (F3-03).
 *
 * Los animales, además, se guardan en Room (F3-09): cada vez que se descargan se
 * copian en el móvil, y si Firestore falla (por ejemplo, sin conexión) se devuelve
 * esa copia. Las pantallas y los ViewModels no notan la diferencia.
 */
class RepositorioAnimalesFirestore @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val daoCacheAnimal: DaoCacheAnimal // Hilt lo entrega con ModuloBaseDatos
) : RepositorioAnimales {
    private val coleccionProtectoras = firestore.collection(COLECCION_PROTECTORAS)
    private val coleccionAnimales = firestore.collection(COLECCION_ANIMALES)

    // Las protectoras no se guardan en Room: siguen usando la caché propia de Firestore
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

    // Caché en Room
    override suspend fun obtenerAnimalesDeProtectora(idProtectora: String): Result<List<Animal>> =
        leerConCache(
            leerDeFirestore = {
                coleccionAnimales
                    .whereEqualTo(CAMPO_ID_PROTECTORA, idProtectora)
                    .whereEqualTo(CAMPO_DISPONIBLE, true)
                    .get(Source.SERVER)
                    .await()
                    .toObjects(Animal::class.java)
            },
            guardarEnRoom = { animales ->
                daoCacheAnimal.reemplazarDeProtectora(
                    idProtectora,
                    animales.map { it.aEntidadCache() }
                )
            },
            leerDeRoom = {
                daoCacheAnimal.obtenerDeProtectora(idProtectora)
                    .map { it.aAnimal() }
                    .takeIf { it.isNotEmpty() }
            }
        )

    // Caché en Room
    override suspend fun obtenerAnimal(idAnimal: String): Result<Animal> =
        leerConCache(
            leerDeFirestore = {
                val documento = coleccionAnimales.document(idAnimal).get(Source.SERVER).await()
                documento.toObject(Animal::class.java)
                    ?: throw NoSuchElementException("No existe el animal $idAnimal")
            },
            guardarEnRoom = { animal ->
                daoCacheAnimal.guardar(listOf(animal.aEntidadCache()))
            },
            leerDeRoom = {
                daoCacheAnimal.obtenerPorId(idAnimal)?.aAnimal()
            }
        )

    // Caché en Room
    override suspend fun obtenerAnimalesDestacados(): Result<List<Animal>> =
        leerConCache(
            leerDeFirestore = {
                coleccionAnimales
                    .whereEqualTo(CAMPO_DESTACADO, true)
                    .whereEqualTo(CAMPO_DISPONIBLE, true)
                    .get(Source.SERVER)
                    .await()
                    .toObjects(Animal::class.java)
            },
            guardarEnRoom = { animales ->
                daoCacheAnimal.reemplazarDestacados(animales.map { it.aEntidadCache() })
            },
            leerDeRoom = {
                daoCacheAnimal.obtenerDestacados()
                    .map { it.aAnimal() }
                    .takeIf { it.isNotEmpty() }
            }
        )

    // Lee de Firestore y usa Room como copia de seguridad.
    // - Si Firestore responde: guarda lo descargado en Room y lo devuelve.
    // - Si Firestore falla: devuelve lo guardado en Room.
    // - Si tampoco hay nada guardado: devuelve el error de Firestore, como antes.
    // leerDeRoom devuelve null cuando no hay nada guardado
    private suspend fun <T : Any> leerConCache(
        leerDeFirestore: suspend () -> T,
        guardarEnRoom: suspend (T) -> Unit,
        leerDeRoom: suspend () -> T?
    ): Result<T> {
        val deFirestore = leer(leerDeFirestore)

        val descargado = deFirestore.getOrNull()
        if (descargado != null) {
            usarRoom("guardar la caché") { guardarEnRoom(descargado) }
            return deFirestore
        }

        // Si el servidor dice que el animal no existe, no se enseña una copia antigua
        if (deFirestore.exceptionOrNull() is NoSuchElementException) {
            return deFirestore
        }

        val guardado = usarRoom("leer la caché") { leerDeRoom() }
        return if (guardado != null) {
            Log.i(ETIQUETA_LOG, "Firestore no responde: se usan los datos guardados en Room")
            Result.success(guardado)
        } else {
            deFirestore
        }
    }

    // Si Room falla, se apunta en el Logcat y se sigue como si no hubiera caché,
    // para que un problema del móvil no rompa el catálogo
    private suspend fun <T> usarRoom(accion: String, operacion: suspend () -> T): T? =
        try {
            operacion()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(ETIQUETA_LOG, "No se pudo $accion", e)
            null
        }

    // Ejecuta una lectura y mete su resultado en un Result:
    // success con los datos si bien, o failure con el error si algo falla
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
    // convertimos en el mismo error que da Firestore al leer un documento sin conexión.
    // Solo lo usan las protectoras: los animales piden Source.SERVER y nunca leen esa caché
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
